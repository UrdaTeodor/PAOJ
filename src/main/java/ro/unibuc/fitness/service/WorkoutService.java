package ro.unibuc.fitness.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import ro.unibuc.fitness.exception.EntityNotFoundException;
import ro.unibuc.fitness.exception.ValidationException;
import ro.unibuc.fitness.model.Workout;
import ro.unibuc.fitness.model.WorkoutExercise;
import ro.unibuc.fitness.repository.ExerciseRepository;
import ro.unibuc.fitness.repository.MemberRepository;
import ro.unibuc.fitness.repository.WorkoutExerciseRepository;
import ro.unibuc.fitness.repository.WorkoutRepository;

public class WorkoutService {

    private final WorkoutRepository repository;

    private final WorkoutExerciseRepository workoutExerciseRepository;

    private final MemberRepository memberRepository;

    private final ExerciseRepository exerciseRepository;

    private final AuditService audit;

    public WorkoutService(WorkoutRepository repository,
                          WorkoutExerciseRepository workoutExerciseRepository,
                          MemberRepository memberRepository,
                          ExerciseRepository exerciseRepository,
                          AuditService audit) {
        this.repository = repository;
        this.workoutExerciseRepository = workoutExerciseRepository;
        this.memberRepository = memberRepository;
        this.exerciseRepository = exerciseRepository;
        this.audit = audit;
    }

    public void createWorkout(int memberId, LocalDate date, int durationMin, String notes) {
        if (memberRepository.findById(memberId) == null) {
            throw new EntityNotFoundException("Member with id " + memberId + " not found.");
        }
        if (date == null) {
            throw new ValidationException("Workout date is required.");
        }
        if (durationMin <= 0) {
            throw new ValidationException("Duration must be positive.");
        }

        repository.create(new Workout(memberId, date, durationMin, notes));
        audit.log("CREATE_WORKOUT");
    }

    public void addExerciseToWorkout(int workoutId, int exerciseId, int sets, int reps, Double weightKg) {
        if (repository.findById(workoutId) == null) {
            throw new EntityNotFoundException("Workout with id " + workoutId + " not found.");
        }
        if (exerciseRepository.findById(exerciseId) == null) {
            throw new EntityNotFoundException("Exercise with id " + exerciseId + " not found.");
        }
        if (sets <= 0 || reps <= 0) {
            throw new ValidationException("Sets and reps must be positive.");
        }
        if (weightKg != null && weightKg < 0) {
            throw new ValidationException("Weight cannot be negative.");
        }

        workoutExerciseRepository.create(new WorkoutExercise(workoutId, exerciseId, sets, reps, weightKg));
        audit.log("ADD_EXERCISE_TO_WORKOUT");
    }

    public List<Workout> getAllWorkouts() {
        audit.log("LIST_WORKOUTS");
        return repository.findAll();
    }

    public List<Workout> getWorkoutsForMember(int memberId) {
        if (memberRepository.findById(memberId) == null) {
            throw new EntityNotFoundException("Member with id " + memberId + " not found.");
        }
        audit.log("LIST_WORKOUTS_FOR_MEMBER");
        return repository.findByMemberId(memberId).stream()
                .sorted(Comparator.comparing(Workout::getWorkoutDate).reversed())
                .toList();
    }

    public List<WorkoutExercise> getExercisesForWorkout(int workoutId) {
        if (repository.findById(workoutId) == null) {
            throw new EntityNotFoundException("Workout with id " + workoutId + " not found.");
        }
        audit.log("LIST_EXERCISES_FOR_WORKOUT");
        return workoutExerciseRepository.findByWorkoutId(workoutId);
    }

    public int getTotalMinutesForMember(int memberId) {
        audit.log("REPORT_TOTAL_WORKOUT_MINUTES");
        return repository.findByMemberId(memberId).stream()
                .mapToInt(Workout::getDurationMin)
                .sum();
    }

    public void deleteWorkout(int id) {
        if (repository.findById(id) == null) {
            throw new EntityNotFoundException("Workout with id " + id + " not found.");
        }
        repository.delete(id);
        audit.log("DELETE_WORKOUT");
    }
}
