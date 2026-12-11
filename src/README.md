### SQL-kod  
  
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
  
  

### Java-kod  
  
***GymDBMain:***  
package gymdb;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.PersistenceConfiguration;

import java.time.LocalTime;


public class GymDBMain {
    static void main() {
        PersistenceConfiguration config = new PersistenceConfiguration("mysql")
                .managedClass(Instructor.class)
                .managedClass(WorkoutClass.class)
                .property("hibernate.show_sql", "true")
                .property("hibernate.format_sql", "true")
                .property("hibernate.highlight_sql", "true")
                .property("hibernate.hbm2ddl.auto", "update")
                .property("jakarta.persistence.jdbc.url", System.getenv("MYSQL_URL"))
                .property("jakarta.persistence.jdbc.user", System.getenv("MYSQL_USER"))
                .property("jakarta.persistence.jdbc.password", System.getenv("MYSQL_PASS"));

        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory(config);
             EntityManager em = emf.createEntityManager()) {

            //Skapa nytt pass till workout_class med create-metoden.
            var wcr = new WorkoutClassRepository(emf);

            //Skapa nytt pass med create
            WorkoutClass newWorkoutClass = new WorkoutClass();
            newWorkoutClass.setName("Boxing");
            newWorkoutClass.setWeekday(WorkoutClass.Weekday.Friday);
            newWorkoutClass.setStartTime(LocalTime.parse("18:00:00"));
            newWorkoutClass.setMaxSpots(16);
            newWorkoutClass.setInstructor(em.getReference(Instructor.class, 2));

            wcr.create(newWorkoutClass);
            IO.println("Nytt pass sparat: " + newWorkoutClass.getId() +  newWorkoutClass.getName());

            //Hitta ett pass med findById
            var result = wcr.findById(2);
            IO.println("Pass med id: " + result.getId() +
                    "\nPass: " + result.getName() +
                    "\nDag: " + result.getWeekday() +
                    "\nStarttid: " + result.getStartTime() +
                    "\nMax antal platser: " + result.getMaxSpots() +
                    "\nInstruktör: " + result.getInstructor().getName());

            //Använda findAll
            var allClasses = wcr.findAll();
            allClasses.forEach(wc -> IO.println(wc.getId() + " " + wc.getName()
            + " " + wc.getWeekday() + " " + wc.getStartTime() + " " + wc.getMaxSpots() + " " +
                    wc.getInstructor().getId() + " " + wc.getInstructor().getName()));

            //Hitta enligt veckodag
            var weekdayClasses = wcr.findByWeekday(WorkoutClass.Weekday.Tuesday);
            weekdayClasses.forEach(wc -> IO.println(wc.getId() + " " + wc.getName()
                    + " " + wc.getWeekday() + " " + wc.getStartTime() + " " + wc.getMaxSpots() + " " +
                    wc.getInstructor().getId() + " " + wc.getInstructor().getName()));

            //Uppdatera pass med id 3
            WorkoutClass workoutClass3 = new WorkoutClass(3, "Yoga", WorkoutClass.Weekday.Thursday,
                    LocalTime.parse("18:30:00"), 15, em.getReference(Instructor.class, 1));
            wcr.update(workoutClass3);
            var updateResult = wcr.findById(3);
            IO.println("Pass med id: " + updateResult.getId() +
                    "\nPass: " + updateResult.getName() +
                    "\nDag: " + updateResult.getWeekday() +
                    "\nStarttid: " + updateResult.getStartTime() +
                    "\nMax antal platser: " + updateResult.getMaxSpots() +
                    "\nInstruktör: " + updateResult.getInstructor().getName());

            //Ta bort pass 4
            wcr.delete(4);
            if (wcr.findById(4) == null)
                IO.println("Passet har tagits bort.");
            else
                IO.println("Passet är kvar.");

        }
    }
}
  
***Instructor***  
package gymdb;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "instructor")
public class Instructor {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Integer id;

    private String name;
    private String phone;

    @OneToMany(mappedBy = "instructor")
    private List<WorkoutClass> workoutClasses = new ArrayList<>();


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
  
***WorkoutClass***  
package gymdb;

import jakarta.persistence.*;

import java.time.LocalTime;

@Entity
@Table(name = "workout_class")
public class WorkoutClass {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Integer id;

    private String name;
    public enum Weekday {Monday, Tuesday, Wednesday, Thursday, Friday, Saturday, Sunday}
    @Enumerated(EnumType.STRING)
    private Weekday weekday;
    @Column(name = "start_time")
    private LocalTime startTime;
    @Column(name = "max_spots")
    private int maxSpots;
    @ManyToOne
    @JoinColumn(name = "instructor_id",  nullable = false)
    private Instructor instructor;

    public WorkoutClass() {}

    public WorkoutClass(int id, String name, Weekday weekday, LocalTime startTime,
                        int maxSpots, Instructor instructor) {
        this.id = id;
        this.name = name;
        this.weekday = weekday;
        this.startTime = startTime;
        this.maxSpots = maxSpots;
        this.instructor = instructor;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Weekday getWeekday() {
        return weekday;
    }

    public void setWeekday(Weekday weekday) {
        this.weekday = weekday;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public int getMaxSpots() {
        return maxSpots;
    }

    public void setMaxSpots(int maxSpots) {
        this.maxSpots = maxSpots;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }
}
  
***WorkoutClassRepository***  
package gymdb;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public class WorkoutClassRepository {

    private EntityManagerFactory emf;

    public WorkoutClassRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public WorkoutClass create(WorkoutClass workoutClass) {
        try (var em = emf.createEntityManager()) {
            var tx = em.getTransaction();
            tx.begin();
            em.persist(workoutClass);
            tx.commit();
            em.refresh(workoutClass);
            return workoutClass;
        }
    }

    public WorkoutClass findById(int id) {
        try (var em = emf.createEntityManager()) {
            return em.find(WorkoutClass.class, id);
        }
    }

    public List<WorkoutClass> findAll() {
        try (var em = emf.createEntityManager()) {
            return em.createQuery("select wc from WorkoutClass wc",
                    WorkoutClass.class)
                    .getResultList();
        }
    }

    public WorkoutClass update(WorkoutClass workoutClass) {
        return inTransaction(em -> em.merge(workoutClass));
    }

    //delete
    public void delete(int id) {
        inTransactionVoid(em -> {
            var workoutClass = em.find(WorkoutClass.class, id);
            if (workoutClass != null)
                em.remove(workoutClass);
        });

    }

    public WorkoutClass inTransaction(Function<EntityManager, WorkoutClass> work) {
        try (var em = emf.createEntityManager()) {
            var tx = em.getTransaction();
            try {
                tx.begin();
                WorkoutClass result = work.apply(em);
                em.merge(result);
                tx.commit();
                return result;
            } catch (Exception e) {
                if (!tx.isActive())
                    tx.rollback();
                throw e;
            }
        }
    }

    public void inTransactionVoid(Consumer<EntityManager> work) {
        try (var em = emf.createEntityManager()) {
            var tx = em.getTransaction();
            try {
                tx.begin();
                work.accept(em);
                tx.commit();
            } catch (Exception e) {
                if (!tx.isActive())
                    tx.rollback();
                throw e;
            }
        }
    }

    public List<WorkoutClass> findByWeekday(WorkoutClass.Weekday weekday) {
        try (var em = emf.createEntityManager()) {
            return em.createQuery("select w from WorkoutClass w where w.weekday = :weekday", WorkoutClass.class)
                    .setParameter("weekday", weekday)
                    .getResultList();
        }
    }
}
