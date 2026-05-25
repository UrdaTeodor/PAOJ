package ro.unibuc.fitness.model;

import java.time.LocalDate;

public class BodyMeasurement implements Printable {

    private int id;

    private int memberId;

    private LocalDate measurementDate;

    private double weightKg;

    private Double bodyFatPct;

    public BodyMeasurement(int id, int memberId, LocalDate measurementDate,
                           double weightKg, Double bodyFatPct) {
        this.id = id;
        this.memberId = memberId;
        this.measurementDate = measurementDate;
        this.weightKg = weightKg;
        this.bodyFatPct = bodyFatPct;
    }

    public BodyMeasurement(int memberId, LocalDate measurementDate, double weightKg, Double bodyFatPct) {
        this(0, memberId, measurementDate, weightKg, bodyFatPct);
    }

    public int getId() {
        return id;
    }

    public int getMemberId() {
        return memberId;
    }

    public LocalDate getMeasurementDate() {
        return measurementDate;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public Double getBodyFatPct() {
        return bodyFatPct;
    }

    @Override
    public String printDetails() {
        return "Measurement: " + id +
                " | member " + memberId +
                " | " + measurementDate +
                " | " + weightKg + " kg" +
                (bodyFatPct != null ? " | " + bodyFatPct + "% bf" : "");
    }
}
