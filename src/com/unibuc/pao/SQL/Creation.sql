create table app_user (
    user_id number(9) constraint user_prk primary key,
    username varchar2(32) not null constraint user_username_unique unique,
    email varchar2(255) not null constraint user_email_unique unique,
    user_password varchar2(255) not null,
    first_name varchar2(32) not null,
    last_name varchar2(32) not null,
    user_role varchar2(16) not null,
    constraint user_check_role check (user_role in ('STUDENT', 'TEACHER', 'ADMIN'))
);

create table app_group (
    group_id number(4) constraint group_prk primary key,
    year number(1) not null,
    group_nr number(2) not null,
    constraint group_unique_year_number unique(year, group_nr)
);

create table student (
    user_id number(9) constraint student_prk primary key,
    group_id number(4) not null,
    join_year number(4) not null,
    constraint student_subentity_user foreign key (user_id) references app_user(user_id) on delete cascade,
    constraint student_in_group foreign key (group_id) references app_group(group_id)
);

create table teacher (
    user_id number(9) constraint teacher_prk primary key,
    constraint teacher_subentity_user foreign key (user_id) references app_user(user_id) on delete cascade
);

create table app_admin (
    user_id number(9) constraint admin_prk primary key,
    constraint admin_subentity_user foreign key (user_id) references app_user(user_id) on delete cascade
);

create table course (
    course_id number(6) constraint course_prk primary key,
    year number(4) not null,
    title varchar2(64) not null
);

create table group_course (
    group_course_id number(7) constraint group_course_prk primary key,
    group_id number(4) not null,
    course_id number(6) not null,
    constraint group_course_unique unique(group_id, course_id),
    constraint group_course_fk_group foreign key(group_id) references app_group(group_id),
    constraint group_course_fk_course foreign key(course_id) references course(course_id)
);

create sequence grade_seq
    start with 1
    increment by 1
    nocache
    nocycle;

create table grade (
    grade_id number(9) constraint grade_prk primary key,
    group_course_id number(7) not null,
    student_id number(9) not null,
    grade_value number(2) default -1 not null,
    grade_time timestamp,
    constraint grade_fk_group_course foreign key(group_course_id) references group_course(group_course_id) on delete cascade,
    constraint grade_fk_student foreign key(student_id) references student(user_id) on delete cascade
);

create table permanent_grade (
    permanent_grade_id number(9) constraint permanent_grade_prk primary key,
    course_id number(6) not null,
    student_id number(9) not null,
    grade_value number(2) not null,
    constraint permanent_grade_fk_course foreign key(course_id) references course(course_id),
    constraint permanent_grade_fk_student foreign key(student_id) references student(user_id)
);

create table assigned_course (
    group_id number(4),
    course_id number(6),
    teacher_id number(9) not null,
    course_info varchar2(255) default '',
    constraint assigned_course_pk primary key(group_id, course_id),
    constraint assigned_course_fk_group foreign key(group_id) references app_group(group_id),
    constraint assigned_course_fk_course foreign key(course_id) references course(course_id),
    constraint assigned_course_fk_teacher foreign key(teacher_id) references teacher(user_id) 
);

create table announcement (
    announcement_id number(9) constraint announcement_id primary key,
    author_id number(9) not null,
    content varchar2(255) not null,
    created timestamp not null
);

create or replace trigger insert_grades_after_create_group_course
after insert on group_course
for each row
begin
    insert into grade (grade_id, group_course_id, student_id, grade_value, grade_time)
    select grade_seq.nextval, :new.group_course_id, s.user_id, -1, null
    from student s
    where s.group_id = :new.group_id;
end;
/

create or replace trigger insert_grades_after_create_student
after insert on student
for each row
begin
    insert into grade (grade_id, group_course_id, student_id, grade_value, grade_time)
    select grade_seq.nextval, gc.group_course_id, :new.user_id, -1, null
    from group_course gc
    where gc.group_id = :new.group_id;
end;
/

commit;

/*
drop trigger insert_grades_after_create_student;
drop trigger insert_grades_after_create_group_course;
drop table announcement;
drop table assigned_course;
drop table permanent_grade;
drop table grade;
drop sequence grade_seq;
drop table group_course;
drop table course;
drop table app_admin;
drop table teacher;
drop table student;
drop table app_group;
drop table app_user;
*/