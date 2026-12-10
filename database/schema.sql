set names utf8mb4;

create database if not exists helpdesk character set utf8mb4;
use helpdesk;

create table if not exists users (
    id int auto_increment primary key,
    name varchar(100) not null,
    dept varchar(100) not null
);

create table if not exists help (
    id int auto_increment primary key,
    user_id int not null,
    manager_id int null,
    request text not null,
    status varchar(20) not null default '접수',
    create_time datetime not null default CURRENT_TIMESTAMP,
    complete_note text null,
    complete_time datetime null,
    delete_time datetime null,

    foreign key (user_id) references users(id),
    foreign key (manager_id) references users(id),
    check (status in ('접수', '처리 중', '완료'))
);

create table if not exists teams(
    id int auto_increment primary key,
    name varchar(100) not null unique
);

insert into teams(name)
select 'PI/IT' where not exists(select 1 from teams where name = 'PI/IT');

insert into teams (name)
select '인사총무팀' where not exists (select 1 from teams where name = '인사총무팀');

insert into teams (name)
select '경영지원팀' where not exists (select 1 from teams where name = '경영지원팀');