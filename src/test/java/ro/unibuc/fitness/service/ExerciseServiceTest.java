package ro.unibuc.fitness.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ro.unibuc.fitness.exception.ValidationException;
import ro.unibuc.fitness.model.Exercise;
import ro.unibuc.fitness.model.ExerciseType;
import ro.unibuc.fitness.model.MuscleGroup;
import ro.unibuc.fitness.repository.ExerciseRepository;

@ExtendWith(MockitoExtension.class)
class ExerciseServiceTest {

    @Mock
    private ExerciseRepository repository;

    @Mock
    private AuditService audit;

    @InjectMocks
    private ExerciseService service;

    @Test
    void addExerciseShouldThrowWhenNameIsBlank() {
        assertThrows(ValidationException.class, () ->
                service.addExercise("", MuscleGroup.CHEST, ExerciseType.STRENGTH)
        );
    }

    @Test
    void addExerciseShouldThrowWhenMuscleGroupIsNull() {
        assertThrows(ValidationException.class, () ->
                service.addExercise("Bench Press", null, ExerciseType.STRENGTH)
        );
    }

    @Test
    void getExercisesGroupedByMuscleGroupShouldGroupCorrectly() {
        Exercise bench = new Exercise(1, "Bench Press", MuscleGroup.CHEST, ExerciseType.STRENGTH);
        Exercise pushup = new Exercise(2, "Push Up", MuscleGroup.CHEST, ExerciseType.STRENGTH);
        Exercise squat = new Exercise(3, "Squat", MuscleGroup.LEGS, ExerciseType.STRENGTH);

        when(repository.findAll()).thenReturn(List.of(bench, pushup, squat));

        TreeMap<MuscleGroup, List<Exercise>> grouped = service.getExercisesGroupedByMuscleGroup();

        assertEquals(2, grouped.size());
        assertEquals(2, grouped.get(MuscleGroup.CHEST).size());
        assertEquals(1, grouped.get(MuscleGroup.LEGS).size());
    }

    @Test
    void countExercisesByTypeShouldReturnCounts() {
        Exercise bench = new Exercise(1, "Bench Press", MuscleGroup.CHEST, ExerciseType.STRENGTH);
        Exercise running = new Exercise(2, "Running", MuscleGroup.FULL_BODY, ExerciseType.CARDIO);
        Exercise squat = new Exercise(3, "Squat", MuscleGroup.LEGS, ExerciseType.STRENGTH);

        when(repository.findAll()).thenReturn(List.of(bench, running, squat));

        Map<ExerciseType, Long> counts = service.countExercisesByType();

        assertEquals(2L, counts.get(ExerciseType.STRENGTH));
        assertEquals(1L, counts.get(ExerciseType.CARDIO));
    }
}
