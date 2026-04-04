create table if not exists catalogue.categories
(
    id         serial primary key,
    title      varchar(50) not null,
    parent_id  integer references catalogue.categories (id)
);

create table if not exists catalogue.products
(
    id           serial primary key,
    title        varchar(50) not null,
    description  varchar(1000) not null,
    category_id  integer references catalogue.categories (id)
);

create index if not exists idx_categories_parent_id on catalogue.categories (parent_id);
create index if not exists idx_products_category_id on catalogue.products (category_id);
