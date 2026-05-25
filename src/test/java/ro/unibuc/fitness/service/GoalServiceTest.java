package ro.unibuc.fitness.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ro.unibuc.fitness.exception.EntityNotFoundException;
import ro.unibuc.fitness.exception.InvalidStateException;
import ro.unibuc.fitness.exception.ValidationException;
import ro.unibuc.fitness.model.FitnessGoal;
import ro.unibuc.fitness.model.GoalStatus;
import ro.unibuc.fitness.model.GoalType;
import ro.unibuc.fitness.model.Member;
import ro.unibuc.fitness.repository.FitnessGoalRepository;
import ro.unibuc.fitness.repository.MemberRepository;

@ExtendWith(MockitoExtension.class)
class GoalServiceTest {

    @Mock
    private FitnessGoalRepository repository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private AuditService audit;

    @InjectMocks
    private GoalService service;

    @Test
    void setGoalShouldThrowWhenMemberMissing() {
        when(memberRepository.findById(1)).thenReturn(null);

        assertThrows(EntityNotFoundException.class, () ->
                service.setGoal(1, GoalType.WEIGHT_LOSS, 70.0, LocalDate.now().plusDays(30))
        );

        verifyNoInteractions(audit);
    }

    @Test
    void setGoalShouldThrowWhenDeadlineInPast() {
        when(memberRepository.findById(1)).thenReturn(new Member(1, "Ana", "ana@test.com", 25, 170.0));

        assertThrows(ValidationException.class, () ->
                service.setGoal(1, GoalType.WEIGHT_LOSS, 70.0, LocalDate.now().minusDays(1))
        );
    }

    @Test
    void setGoalShouldThrowWhenTargetIsNotPositive() {
        when(memberRepository.findById(1)).thenReturn(new Member(1, "Ana", "ana@test.com", 25, 170.0));

        assertThrows(ValidationException.class, () ->
                service.setGoal(1, GoalType.WEIGHT_LOSS, 0, LocalDate.now().plusDays(30))
        );
    }

    @Test
    void setGoalShouldPersistAndAuditWhenValid() {
        when(memberRepository.findById(1)).thenReturn(new Member(1, "Ana", "ana@test.com", 25, 170.0));

        service.setGoal(1, GoalType.WEIGHT_LOSS, 70.0, LocalDate.now().plusDays(30));

        verify(repository).create(any(FitnessGoal.class));
        verify(audit).log("SET_GOAL");
    }

    @Test
    void updateGoalStatusShouldThrowWhenGoalMissing() {
        when(repository.findById(99)).thenReturn(null);

        assertThrows(EntityNotFoundException.class, () ->
                service.updateGoalStatus(99, GoalStatus.ACHIEVED)
        );
    }

    @Test
    void updateGoalStatusShouldThrowWhenStatusUnchanged() {
        FitnessGoal goal = new FitnessGoal(1, 1, GoalType.WEIGHT_LOSS, 70.0,
                LocalDate.now().plusDays(30), GoalStatus.ACTIVE);
        when(repository.findById(1)).thenReturn(goal);

        assertThrows(InvalidStateException.class, () ->
                service.updateGoalStatus(1, GoalStatus.ACTIVE)
        );
    }

    @Test
    void getActiveGoalsShouldFilterAndSortByDeadline() {
        FitnessGoal active1 = new FitnessGoal(1, 1, GoalType.WEIGHT_LOSS, 70.0,
                LocalDate.of(2026, 10, 1), GoalStatus.ACTIVE);
        FitnessGoal achieved = new FitnessGoal(2, 1, GoalType.MUSCLE_GAIN, 80.0,
                LocalDate.of(2026, 9, 1), GoalStatus.ACHIEVED);
        FitnessGoal active2 = new FitnessGoal(3, 2, GoalType.ENDURANCE, 10.0,
                LocalDate.of(2026, 8, 1), GoalStatus.ACTIVE);

        when(repository.findAll()).thenReturn(List.of(active1, achieved, active2));

        List<FitnessGoal> result = service.getActiveGoals();

        assertEquals(2, result.size());
        assertEquals(3, result.get(0).getId());
        assertEquals(1, result.get(1).getId());
    }
}
