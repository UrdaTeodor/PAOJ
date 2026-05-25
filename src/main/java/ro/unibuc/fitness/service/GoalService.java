package ro.unibuc.fitness.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import ro.unibuc.fitness.exception.EntityNotFoundException;
import ro.unibuc.fitness.exception.InvalidStateException;
import ro.unibuc.fitness.exception.ValidationException;
import ro.unibuc.fitness.model.FitnessGoal;
import ro.unibuc.fitness.model.GoalStatus;
import ro.unibuc.fitness.model.GoalType;
import ro.unibuc.fitness.repository.FitnessGoalRepository;
import ro.unibuc.fitness.repository.MemberRepository;

public class GoalService {

    private final FitnessGoalRepository repository;

    private final MemberRepository memberRepository;

    private final AuditService audit;

    public GoalService(FitnessGoalRepository repository,
                       MemberRepository memberRepository,
                       AuditService audit) {
        this.repository = repository;
        this.memberRepository = memberRepository;
        this.audit = audit;
    }

    public void setGoal(int memberId, GoalType type, double targetValue, LocalDate deadline) {
        if (memberRepository.findById(memberId) == null) {
            throw new EntityNotFoundException("Member with id " + memberId + " not found.");
        }
        if (type == null) {
            throw new ValidationException("Goal type is required.");
        }
        if (targetValue <= 0) {
            throw new ValidationException("Target value must be positive.");
        }
        if (deadline == null || deadline.isBefore(LocalDate.now())) {
            throw new ValidationException("Deadline must be in the future.");
        }

        repository.create(new FitnessGoal(memberId, type, targetValue, deadline));
        audit.log("SET_GOAL");
    }

    public List<FitnessGoal> getGoalsForMember(int memberId) {
        audit.log("LIST_GOALS_FOR_MEMBER");
        return repository.findByMemberId(memberId).stream()
                .sorted(Comparator.comparing(FitnessGoal::getDeadline))
                .toList();
    }

    public List<FitnessGoal> getActiveGoals() {
        audit.log("LIST_ACTIVE_GOALS");
        return repository.findAll().stream()
                .filter(g -> g.getStatus() == GoalStatus.ACTIVE)
                .sorted(Comparator.comparing(FitnessGoal::getDeadline))
                .toList();
    }

    public void updateGoalStatus(int goalId, GoalStatus newStatus) {
        FitnessGoal goal = repository.findById(goalId);
        if (goal == null) {
            throw new EntityNotFoundException("Goal with id " + goalId + " not found.");
        }
        if (goal.getStatus() == newStatus) {
            throw new InvalidStateException("Goal already has status: " + newStatus);
        }

        repository.updateStatus(goalId, newStatus);
        audit.log("UPDATE_GOAL_STATUS");
    }

    public void deleteGoal(int goalId) {
        if (repository.findById(goalId) == null) {
            throw new EntityNotFoundException("Goal with id " + goalId + " not found.");
        }
        repository.delete(goalId);
        audit.log("DELETE_GOAL");
    }
}
