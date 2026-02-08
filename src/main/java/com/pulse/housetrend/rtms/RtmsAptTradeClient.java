package com.pulse.housetrend.rtms;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.pulse.housetrend.common.exception.ApiException;
import com.pulse.housetrend.common.exception.ErrorCode;
import com.pulse.housetrend.rtms.dto.RtmsAptTradeResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Component
public class RtmsAptTradeClient {

    private final RtmsProperties props;
    private final XmlMapper xmlMapper = new XmlMapper();
    private final HttpClient httpClient;

    public RtmsAptTradeClient(RtmsProperties props) {
        this.props = props;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(props.connectTimeoutMs()))
                .build();
    }

    public RtmsAptTradeResponse fetch(String lawdCd5, String dealYm, int pageNo, int numOfRows) {
        URI uri = UriComponentsBuilder
                .fromUriString(props.baseUrl())
                .queryParam("serviceKey", props.serviceKey())
                .queryParam("LAWD_CD", lawdCd5)
                .queryParam("DEAL_YMD", dealYm)
                .queryParam("pageNo", pageNo)
                .queryParam("numOfRows", numOfRows)
                .build(true)
                .toUri();

        int attempts = props.maxRetries() + 1;

        for (int i = 1; i <= attempts; i++) {
            try {
                HttpRequest req = HttpRequest.newBuilder(uri)
                        .timeout(Duration.ofMillis(props.readTimeoutMs()))
                        .GET()
                        .build();

                HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

                if (resp.statusCode() / 100 != 2) {
                    throw new ApiException(ErrorCode.EXTERNAL_API_ERROR);
                }
                return xmlMapper.readValue(resp.body(), RtmsAptTradeResponse.class);

            } catch (HttpTimeoutException e) {
                if (i == attempts) throw new ApiException(ErrorCode.EXTERNAL_API_TIMEOUT);
            } catch (IOException | InterruptedException e) {
                if (i == attempts) throw new ApiException(ErrorCode.EXTERNAL_API_ERROR);
            }

            // backoff
            try { Thread.sleep((long) props.backoffMs() * i); } catch (InterruptedException ignored) {}
        }

        throw new ApiException(ErrorCode.EXTERNAL_API_ERROR);
    }

}