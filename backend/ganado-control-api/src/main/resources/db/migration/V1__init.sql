-- Usuarios
create table app_user (
  id bigserial primary key,
  username varchar(80) not null unique,
  password_hash varchar(255) not null,
  role varchar(30) not null,
  enabled boolean not null default true,
  created_at timestamp not null default now()
);

-- Camión / Viaje
create table truck_trip (
  id bigserial primary key,
  trip_date date not null,
  zone varchar(120),
  freight_cost numeric(12,2) not null default 0,
  slaughter_cost numeric(12,2) not null default 0,
  notes varchar(500),
  status varchar(30) not null default 'OPEN',
  created_at timestamp not null default now()
);

-- Res por camión
create table cattle (
  id bigserial primary key,
  truck_trip_id bigint not null references truck_trip(id) on delete cascade,
  cattle_number varchar(50) not null,
  live_weight_lbs numeric(12,2) not null,
  buy_price_per_lb numeric(12,2) not null,
  created_at timestamp not null default now(),
  constraint uq_cattle_trip_number unique (truck_trip_id, cattle_number)
);

-- Procesamiento por res
create table cattle_processing (
  id bigserial primary key,
  cattle_id bigint not null unique references cattle(id) on delete cascade,
  processed_weight_lbs numeric(12,2) not null,
  created_at timestamp not null default now()
);

-- Despiece por res
create table cattle_butchering (
  id bigserial primary key,
  cattle_id bigint not null unique references cattle(id) on delete cascade,
  front_lbs numeric(12,2) not null default 0,
  middle_lbs numeric(12,2) not null default 0,
  rear_lbs numeric(12,2) not null default 0,
  created_at timestamp not null default now()
);

-- Subproducto: menudo
create table cattle_byproduct (
  id bigserial primary key,
  cattle_id bigint not null references cattle(id) on delete cascade,
  type varchar(30) not null,
  price numeric(12,2) not null default 0,
  sold boolean not null default true,
  created_at timestamp not null default now()
);

create index idx_cattle_trip on cattle(truck_trip_id);
