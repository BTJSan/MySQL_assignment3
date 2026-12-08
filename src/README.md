## SQL-kod  
  
***1.***  
drop database if exists gymdb;
create database gymdb;
use gymdb;

create table instructor (  
id int primary key auto_increment,  
name varchar(255) not null ,  
phone varchar(20) not null  
);  
create table workout_class (  
id int primary key auto_increment,  
name varchar(255) not null,  
weekday enum ('Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday') not null,  
start_time time not null,  
max_spots int not null check ( max_spots > 0 ),  
instructor_id int not null,  
foreign key (instructor_id) references instructor (id)  
);  
  
***2.***  
insert into instructor (name, phone)  
values ('Johanna Skalmansson', '0701223344'),  
('Sara Tulpansson', '0702334455');  
  
insert into workout_class (name, weekday, start_time, max_spots, instructor_id)  
values ('Crossfit', 'Monday', '16:00', 20, 1),  
('Spinning', 'Tuesday', '17:30', 25, 1),  
('Yoga', 'Thursday', '18:00', 15, 1),  
('HIIT', 'Saturday', '10:30', 18, 1);  
  
***3.***  
select name, weekday, start_time  
from workout_class  
where weekday = 'Monday'  
order by start_time asc;  
  
        name        weekday     start_time  
    1   Spinning    Tuesday     17:30:00
================================  

select workout_class.name, instructor.name  
from workout_class  
left join instructor on instructor.id = workout_class.instructor_id;  
  
        workout_class.name  instructor.name  
    1   Crossfit            Johanna Skalmansson
    2   Spinning            Johanna Skalmansson
    3   Yoga                Johanna Skalmansson
    4   HIIT                Johanna Skalmansson  
================================  

select instructor.id, instructor.name, count(instructor_id)  
from instructor  
left join workout_class on instructor.id = workout_class.instructor_id  
group by instructor.id, instructor.name;  
  
        id      name                count(instructor_id)  
    1   1       Johanna Skalmansson                    4  
    2   2       Sara Tulpansson                        0  
================================  

select instructor.id, instructor.name  
from instructor  
left join workout_class on instructor.id = workout_class.instructor_id  
where workout_class.instructor_id is null;  
  
        id      name  
    1   2       Sara Tulpansson
