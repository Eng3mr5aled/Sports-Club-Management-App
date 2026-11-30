package clubhub;

/** [S2] Student membership: cheaper, 10% discount, needs a valid student id. */
public class StudentMember extends Member {
    private final String studentId;

    public StudentMember(String id, String name, String phone, String email, String studentId) {
        super(id, name, phone, email);
        if (!isValidStudentId(studentId))
            throw new IllegalArgumentException("Invalid student id: " + studentId + " (need 6-10 digits)");
        this.studentId = studentId;
    }
    public static boolean isValidStudentId(String s) { return s != null && s.matches("\\d{6,10}"); }

    @Override public double getMonthlyFee() { return 200.0; }
    @Override public double getDiscountRate() { return 0.10; }
    @Override public String getMembershipType() { return "Student"; }
    public String getStudentId() { return studentId; }
}
