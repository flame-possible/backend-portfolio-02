-- regions
CREATE TABLE regions (
  region_code VARCHAR(20) NOT NULL,
  sido        VARCHAR(30) NOT NULL,
  sigungu     VARCHAR(30) NOT NULL,
  dong        VARCHAR(50) NOT NULL,
  full_name   VARCHAR(120) NOT NULL,
  PRIMARY KEY (region_code)
);

-- 더미 데이터
INSERT INTO regions(region_code, sido, sigungu, dong, full_name)
VALUES
    ('1168010100','서울특별시','강남구','역삼동','서울특별시 강남구 역삼동'),
    ('1168010800','서울특별시','강남구','대치동','서울특별시 강남구 대치동'),
    ('1171010200','서울특별시','송파구','잠실동','서울특별시 송파구 잠실동')
    ON DUPLICATE KEY UPDATE
                         sido = VALUES(sido),
                         sigungu = VALUES(sigungu),
                         dong = VALUES(dong),
                         full_name = VALUES(full_name);

-- user_region_interest
CREATE TABLE user_region_interest (
  id         BIGINT NOT NULL AUTO_INCREMENT,
  user_id    VARCHAR(50) NOT NULL,
  region_code VARCHAR(20) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uk_user_region UNIQUE (user_id, region_code),
  INDEX ix_user_created (user_id, created_at)
);

-- region_interest_metrics_daily
CREATE TABLE region_interest_metrics_daily (
  metric_date DATE NOT NULL,
  region_code VARCHAR(20) NOT NULL,
  interest_add_count INT NOT NULL DEFAULT 0,
  interest_remove_count INT NOT NULL DEFAULT 0,
  PRIMARY KEY (metric_date, region_code),
  INDEX ix_metric_region (region_code)
);

-- apt_trade_raw
CREATE TABLE apt_trade_raw (
  id BIGINT NOT NULL AUTO_INCREMENT,
  lawd_cd5   VARCHAR(5) NOT NULL,
  deal_ym    VARCHAR(6) NOT NULL,
  deal_amount INT NOT NULL,
  deal_year  INT NOT NULL,
  deal_month INT NOT NULL,
  deal_day   INT NOT NULL,
  apt_name   VARCHAR(100) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uk_trade UNIQUE (lawd_cd5, deal_year, deal_month, deal_day, apt_name, deal_amount),
  INDEX ix_lawd_dealym (lawd_cd5, deal_ym)
);

-- region_stats_monthly
CREATE TABLE region_stats_monthly (
  region_code VARCHAR(5) NOT NULL,
  ym CHAR(6) NOT NULL,
  housing_type VARCHAR(20) NOT NULL,
  deal_count INT NOT NULL,
  avg_price INT NOT NULL,
  min_price INT NOT NULL,
  max_price INT NOT NULL,
  PRIMARY KEY (region_code, ym, housing_type)
);
