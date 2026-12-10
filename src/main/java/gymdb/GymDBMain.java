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



        }
    }
}
