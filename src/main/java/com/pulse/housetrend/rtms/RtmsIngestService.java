package com.pulse.housetrend.rtms;

import com.pulse.housetrend.apt.AptTradeRaw;
import com.pulse.housetrend.apt.AptTradeRawRepository;
import com.pulse.housetrend.rtms.dto.RtmsAptTradeResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RtmsIngestService {

    private final RtmsAptTradeClient client;
    private final AptTradeRawRepository rawRepository;

    public RtmsIngestService(RtmsAptTradeClient client, AptTradeRawRepository rawRepository) {
        this.client = client;
        this.rawRepository = rawRepository;
    }

    public record IngestSummary(int inserted, int fetchedItems, int fetchedPages, int totalCount) {}

    public IngestSummary ingestMonthly(String lawdCd5, String dealYm) throws Exception {
        int numOfRows = 1000;

        RtmsAptTradeResponse first = client.fetch(lawdCd5, dealYm, 1, numOfRows);
        validateRtms(first);

        int totalCount = (first.body == null || first.body.totalCount == null) ? 0 : first.body.totalCount;
        int totalPages = (totalCount == 0) ? 1 : (int) Math.ceil(totalCount / (double) numOfRows);

        int inserted = 0;
        int fetchedItems = 0;

        // 1페이지는 이미 가져왔으니 포함해서 루프
        for (int pageNo = 1; pageNo <= totalPages; pageNo++) {
            RtmsAptTradeResponse resp = (pageNo == 1) ? first : client.fetch(lawdCd5, dealYm, pageNo, numOfRows);
            validateRtms(resp);

            List<RtmsAptTradeResponse.Item> items =
                    (resp.body == null || resp.body.items == null) ? null : resp.body.items.item;

            if (items == null || items.isEmpty()) continue;
            fetchedItems += items.size();

            for (var it : items) {
                // 필수값 체크
                if (it.dealAmount == null || it.year == null || it.month == null || it.day == null ||
                        it.aptName == null || it.aptName.trim().isEmpty()) {
                    continue;
                }

                int dealAmount;
                try {
                    dealAmount = Integer.parseInt(it.dealAmount.replace(",", "").trim());
                } catch (Exception ignore) {
                    continue;
                }

                AptTradeRaw entity = new AptTradeRaw(
                        lawdCd5,
                        dealYm,
                        dealAmount,
                        it.year, it.month, it.day,
                        it.aptName.trim()
                );

                try {
                    rawRepository.save(entity);
                    inserted++;
                } catch (DataIntegrityViolationException dup) {
                    // UNIQUE 중복이면 멱등 처리(스킵)
                }
            }
        }

        return new IngestSummary(inserted, fetchedItems, totalPages, totalCount);
    }

    private void validateRtms(RtmsAptTradeResponse resp) {
        if (resp.header == null) return;
        String code = resp.header.resultCode;
        if (code == null) return;
        if (!"000".equals(code) && !"00".equals(code)) {
            throw new RuntimeException("RTMS error: " + code + " / " + resp.header.resultMsg);
        }
    }
}
