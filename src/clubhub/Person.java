package clubhub;

import java.time.LocalDateTime;
import java.util.Objects;

/** [S2] Abstract root of the people hierarchy. */
public abstract class Person implements Timestamped {
    private final String id;
    private String name;
    private String phone;
    private String email;
    private LocalDateTime lastModified;

    protected Person(String id, String name, String phone, String email) {
        if (id == null || id.trim().isEmpty()) throw new IllegalArgumentException("Id is required");
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name is required");
        this.id = id;
        this.name = name;
        setPhone(phone);
        setEmail(email);
        this.lastModified = LocalDateTime.now();
    }

    public abstract String getRole();

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    @Override public LocalDateTime getLastModified() { return lastModified; }

    public void setLastModified(LocalDateTime lastModified) {
        if (lastModified == null) throw new IllegalArgumentException("Last modified date is required");
        this.lastModified = lastModified;
    }

    protected void touch() {
        this.lastModified = LocalDateTime.now();
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name is required");
        this.name = name;
        touch();
    }
    public void setPhone(String phone) {
        if (phone == null || !phone.matches("\\+?\\d{8,15}"))
            throw new IllegalArgumentException("Invalid phone: " + phone);
        this.phone = phone;
        touch();
    }
    public void setEmail(String email) {
        if (email == null || !email.matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+"))
            throw new IllegalArgumentException("Invalid e-mail: " + email);
        this.email = email;
        touch();
    }

    @Override public boolean equals(Object o) {
        return o instanceof Person && ((Person) o).id.equals(id);
    }
    @Override public int hashCode() { return Objects.hash(id); }
    @Override public String toString() { return getRole() + " " + id + " - " + name; }
}
