create table datasets (
    id varchar(100) not null ,
    display_name varchar(200) not null ,
    description  TEXT         NOT NULL,
    source_url   TEXT         NOT NULL,
    license_url  TEXT         NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    constraint pk_datasets primary key (id),

    constraint chk_datasets_id_not_blank check (btrim(id) <> ''),
    constraint chk_datasets_display_name_not_blank check(BTRIM(display_name) <> ''),
    constraint chk_datasets_description_not_blank check (BTRIM(description) <> ''),
    constraint chk_datasets_source_url_not_blank check (BTRIM(source_url) <> ''),
    constraint chk_datasets_license_url_not_blank check (BTRIM(license_url) <> '')
)