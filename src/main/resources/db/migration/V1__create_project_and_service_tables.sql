create table projects (
    id bigserial primary key,
    name varchar(120) not null unique,
    description varchar(500),
    environment varchar(40) not null
);

create table services (
    id bigserial primary key,
    project_id bigint not null references projects(id) on delete cascade,
    name varchar(120) not null,
    base_url varchar(255) not null,
    health_path varchar(120) not null default '/actuator/health',
    active boolean not null default true
);

create index idx_services_project_id on services(project_id);

insert into projects (name, description, environment)
values
    ('API Platform', 'Core local services monitored by the health dashboard', 'LOCAL');

insert into services (project_id, name, base_url, health_path, active)
select id, 'EDC Payment Service', 'http://localhost:8088', '/actuator/health', true
from projects
where name = 'API Platform';

insert into services (project_id, name, base_url, health_path, active)
select id, 'Web Checkout Domain Service', 'http://localhost:8996', '/actuator/health', true
from projects
where name = 'API Platform';
