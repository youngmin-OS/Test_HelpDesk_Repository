set names utf8mb4;

create database if not exists helpdesk character set utf8mb4;
use helpdesk;

-- 1) 다른 테이블이 참조하므로 teams가 가장 먼저
create table if not exists teams (
    id int auto_increment primary key,
    name varchar(100) not null unique
);

-- 2) users → teams 참조
create table if not exists users (
    id int auto_increment primary key,
    login_id varchar(50) not null unique,
    name varchar(100) not null,
    dept varchar(100) not null,
    team_id int null,                      

    constraint fk_users_team foreign key (team_id) references teams(id)
);

-- 3) help → users, teams 참조
create table if not exists help (
    id int auto_increment primary key,
    user_id int not null,
    team_id int not null,                  -- 담당 팀
    user_dept varchar(100) not null,       -- 요청자 부서
    manager_id int null,
    accept_time datetime null,
    request text not null,
    status varchar(20) not null default '접수',
    create_time datetime not null default CURRENT_TIMESTAMP,
    complete_note text null,
    complete_time datetime null,
    delete_time datetime null,

    foreign key (user_id) references users(id),
    foreign key (manager_id) references users(id),
    constraint fk_help_team foreign key (team_id) references teams(id),
    constraint chk_help_status check (status in ('접수', '진행 중', '완료'))
);

-- 기본 팀 데이터 (teams 생성 뒤에 와야 함)
insert into teams (name)
select 'PI/IT' where not exists (select 1 from teams where name = 'PI/IT');

insert into teams (name)
select '인사총무팀' where not exists (select 1 from teams where name = '인사총무팀');