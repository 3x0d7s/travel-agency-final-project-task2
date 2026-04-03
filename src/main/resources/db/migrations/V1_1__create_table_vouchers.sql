create table "vouchers" (
                            id                 uuid               not null,
                            title              varchar(255)       not null,
                            description        varchar(255)               ,
                            price              double precision   not null,
                            tour_type          varchar(255)       not null,
                            transfer_type      varchar(255)       not null,
                            hotel_type         varchar(255)       not null,
                            status             varchar(255)       not null,
                            arrival_date       date                       ,
                            eviction_date      date                       ,
                            is_hot             boolean                    ,
                            primary key (id)                              ,
                            "user"            uuid                not null,
                            constraint user_fk FOREIGN KEY("user") REFERENCES users (id) ON DELETE NO ACTION
);