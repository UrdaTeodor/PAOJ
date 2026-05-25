package ro.unibuc.fitness.model;

import java.time.LocalDate;

public class Workout implements Printable {

    private int id;

    private int memberId;

    private LocalDate workoutDate;

    private int durationMin;

    private String notes;

    public Workout(int id, int memberId, LocalDate workoutDate, int durationMin, String notes) {
        this.id = id;
        this.memberId = memberId;
        this.workoutDate = workoutDate;
        this.durationMin = durationMin;
        this.notes = notes;
    }

    public Workout(int memberId, LocalDate workoutDate, int durationMin, String notes) {
        this(0, memberId, workoutDate, durationMin, notes);
    }

    public int getId() {
        return id;
    }

    public int getMemberId() {
        return memberId;
    }

    public LocalDate getWorkoutDate() {
        return workoutDate;
    }

    public int getDurationMin() {
        return durationMin;
    }

    public String getNotes() {
        return notes;
    }

    @Override
    public String printDetails() {
        return "Workout: " + id +
                " | member " + memberId +
                " | " + workoutDate +
                " | " + durationMin + " min" +
                (notes != null && !notes.isBlank() ? " | " + notes : "");
    }
}
