package ro.unibuc.fitness.service;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import ro.unibuc.fitness.exception.EntityNotFoundException;
import ro.unibuc.fitness.exception.ValidationException;
import ro.unibuc.fitness.model.Exercise;
import ro.unibuc.fitness.model.ExerciseType;
import ro.unibuc.fitness.model.MuscleGroup;
import ro.unibuc.fitness.repository.ExerciseRepository;

public class ExerciseService {

    private final ExerciseRepository repository;

    private final AuditService audit;

    public ExerciseService(ExerciseRepository repository, AuditService audit) {
        this.repository = repository;
        this.audit = audit;
    }

    public void addExercise(String name, MuscleGroup muscleGroup, ExerciseType type) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Exercise name is required.");
        }
        if (muscleGroup == null) {
            throw new ValidationException("Muscle group is required.");
        }
        if (type == null) {
            throw new ValidationException("Exercise type is required.");
        }

        repository.create(new Exercise(name, muscleGroup, type));
        audit.log("ADD_EXERCISE");
    }

    public List<Exercise> getAllExercises() {
        audit.log("LIST_EXERCISES");
        return repository.findAll();
    }

    public TreeMap<MuscleGroup, List<Exercise>> getExercisesGroupedByMuscleGroup() {
        audit.log("REPORT_EXERCISES_BY_MUSCLE_GROUP");
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Exercise::getMuscleGroup,
                        TreeMap::new,
                        Collectors.toList()
                ));
    }

    public Map<ExerciseType, Long> countExercisesByType() {
        audit.log("REPORT_COUNT_EXERCISES_BY_TYPE");
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Exercise::getExerciseType,
                        Collectors.counting()
                ));
    }

    public void deleteExercise(int id) {
        if (repository.findById(id) == null) {
            throw new EntityNotFoundException("Exercise with id " + id + " not found.");
        }
        repository.delete(id);
        audit.log("DELETE_EXERCISE");
    }
}
