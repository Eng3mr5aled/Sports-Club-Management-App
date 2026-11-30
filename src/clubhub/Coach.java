package clubhub;

/** [S3] Concrete subclass of Person: a coach with a specialty and an hourly rate. */
public class Coach extends Person {
    private final String specialty;
    private final double hourlyRate;

    public Coach(String id, String name, String phone, String email, String specialty, double hourlyRate) {
        super(id, name, phone, email);
        if (hourlyRate <= 0) throw new IllegalArgumentException("Hourly rate must be positive");
        this.specialty = specialty;
        this.hourlyRate = hourlyRate;
    }
    public String getSpecialty() { return specialty; }
    public double getHourlyRate() { return hourlyRate; }
    @Override public String getRole() { return "Coach"; }
    @Override public String toString() {
        return "Coach " + getId() + " - " + getName() + " (" + specialty + ", " + hourlyRate + "/h)";
    }
}
