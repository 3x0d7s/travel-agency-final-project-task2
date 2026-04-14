alter table if exists users
    add column if not exists provider varchar(32) default 'LOCAL';

update users
set provider = 'LOCAL'
where provider is null;

alter table if exists users
    alter column provider set not null;
