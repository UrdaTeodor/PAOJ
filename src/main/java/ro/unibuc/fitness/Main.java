package ro.unibuc.fitness;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Scanner;

import ro.unibuc.fitness.config.DatabaseInitializer;
import ro.unibuc.fitness.model.Achievement;
import ro.unibuc.fitness.model.BodyMeasurement;
import ro.unibuc.fitness.model.Exercise;
import ro.unibuc.fitness.model.ExerciseType;
import ro.unibuc.fitness.model.FitnessGoal;
import ro.unibuc.fitness.model.GoalStatus;
import ro.unibuc.fitness.model.GoalType;
import ro.unibuc.fitness.model.Member;
import ro.unibuc.fitness.model.MuscleGroup;
import ro.unibuc.fitness.model.NutritionLog;
import ro.unibuc.fitness.model.Trainer;
import ro.unibuc.fitness.model.Workout;
import ro.unibuc.fitness.model.WorkoutExercise;
import ro.unibuc.fitness.repository.AchievementRepository;
import ro.unibuc.fitness.repository.BodyMeasurementRepository;
import ro.unibuc.fitness.repository.ExerciseRepository;
import ro.unibuc.fitness.repository.FitnessGoalRepository;
import ro.unibuc.fitness.repository.MemberRepository;
import ro.unibuc.fitness.repository.NutritionLogRepository;
import ro.unibuc.fitness.repository.TrainerRepository;
import ro.unibuc.fitness.repository.WorkoutExerciseRepository;
import ro.unibuc.fitness.repository.WorkoutRepository;
import ro.unibuc.fitness.service.AchievementService;
import ro.unibuc.fitness.service.AuditService;
import ro.unibuc.fitness.service.ExerciseService;
import ro.unibuc.fitness.service.GoalService;
import ro.unibuc.fitness.service.MeasurementService;
import ro.unibuc.fitness.service.MemberService;
import ro.unibuc.fitness.service.NutritionService;
import ro.unibuc.fitness.service.TrainerService;
import ro.unibuc.fitness.service.WorkoutService;

public class Main {

    private final Scanner scanner = new Scanner(System.in);

    private final MemberService memberService;
    private final TrainerService trainerService;
    private final ExerciseService exerciseService;
    private final WorkoutService workoutService;
    private final GoalService goalService;
    private final MeasurementService measurementService;
    private final NutritionService nutritionService;
    private final AchievementService achievementService;

    public Main() {
        AuditService audit = AuditService.getInstance();

        MemberRepository memberRepo = new MemberRepository();
        TrainerRepository trainerRepo = new TrainerRepository();
        ExerciseRepository exerciseRepo = new ExerciseRepository();
        WorkoutRepository workoutRepo = new WorkoutRepository();
        WorkoutExerciseRepository workoutExerciseRepo = new WorkoutExerciseRepository();
        FitnessGoalRepository goalRepo = new FitnessGoalRepository();
        BodyMeasurementRepository measurementRepo = new BodyMeasurementRepository();
        NutritionLogRepository nutritionRepo = new NutritionLogRepository();
        AchievementRepository achievementRepo = new AchievementRepository();

        this.memberService = new MemberService(memberRepo, workoutRepo, audit);
        this.trainerService = new TrainerService(trainerRepo, audit);
        this.exerciseService = new ExerciseService(exerciseRepo, audit);
        this.workoutService = new WorkoutService(workoutRepo, workoutExerciseRepo, memberRepo, exerciseRepo, audit);
        this.goalService = new GoalService(goalRepo, memberRepo, audit);
        this.measurementService = new MeasurementService(measurementRepo, memberRepo, audit);
        this.nutritionService = new NutritionService(nutritionRepo, memberRepo, audit);
        this.achievementService = new AchievementService(achievementRepo, memberRepo, audit);
    }

    public static void main(String[] args) {
        DatabaseInitializer.initializeDatabase();

        Main app = new Main();
        app.run();
    }

    public void run() {
        while (true) {
            printMenu();

            try {
                int option = readInt("Choose option: ");

                switch (option) {
                    case 1 -> addMember();
                    case 2 -> listMembers();
                    case 3 -> addTrainer();
                    case 4 -> listTrainers();
                    case 5 -> addExercise();
                    case 6 -> listExercises();
                    case 7 -> reportExercisesByMuscleGroup();
                    case 8 -> createWorkout();
                    case 9 -> addExerciseToWorkout();
                    case 10 -> listWorkoutsForMember();
                    case 11 -> listExercisesForWorkout();
                    case 12 -> setGoal();
                    case 13 -> listGoalsForMember();
                    case 14 -> updateGoalStatus();
                    case 15 -> listActiveGoals();
                    case 16 -> addMeasurement();
                    case 17 -> listMeasurementsForMember();
                    case 18 -> reportAverageWeight();
                    case 19 -> addNutritionEntry();
                    case 20 -> reportDailyCalories();
                    case 21 -> awardAchievement();
                    case 22 -> listAchievements();
                    case 23 -> deleteMember();
                    case 24 -> deleteWorkout();
                    case 0 -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("""

                ===== FITNESS TRACKER MENU =====
                -- Members & Trainers --
                 1. Add member
                 2. List members
                 3. Add trainer
                 4. List trainers
                -- Exercises --
                 5. Add exercise
                 6. List exercises
                 7. Report: exercises grouped by muscle group
                -- Workouts --
                 8. Create workout
                 9. Add exercise to workout
                10. List workouts for member
                11. List exercises for workout
                -- Goals --
                12. Set fitness goal
                13. List goals for member
                14. Update goal status
                15. List all active goals
                -- Measurements --
                16. Add body measurement
                17. List measurements for member
                18. Report: average weight for member
                -- Nutrition --
                19. Add nutrition entry
                20. Report: daily calories for member
                -- Achievements --
                21. Award achievement
                22. List achievements for member
                -- Delete --
                23. Delete member
                24. Delete workout
                 0. Exit
                """);
    }

    private void addMember() {
        String name = readString("Name: ");
        String email = readString("Email: ");
        int age = readInt("Age: ");
        Double height = readOptionalDouble("Height (cm, blank to skip): ");

        memberService.addMember(name, email, age, height);
        System.out.println("Member added.");
    }

    private void listMembers() {
        List<Member> members = memberService.getAllMembers();
        if (members.isEmpty()) {
            System.out.println("No members registered.");
            return;
        }
        for (Member m : members) {
            System.out.println(m.printDetails());
        }
    }

    private void addTrainer() {
        String name = readString("Name: ");
        String email = readString("Email: ");
        String specialty = readString("Specialty: ");

        trainerService.addTrainer(name, email, specialty);
        System.out.println("Trainer added.");
    }

    private void listTrainers() {
        List<Trainer> trainers = trainerService.getAllTrainers();
        if (trainers.isEmpty()) {
            System.out.println("No trainers registered.");
            return;
        }
        for (Trainer t : trainers) {
            System.out.println(t.printDetails());
        }
    }

    private void addExercise() {
        String name = readString("Exercise name: ");
        System.out.println("Muscle groups: " + java.util.Arrays.toString(MuscleGroup.values()));
        MuscleGroup mg = MuscleGroup.valueOf(readString("Muscle group: ").toUpperCase());
        System.out.println("Types: " + java.util.Arrays.toString(ExerciseType.values()));
        ExerciseType type = ExerciseType.valueOf(readString("Type: ").toUpperCase());

        exerciseService.addExercise(name, mg, type);
        System.out.println("Exercise added.");
    }

    private void listExercises() {
        List<Exercise> exercises = exerciseService.getAllExercises();
        if (exercises.isEmpty()) {
            System.out.println("No exercises registered.");
            return;
        }
        for (Exercise e : exercises) {
            System.out.println(e.printDetails());
        }
    }

    private void reportExercisesByMuscleGroup() {
        var grouped = exerciseService.getExercisesGroupedByMuscleGroup();
        if (grouped.isEmpty()) {
            System.out.println("No exercises registered.");
            return;
        }
        for (var entry : grouped.entrySet()) {
            System.out.println("== " + entry.getKey() + " ==");
            for (Exercise ex : entry.getValue()) {
                System.out.println("   " + ex.printDetails());
            }
        }
    }

    private void createWorkout() {
        int memberId = readInt("Member id: ");
        LocalDate date = LocalDate.parse(readString("Workout date (YYYY-MM-DD): "));
        int duration = readInt("Duration (min): ");
        String notes = readString("Notes (optional): ");

        workoutService.createWorkout(memberId, date, duration, notes);
        System.out.println("Workout created.");
    }

    private void addExerciseToWorkout() {
        int workoutId = readInt("Workout id: ");
        int exerciseId = readInt("Exercise id: ");
        int sets = readInt("Sets: ");
        int reps = readInt("Reps: ");
        Double weight = readOptionalDouble("Weight kg (blank to skip): ");

        workoutService.addExerciseToWorkout(workoutId, exerciseId, sets, reps, weight);
        System.out.println("Exercise added to workout.");
    }

    private void listWorkoutsForMember() {
        int memberId = readInt("Member id: ");
        List<Workout> workouts = workoutService.getWorkoutsForMember(memberId);
        if (workouts.isEmpty()) {
            System.out.println("No workouts for this member.");
            return;
        }
        for (Workout w : workouts) {
            System.out.println(w.printDetails());
        }
        System.out.println("Total minutes: " + workoutService.getTotalMinutesForMember(memberId));
    }

    private void listExercisesForWorkout() {
        int workoutId = readInt("Workout id: ");
        List<WorkoutExercise> items = workoutService.getExercisesForWorkout(workoutId);
        if (items.isEmpty()) {
            System.out.println("No exercises in this workout.");
            return;
        }
        for (WorkoutExercise we : items) {
            System.out.println(we.printDetails());
        }
    }

    private void setGoal() {
        int memberId = readInt("Member id: ");
        System.out.println("Goal types: " + java.util.Arrays.toString(GoalType.values()));
        GoalType type = GoalType.valueOf(readString("Goal type: ").toUpperCase());
        double target = Double.parseDouble(readString("Target value: "));
        LocalDate deadline = LocalDate.parse(readString("Deadline (YYYY-MM-DD): "));

        goalService.setGoal(memberId, type, target, deadline);
        System.out.println("Goal set.");
    }

    private void listGoalsForMember() {
        int memberId = readInt("Member id: ");
        List<FitnessGoal> goals = goalService.getGoalsForMember(memberId);
        if (goals.isEmpty()) {
            System.out.println("No goals for this member.");
            return;
        }
        for (FitnessGoal g : goals) {
            System.out.println(g.printDetails());
        }
    }

    private void updateGoalStatus() {
        int goalId = readInt("Goal id: ");
        System.out.println("Statuses: " + java.util.Arrays.toString(GoalStatus.values()));
        GoalStatus status = GoalStatus.valueOf(readString("New status: ").toUpperCase());

        goalService.updateGoalStatus(goalId, status);
        System.out.println("Goal status updated.");
    }

    private void listActiveGoals() {
        List<FitnessGoal> active = goalService.getActiveGoals();
        if (active.isEmpty()) {
            System.out.println("No active goals.");
            return;
        }
        for (FitnessGoal g : active) {
            System.out.println(g.printDetails());
        }
    }

    private void addMeasurement() {
        int memberId = readInt("Member id: ");
        LocalDate date = LocalDate.parse(readString("Date (YYYY-MM-DD): "));
        double weight = Double.parseDouble(readString("Weight (kg): "));
        Double bodyFat = readOptionalDouble("Body fat % (blank to skip): ");

        measurementService.addMeasurement(memberId, date, weight, bodyFat);
        System.out.println("Measurement added.");
    }

    private void listMeasurementsForMember() {
        int memberId = readInt("Member id: ");
        List<BodyMeasurement> items = measurementService.getMeasurementsForMember(memberId);
        if (items.isEmpty()) {
            System.out.println("No measurements for this member.");
            return;
        }
        for (BodyMeasurement m : items) {
            System.out.println(m.printDetails());
        }
    }

    private void reportAverageWeight() {
        int memberId = readInt("Member id: ");
        OptionalDouble avg = measurementService.getAverageWeightForMember(memberId);
        if (avg.isPresent()) {
            System.out.printf("Average weight: %.2f kg%n", avg.getAsDouble());
        } else {
            System.out.println("No measurements recorded.");
        }
    }

    private void addNutritionEntry() {
        int memberId = readInt("Member id: ");
        LocalDate date = LocalDate.parse(readString("Date (YYYY-MM-DD): "));
        int calories = readInt("Calories: ");
        Double protein = readOptionalDouble("Protein g (blank to skip): ");
        Double carbs = readOptionalDouble("Carbs g (blank to skip): ");
        Double fats = readOptionalDouble("Fats g (blank to skip): ");

        nutritionService.addEntry(memberId, date, calories, protein, carbs, fats);
        System.out.println("Nutrition entry added.");
    }

    private void reportDailyCalories() {
        int memberId = readInt("Member id: ");
        Map<LocalDate, Integer> map = nutritionService.getCaloriesByDate(memberId);
        if (map.isEmpty()) {
            System.out.println("No nutrition entries.");
            return;
        }
        map.forEach((date, calories) ->
                System.out.println(date + " : " + calories + " kcal")
        );
    }

    private void awardAchievement() {
        int memberId = readInt("Member id: ");
        String title = readString("Achievement title: ");
        LocalDate date = LocalDate.parse(readString("Awarded date (YYYY-MM-DD): "));

        achievementService.awardAchievement(memberId, title, date);
        System.out.println("Achievement awarded.");
    }

    private void listAchievements() {
        int memberId = readInt("Member id: ");
        List<Achievement> items = achievementService.getAchievementsForMember(memberId);
        if (items.isEmpty()) {
            System.out.println("No achievements for this member.");
            return;
        }
        for (Achievement a : items) {
            System.out.println(a.printDetails());
        }
    }

    private void deleteMember() {
        int id = readInt("Member id to delete: ");
        memberService.deleteMember(id);
        System.out.println("Member deleted.");
    }

    private void deleteWorkout() {
        int id = readInt("Workout id to delete: ");
        workoutService.deleteWorkout(id);
        System.out.println("Workout deleted.");
    }

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(scanner.nextLine().trim());
    }

    private Double readOptionalDouble(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? null : Double.parseDouble(input);
    }
}
