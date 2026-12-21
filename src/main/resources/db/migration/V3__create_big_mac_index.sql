CREATE TABLE big_mac_index
(
    market_code      VARCHAR(3)     NOT NULL,
    observation_date DATE           NOT NULL,
    market_name      VARCHAR(100)   NOT NULL,
    currency_code    VARCHAR(3)     NOT NULL,

    local_price      NUMERIC(24, 15) NOT NULL,
    local_per_usd    NUMERIC(24, 15) NOT NULL,
    price_usd        NUMERIC(24, 15) NOT NULL,

    index_vs_usd     NUMERIC(12, 5) NOT NULL,
    index_vs_eur     NUMERIC(12, 5) NOT NULL,
    index_vs_gbp     NUMERIC(12, 5) NOT NULL,
    index_vs_jpy     NUMERIC(12, 5) NOT NULL,
    index_vs_cny     NUMERIC(12, 5) NOT NULL,

    CONSTRAINT pk_big_mac_index
        PRIMARY KEY (market_code, observation_date),

    CONSTRAINT chk_big_mac_index_market_code
        CHECK (market_code ~ '^[A-Z]{3}$'),

    CONSTRAINT chk_big_mac_index_currency_code
        CHECK (currency_code ~ '^[A-Z]{3}$'),

    CONSTRAINT chk_big_mac_index_market_name_not_blank
        CHECK (BTRIM(market_name) <> ''),

    CONSTRAINT chk_big_mac_index_local_price
        CHECK (local_price > 0 AND local_price <> 'NaN'::NUMERIC),

    CONSTRAINT chk_big_mac_index_local_per_usd
        CHECK (local_per_usd > 0 AND local_per_usd <> 'NaN'::NUMERIC),

    CONSTRAINT chk_big_mac_index_price_usd
        CHECK (price_usd > 0 AND price_usd <> 'NaN'::NUMERIC),

    CONSTRAINT chk_big_mac_index_valid_indices
        CHECK (
            'NaN'::NUMERIC NOT IN (
                                   index_vs_usd,
                                   index_vs_eur,
                                   index_vs_gbp,
                                   index_vs_jpy,
                                   index_vs_cny
                )
            )
);