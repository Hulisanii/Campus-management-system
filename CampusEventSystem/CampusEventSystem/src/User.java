public abstract class User {
    private String userId;
    private String name;
    private String role; // "Staff" or "Student"
    public User(String userId, String name, String role) {
        this.userId = userId;
        this.name   = name;
        this.role   = role;
    }
    public abstract void displayMenu();
    public String getUserId() { return userId; }
    public String getName()   { return name;   }
    public String getRole()   { return role;   }
    @Override
    public String toString() {
        return "[" + role + "] " + name + " (ID: " + userId + ")";
    }
}