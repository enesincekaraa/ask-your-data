create table purchasing_power(
    country_code varchar(3) not null ,
    observation_year INTEGER not null ,
    ppp_factor numeric(18,8) not null ,

    constraint pk_purchasing_power primary key (country_code,observation_year),
    constraint chk_purchasing_power_country_code check (country_code ~ '^[A-Z]{3}$'),
    constraint chk_purchasing_power_observation_year check ( observation_year between 1000 and 9999),
    constraint chk_purchasing_power_ppp_factor check ( ppp_factor > 0 and ppp_factor <> 'Nan'::numeric)
)