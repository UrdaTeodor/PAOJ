package ro.unibuc.fitness.model;

import java.time.LocalDate;

public class FitnessGoal implements Printable {

    private int id;

    private int memberId;

    private GoalType goalType;

    private double targetValue;

    private LocalDate deadline;

    private GoalStatus status;

    public FitnessGoal(int id, int memberId, GoalType goalType, double targetValue,
                       LocalDate deadline, GoalStatus status) {
        this.id = id;
        this.memberId = memberId;
        this.goalType = goalType;
        this.targetValue = targetValue;
        this.deadline = deadline;
        this.status = status;
    }

    public FitnessGoal(int memberId, GoalType goalType, double targetValue, LocalDate deadline) {
        this(0, memberId, goalType, targetValue, deadline, GoalStatus.ACTIVE);
    }

    public int getId() {
        return id;
    }

    public int getMemberId() {
        return memberId;
    }

    public GoalType getGoalType() {
        return goalType;
    }

    public double getTargetValue() {
        return targetValue;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public GoalStatus getStatus() {
        return status;
    }

    @Override
    public String printDetails() {
        return "Goal: " + id +
                " | member " + memberId +
                " | " + goalType +
                " | target " + targetValue +
                " | by " + deadline +
                " | " + status;
    }
}
