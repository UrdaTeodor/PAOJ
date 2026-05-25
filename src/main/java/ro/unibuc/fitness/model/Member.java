package ro.unibuc.fitness.model;

public class Member extends User {

    private int age;

    private Double heightCm;

    public Member(int id, String name, String email, int age, Double heightCm) {
        super(id, name, email);
        this.age = age;
        this.heightCm = heightCm;
    }

    public Member(String name, String email, int age, Double heightCm) {
        this(0, name, email, age, heightCm);
    }

    public int getAge() {
        return age;
    }

    public Double getHeightCm() {
        return heightCm;
    }

    @Override
    public String getRole() {
        return "MEMBER";
    }

    @Override
    public String printDetails() {
        return "Member: " + id +
                " | " + name +
                " | " + email +
                " | age " + age +
                (heightCm != null ? " | " + heightCm + " cm" : "");
    }
}
