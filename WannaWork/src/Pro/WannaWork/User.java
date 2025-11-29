package Pro.WannaWork;
import java.io.Serializable;
import java.util.UUID;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    public final String id;
    public String name;
    public String email;
    public String phoneNumber;
    private String password;
    private String bio;
    private String skills;
    private boolean isAdmin;

    public User(String name, String email, String phoneNumber, String password) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.password = password;
        this.bio = "";
        this.skills = "";
        this.isAdmin = false;
    }

    // Admin constructor
    public User(String name, String email, String phoneNumber, String password, boolean isAdmin) {
        this(name, email, phoneNumber, password);
        this.isAdmin = isAdmin;
    }

    public String getBio() {
        return bio != null ? bio : "";
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getSkills() {
        return skills != null ? skills : "";
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getPassword() {
        return password != null ? password : "";
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public void setAdmin(boolean admin) {
        isAdmin = admin;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - %s", name, email, isAdmin ? "Admin" : "User");
    }
}