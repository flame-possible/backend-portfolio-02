import http from "k6/http";
import { check, sleep } from "k6";

export const options = {
  vus: 30,
  duration: "30s",
  thresholds: {
    http_req_failed: ["rate<0.01"],
    http_req_duration: ["p(95)<300"], // 목표치(환경 따라 조정)
  },
};

const BASE_URL = __ENV.BASE_URL || "http://localhost:8080";

export default function () {
  const regionCode = "1168010100";
  const fromYm = "202401";
  const toYm = "202412";
  const housingType = "APT";

  const url = `${BASE_URL}/api/v1/regions/${regionCode}/stats?fromYm=${fromYm}&toYm=${toYm}&housingType=${housingType}`;
  const res = http.get(url);

  check(res, {
    "status is 200": (r) => r.status === 200,
  });

  sleep(0.2);
}
