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
