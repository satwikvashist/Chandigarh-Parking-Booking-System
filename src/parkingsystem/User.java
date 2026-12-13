package parkingsystem;

/**
 * Model class representing a registered User.
 */
public class User {
    private int    userId;
    private String fullName;
    private String email;
    private String phone;
    private String password;

    public User() { }

    public User(int userId, String fullName, String email, String phone, String password) {
        this.userId   = userId;
        this.fullName = fullName;
        this.email    = email;
        this.phone    = phone;
        this.password = password;
    }

    // Getters & Setters
    public int    getUserId()   { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail()    { return email; }
    public String getPhone()    { return phone; }
    public String getPassword() { return password; }

    public void setUserId(int userId)      { this.userId   = userId; }
    public void setFullName(String n)      { this.fullName = n; }
    public void setEmail(String e)         { this.email    = e; }
    public void setPhone(String p)         { this.phone    = p; }
    public void setPassword(String pwd)    { this.password = pwd; }

    @Override
    public String toString() { return fullName + " <" + email + ">"; }
}
