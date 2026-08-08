create table orders
(
    id         uuid         not null primary key,
    product    varchar(255) not null,
    quantity   integer      not null,
    status     varchar(50)  not null,
    created_at timestamptz  not null
);