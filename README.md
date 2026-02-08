# HouseTrend (Backend Portfolio)

공공데이터(국토교통부 RTMS) 기반으로 **지역별 아파트 거래 통계**를 제공하는 REST API입니다.  
원천 데이터를 그대로 조회하는 방식의 한계를 해결하기 위해, 월 단위로 집계한 `region_stats_monthly`(Materialized Stats)를 두고 **조회 성능을 안정화**했습니다.

---

## 핵심 기능

- **지역 검색**: 지역명(시/구/동) 기반 검색
- **월별 통계 조회**: `region_stats_monthly`에서 기간(fromYm~toYm) 통계 조회
- **관심 지역 등록/해제**: 사용자별 관심 지역 관리
- **관심 랭킹**: 최근 N일간 관심 추가 수 기반 TOP 지역 조회
- **Admin 파이프라인**
  - RTMS → Raw 적재(`apt_trade_raw`, 멱등)
  - Raw → 월 집계 upsert(`region_stats_monthly`)
  - 위 과정을 한 번에 수행하는 **Bootstrap API**

---

## 기술 스택

- Java 17
- Spring Boot / Spring MVC
- Spring Data JPA
- MySQL 8
- Flyway (DB migration)
- Spring Validation (입력 검증)
- springdoc-openapi (Swagger UI)
- Test: JUnit5, WebMvcTest, Testcontainers(MySQL)
- Benchmark: k6

---

## 데이터 흐름

1. **RTMS 수집(원천 적재)**
- RTMS 응답을 `apt_trade_raw`에 저장
- UNIQUE 제약 기반으로 **중복은 자동 스킵(멱등)**

2. **월 집계(Materialized Stats)**
- `apt_trade_raw`를 월 단위로 집계
- 결과를 `region_stats_monthly`에 **upsert** 저장

3. **조회**
- 사용자용 통계 API는 `region_stats_monthly`를 조회 → 안정적인 응답시간 확보
- 비교용(느린) 집계 조회 API는 `apt_trade_raw`를 즉시 집계(벤치마크용)

---

## DB 마이그레이션(Flyway)

- 스키마는 `src/main/resources/db/migration`의 Flyway 스크립트로 관리합니다.
- 로컬 개발 seed가 필요하면 `local` 프로필에서만 dev migration location을 추가해 사용할 수 있습니다.

---

## 실행 방법 (로컬)

### 사전 준비
- Docker
- JDK 17

### 1) MySQL 실행
```bash
cd docker_setting
docker compose up -d
```

### 2) RTMS 인증키 환경변수 주입
```bash
$env:RTMS_SERVICE_KEY="YOUR_KEY"
```

### 3) 앱 실행
```bash
# local seed를 쓰는 경우
$env:SPRING_PROFILES_ACTIVE="local"

cd housetrend
.\gradlew bootRun
```

---

## API 요약

날짜 포맷은 모두 `YYYYMM`을 사용합니다. `(dealYm, fromYm, toYm, ym)`

## Public

- 지역 검색
  - GET `/api/v1/regions?query=...&page=0&size=20`
  

- 월별 통계(집계 테이블 조회)
  - GET `/api/v1/regions/{regionCode}/stats?fromYm=YYYYMM&toYm=YYYYMM&housingType=APT`

 
- 관심 지역

  - 등록: POST `/api/v1/interests/regions`
    - Header: `X-USER-ID`
    - Body: `{"regionCode":"1168010100"}`

  - 목록: GET `/api/v1/interests/regions` (Header: `X-USER-ID`)
  - 해제: DELETE `/api/v1/interests/regions/{regionCode}` (Header: `X-USER-ID`)


- 관심 랭킹
  - GET `/api/v1/rankings/regions?days=7&limit=10`

## Admin

- RTMS → Raw 적재(월 단위)
  - POST `/api/v1/admin/rtms/apt-trades?regionCode=...&dealYm=YYYYMM`
  

- Raw → 월 집계 upsert
  - POST `/api/v1/admin/aggregate/apt-monthly?regionCode=...&dealYm=YYYYMM`


- Raw 즉시 집계 “조회”(비교/디버그/벤치마크용)
  - GET `/api/v1/admin/stats/raw?regionCode=...&fromYm=YYYYMM&toYm=YYYYMM`


- Bootstrap(동기): RTMS 적재 + 월 집계 upsert를 한 번에 수행
  - POST `/api/v1/admin/bootstrap/apt-monthly?regionCode=...&fromYm=YYYYMM&toYm=YYYYMM`


---

## 빠른 데모 시나리오

1. 실데이터 적재 + 집계(한 방)
```
curl.exe -X POST "http://localhost:8080/api/v1/admin/bootstrap/apt-monthly?regionCode=1168010100&fromYm=202401&toYm=202403"
```

2. 집계 통계 조회
```
curl.exe "http://localhost:8080/api/v1/regions/1168010100/stats?fromYm=202401&toYm=202403&housingType=APT"
```

3. 관심 등록 + 랭킹 조회
```
curl.exe -X POST "http://localhost:8080/api/v1/interests/regions" `
-H "Content-Type: application/json" `
-H "X-USER-ID: test-user" `
-d "{\"regionCode\":\"1168010100\"}"
   
curl.exe "http://localhost:8080/api/v1/rankings/regions?days=7&limit=10"
```


---

---

## 성능 개선: N+1 제거 (랭킹 조회)

### 문제
관심 랭킹 API에서 “집계 결과(지역코드, count)”를 가져온 뒤, 각 지역의 `fullName`을 붙이기 위해
`regions` 테이블을 **지역 개수만큼 추가 조회**하는 구조였습니다.

- 예: TOP 10 랭킹 조회 시
  - 1번(집계 쿼리) + 10번(지역 조회) = **총 11번 쿼리**
- 데이터/트래픽이 커질수록 DB round-trip이 증가하여 지연이 커질 수 있습니다.

### 개선
집계 쿼리에서 `regions`와 **JOIN**하여 `fullName`까지 한 번에 조회하도록 변경했습니다.

- 변경 후: **1번 쿼리**로 집계 + 지역명 조회 완료

### 변경 내용(요약)
- Before: `metricsRepository.topInterestAdds()` 결과를 루프 돌며 `regionRepository.findById()` 반복 호출
- After: `metricsRepository.topInterestAddsWithName()`에서 `JOIN regions`로 필요한 필드를 함께 조회

### 기대 효과
- 쿼리 수 감소: **N+1 → 1**
- DB 왕복 비용 감소로 응답시간 안정화
- 랭킹 limit 값이 커져도(예: 10 → 50) 성능 저하 폭이 작음

---


## 성능 개선: region_stats_monthly 도입 (k6 벤치마크)

## 개선 의도

- “요청마다 raw 데이터를 집계”하면 데이터가 커질수록 지연이 급격히 증가합니다.
- 이를 해결하기 위해 월별 집계 결과를 `region_stats_monthly`에 저장하고,
사용자 조회 API는 집계 테이블을 조회하도록 구성했습니다.

## 비교 대상

- 빠른 경로(개선 후): GET `/api/v1/regions/{regionCode}/stats` 
  
  → `region_stats_monthly` 조회


- 느린 경로(비교용): GET `/api/v1/admin/stats/raw` 

  → `apt_trade_raw` 즉시 집계


---

## 벤치마크 준비

1. Bootstrap으로 최소 6~12개월치 데이터를 적재/집계합니다.

```
curl.exe -X POST "http://localhost:8080/api/v1/admin/bootstrap/apt-monthly?regionCode=1168010100&fromYm=202401&toYm=202412"
```

2. 실행 방법

```
# 집계 테이블 조회(개선 후)
k6 run -e BASE_URL=http://localhost:8080 k6/preaggregated_stats.js

# raw 즉시 집계(비교용)
k6 run -e BASE_URL=http://localhost:8080 k6/raw_aggregate_stats.js
```

---

### k6 벤치마크 결과 (30 VUs / 30s)

| 시나리오 | Endpoint | VUs / Duration | Iterations | req/s | avg (ms) | p(90) (ms) | p(95) (ms) | max (ms) | error% |
|---|---|---:|---:|---:|---:|---:|---:|---:|---:|
| 개선 후(집계 테이블 조회) | `/api/v1/regions/{code}/stats` | 30 / 30s | 4140 | 137.70 | 7.16 | 7.79 | 8.59 | 232.85 | 0.00 |
| 비교용(raw 즉시 집계) | `/api/v1/admin/stats/raw` | 30 / 30s | 4118 | 136.96 | 14.42 | 17.81 | 19.82 | 221.12 | 0.00 |

**요약**
- 평균 응답시간(avg): **14.42ms → 7.16ms (약 2.01x 개선, -50.35%)**
- 95퍼센타일(p95): **19.82ms → 8.59ms (약 2.31x 개선, -56.66%)**
- 처리량(req/s): 두 시나리오 모두 **~137 req/s 수준**으로 유사, 에러율 **0%**

### 해석 포인트

- raw 즉시 집계는 데이터가 쌓일수록 p(95)가 크게 증가할 수 있습니다.
- 집계 테이블 조회는 데이터 증가 영향이 상대적으로 작고, 안정적인 응답시간을 목표로 합니다.


---

## 입력 검증 정책

- 날짜 포맷은 전 API에서 `YYYYMM`으로 통일합니다.
  - 정규식: `\d{4}(0[1-9]|1[0-2])`


- 기간 파라미터는 반드시 다음 조건을 만족해야 합니다.
  - `fromYm <= toYm`
  - (옵션/적용 시) 최대 24개월 범위 제한


- 지역코드는 5자리/10자리 혼재 입력을 허용하되, 내부 처리 기준을 통일합니다.
  - 입력 허용: 5자리 또는 10자리 숫자 (`\d{5}(\d{5})?`)
  - 내부 처리: 공공데이터/통계는 `LAWD_CD(5자리)` 기준으로 변환하여 사용


- Validation 실패 시 **HTTP 400** + 표준 에러 포맷으로 응답합니다.
  - 예: `{"success":false,"error":{"code":"INVALID_REQUEST","message":"fromYm은 toYm보다 이전(또는 동일)이어야 합니다."}}`

---

## 동시성/정합성(관심 metrics)

`region_interest_metrics_daily`는 “매일 정해진 시간에 배치 집계”가 아니라,  
**관심 등록/해제 이벤트가 발생하는 순간** 즉시 카운트를 누적하는 구조입니다.

- 정합성 이슈(레이스 컨디션) 방지를 위해 MySQL `ON DUPLICATE KEY UPDATE` 기반의 **원자 upsert**를 사용합니다.
  - 동일한 날짜/지역(row)이 존재하면: `count = count + 1`
  - 존재하지 않으면: 신규 row 생성 후 `count = 1`

이 방식으로 동시 요청에서도 카운트 유실 없이 집계되도록 보장합니다.

---

## 테스트

아래 테스트를 통해 “입력 검증 / 파이프라인 / 동시성”을 최소 단위로 검증합니다.

- `YmRange` 검증 단위 테스트
  - `fromYm > toYm`이면 400 또는 Validation 실패
  - 최대 기간 제한(예: 24개월) 초과 시 Validation 실패


- Bootstrap WebMvcTest
  - 잘못된 입력(regionCode 형식, 날짜 형식, 기간 역전 등) 시 400 + 메시지 확인

---

## 폴더 구조(요약)

- `docker_setting/` : MySQL docker compose
- `housetrend/` : Spring Boot 애플리케이션
- `src/main/resources/db/migration/` : Flyway 스키마 migration
- `src/main/resources/db/dev/` : local 전용 dev seed (선택)
- `k6/` : k6 부하 테스트 스크립트 (벤치마크)

---

## 향후 개선 아이디어

- Bootstrap 처리 방식 고도화
  - (현재) 동기 처리 → (확장) Job(비동기) 처리 + 진행률/재시도/락 강화
- 외부 API 호출 운영 가시성 확보
  - RTMS 수집 로그 테이블(시도/성공/실패/지연시간/에러코드) 추가
- 성능 회귀 방지
  - k6 결과를 CI에서 자동 수집(InfluxDB/Grafana 등)하여 성능 회귀 감시
- 통계 도메인 확장
  - 아파트 외 주택 유형 확장(오피스텔/연립 등), 지역/기간 필터링 고도화