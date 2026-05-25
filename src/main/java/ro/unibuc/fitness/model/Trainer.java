package ro.unibuc.fitness.model;

public class Trainer extends User {

    private String specialty;

    public Trainer(int id, String name, String email, String specialty) {
        super(id, name, email);
        this.specialty = specialty;
    }

    public Trainer(String name, String email, String specialty) {
        this(0, name, email, specialty);
    }

    public String getSpecialty() {
        return specialty;
    }

    @Override
    public String getRole() {
        return "TRAINER";
    }

    @Override
    public String printDetails() {
        return "Trainer: " + id +
                " | " + name +
                " | " + email +
                " | specialty: " + specialty;
    }
}
