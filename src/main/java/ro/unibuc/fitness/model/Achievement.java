package ro.unibuc.fitness.model;

import java.time.LocalDate;

public class Achievement implements Printable {

    private int id;

    private int memberId;

    private String title;

    private LocalDate awardedDate;

    public Achievement(int id, int memberId, String title, LocalDate awardedDate) {
        this.id = id;
        this.memberId = memberId;
        this.title = title;
        this.awardedDate = awardedDate;
    }

    public Achievement(int memberId, String title, LocalDate awardedDate) {
        this(0, memberId, title, awardedDate);
    }

    public int getId() {
        return id;
    }

    public int getMemberId() {
        return memberId;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getAwardedDate() {
        return awardedDate;
    }

    @Override
    public String printDetails() {
        return "Achievement: " + id +
                " | member " + memberId +
                " | " + title +
                " | awarded " + awardedDate;
    }
}
