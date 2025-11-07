insert into course values(1, 2, 'Programarea avansata pe obiecte in Java');
insert into course values(2, 2, 'Generic Course 1');
insert into course values(3, 2, 'Generic Course 2');

insert into app_group values(1, 1, 31);
insert into app_group values(2, 1, 32);
insert into app_group values(3, 1, 41);
insert into app_group values(4, 1, 42);
insert into app_group values(5, 2, 32);
insert into app_group values(6, 3, 32);

insert into app_user values(1, 'pacurariu.razvanMihai@info.ro', 'pacurariu.razvanMihai@info.ro', '123456', 'Razvan Mihai', 'Pacurariu', 'STUDENT');
    insert into student values(1, 5, 2023);
insert into app_user values(2, 'someone.else@info.ro', 'someone.else@info.ro', '123456', 'Else', 'Someone', 'STUDENT');
    insert into student values(2, 5, 2023);
insert into app_user values(3, 'different.year@info.ro', 'different.year@info.ro', '123456', 'Year', 'Different', 'STUDENT'); 
    insert into student values(3, 3, 2024);
insert into app_user values(4, 'different.group@info.ro', 'different.group@info.ro', '123456', 'GROUP', 'Different', 'STUDENT');
    insert into student values(4, 1, 2024);
insert into app_user values(5, 'radu.boriga@info.ro', 'radu.boriga@info.ro', '123456', 'Radu', 'Boriga', 'TEACHER');
    insert into teacher values(5);
insert into app_user values(6, 'prof1@info.ro', 'prof1@info.ro', '123456', 'Prof', 'One', 'TEACHER');
    insert into teacher values(6);
insert into app_user values(7, 'prof2@info.ro', 'prof2@info.ro', '123456', 'Prof', 'Two', 'TEACHER');
    insert into teacher values(7);
insert into app_user values(8, 'prof3@info.ro', 'prof3@info.ro', '123456', 'Prof', 'Three', 'TEACHER');
    insert into teacher values(8);
insert into app_user values(9, 'prof4@info.ro', 'prof4@info.ro', '123456', 'Prof', 'Four', 'TEACHER');
    insert into teacher values(9);
insert into app_user values(10, 'admin', 'admin@info.ro', 'Admin01pa55', 'Mihaita', 'Dragan', 'ADMIN');
    insert into app_admin values(10);
    
insert into assigned_course values(5, 1, 5, '');
insert into assigned_course values(5, 2, 6, '');
insert into assigned_course values(3, 3, 7, '');
insert into assigned_course values(1, 3, 8, '');

insert into group_course values(1, 5, 1);
insert into group_course values(2, 5, 2);
insert into group_course values(3, 3, 3);
insert into group_course values(4, 1, 3);
insert into group_course values(5, 2, 3);

update grade
set grade_value = 10, grade_time = current_timestamp
where group_course_id = 1 and student_id = 1;

insert into permanent_grade values(1, 3, 1, 10);
insert into permanent_grade values(2, 3, 2, 9);

commit;