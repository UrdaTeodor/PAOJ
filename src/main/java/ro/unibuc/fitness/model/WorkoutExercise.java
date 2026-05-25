package ro.unibuc.fitness.model;

public class WorkoutExercise implements Printable {

    private int id;

    private int workoutId;

    private int exerciseId;

    private int sets;

    private int reps;

    private Double weightKg;

    public WorkoutExercise(int id, int workoutId, int exerciseId, int sets, int reps, Double weightKg) {
        this.id = id;
        this.workoutId = workoutId;
        this.exerciseId = exerciseId;
        this.sets = sets;
        this.reps = reps;
        this.weightKg = weightKg;
    }

    public WorkoutExercise(int workoutId, int exerciseId, int sets, int reps, Double weightKg) {
        this(0, workoutId, exerciseId, sets, reps, weightKg);
    }

    public int getId() {
        return id;
    }

    public int getWorkoutId() {
        return workoutId;
    }

    public int getExerciseId() {
        return exerciseId;
    }

    public int getSets() {
        return sets;
    }

    public int getReps() {
        return reps;
    }

    public Double getWeightKg() {
        return weightKg;
    }

    @Override
    public String printDetails() {
        return "WorkoutExercise: " + id +
                " | workout " + workoutId +
                " | exercise " + exerciseId +
                " | " + sets + "x" + reps +
                (weightKg != null ? " @ " + weightKg + " kg" : "");
    }
}
