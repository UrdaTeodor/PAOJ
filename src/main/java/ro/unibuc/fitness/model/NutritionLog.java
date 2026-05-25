package ro.unibuc.fitness.model;

import java.time.LocalDate;

public class NutritionLog implements Printable {

    private int id;

    private int memberId;

    private LocalDate logDate;

    private int calories;

    private Double proteinG;

    private Double carbsG;

    private Double fatsG;

    public NutritionLog(int id, int memberId, LocalDate logDate, int calories,
                        Double proteinG, Double carbsG, Double fatsG) {
        this.id = id;
        this.memberId = memberId;
        this.logDate = logDate;
        this.calories = calories;
        this.proteinG = proteinG;
        this.carbsG = carbsG;
        this.fatsG = fatsG;
    }

    public NutritionLog(int memberId, LocalDate logDate, int calories,
                        Double proteinG, Double carbsG, Double fatsG) {
        this(0, memberId, logDate, calories, proteinG, carbsG, fatsG);
    }

    public int getId() {
        return id;
    }

    public int getMemberId() {
        return memberId;
    }

    public LocalDate getLogDate() {
        return logDate;
    }

    public int getCalories() {
        return calories;
    }

    public Double getProteinG() {
        return proteinG;
    }

    public Double getCarbsG() {
        return carbsG;
    }

    public Double getFatsG() {
        return fatsG;
    }

    @Override
    public String printDetails() {
        return "Nutrition: " + id +
                " | member " + memberId +
                " | " + logDate +
                " | " + calories + " kcal" +
                (proteinG != null ? " | P " + proteinG + "g" : "") +
                (carbsG != null ? " | C " + carbsG + "g" : "") +
                (fatsG != null ? " | F " + fatsG + "g" : "");
    }
}
