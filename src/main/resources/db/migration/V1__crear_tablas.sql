create table socios (
    id uuid primary key,
    nombre varchar(60) not null,
    apellido varchar(60) not null,
    email varchar(120) not null,
    telefono varchar(25),
    dni varchar(15) not null,
    fecha_alta timestamp(6) not null,
    activo boolean not null,
    constraint uk_socios_email unique (email),
    constraint uk_socios_dni unique (dni)
);

create table clases (
    id uuid primary key,
    nombre varchar(60) not null,
    instructor varchar(60) not null,
    fecha_hora_inicio timestamp(6) not null,
    duracion_minutos integer not null,
    cupo_maximo integer not null,
    activa boolean not null
);

create table reservas (
    id uuid primary key,
    id_socio uuid not null,
    id_clase uuid not null,
    estado varchar(20) not null,
    fecha_creacion timestamp(6) not null,
    fecha_confirmacion timestamp(6),
    penalizacion_aplicada numeric(10, 2),
    fecha_cancelacion timestamp(6),
    constraint fk_reservas_socio foreign key (id_socio) references socios (id),
    constraint fk_reservas_clase foreign key (id_clase) references clases (id),
    constraint ck_reservas_estado check (estado in ('PENDIENTE', 'CONFIRMADA', 'CANCELADA'))
);

create index idx_reservas_socio on reservas (id_socio);
create index idx_reservas_clase_estado on reservas (id_clase, estado);
