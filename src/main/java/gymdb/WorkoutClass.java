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
