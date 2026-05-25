package ro.unibuc.fitness.model;

public class Exercise implements Printable {

    private int id;

    private String name;

    private MuscleGroup muscleGroup;

    private ExerciseType exerciseType;

    public Exercise(int id, String name, MuscleGroup muscleGroup, ExerciseType exerciseType) {
        this.id = id;
        this.name = name;
        this.muscleGroup = muscleGroup;
        this.exerciseType = exerciseType;
    }

    public Exercise(String name, MuscleGroup muscleGroup, ExerciseType exerciseType) {
        this(0, name, muscleGroup, exerciseType);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public MuscleGroup getMuscleGroup() {
        return muscleGroup;
    }

    public ExerciseType getExerciseType() {
        return exerciseType;
    }

    @Override
    public String printDetails() {
        return "Exercise: " + id +
                " | " + name +
                " | " + muscleGroup +
                " | " + exerciseType;
    }
}
