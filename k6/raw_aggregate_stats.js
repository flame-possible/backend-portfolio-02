import http from "k6/http";
import { check, sleep } from "k6";

export const options = {
  vus: 30,
  duration: "30s",
  thresholds: {
    http_req_failed: ["rate<0.01"],
    // 즉시 집계는 느릴 수 있으니 목표치를 더 높게 잡거나 비교 지표로만 사용
  },
};

const BASE_URL = __ENV.BASE_URL || "http://localhost:8080";

export default function () {
  const regionCode = "1168010100";
  const fromYm = "202401";
  const toYm = "202412";

  const url = `${BASE_URL}/api/v1/admin/stats/raw?regionCode=${regionCode}&fromYm=${fromYm}&toYm=${toYm}`;
  const res = http.get(url);

  check(res, {
    "status is 200": (r) => r.status === 200,
  });

  sleep(0.2);
}
