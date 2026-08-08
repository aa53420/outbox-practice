create table outbox
(
    id              uuid         not null primary key,
    aggregate_type  varchar(100) not null,
    aggregate_id    varchar(100) not null,
    event_type      varchar(100) not null,
    payload         jsonb        not null,
    status          varchar(20)  not null DEFAULT 'PENDING',
    created_at      timestamptz  not null DEFAULT now(),
    processed_at    timestamptz
);

comment on table outbox is '아웃박스 테이블';
comment on column outbox.id is 'UUID 아이디';
comment on column outbox.aggregate_type is '도메인 종류';
comment on column outbox.aggregate_id is '도메인 아이디';
comment on column outbox.event_type is '이벤트 종류 (오더 생성 등)';
comment on column outbox.payload is '전송 데이터';
comment on column outbox.status is 'outbox 관찰 상태 PENDING, PROCESSED';
comment on column outbox.created_at is '생성시간';
comment on column outbox.processed_at is '처리시간';

/**
enum check
*/
alter table outbox
    add constraint chk_outbox_status check (status in ('PENDING', 'PROCESSED'));

/**
폴링 조회
*/
create index idx_outbox_status_created_at
    on outbox (status, created_at)
    where status = 'PENDING';