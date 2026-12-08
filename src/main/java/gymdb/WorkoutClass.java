package gymdb;

import jakarta.persistence.*;

@Entity
public class WorkoutClass {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;
    public enum Weekday {Monday, Tuesday, Wednesday, Thursday, Friday, Saturday, Sunday}
    @Enumerated(EnumType.STRING)
    private Weekday weekday;


}
