package project.bikerental;

public class User {
    
    private String name;
    private String activeRentalId;
    private String userId;
    private int age;
    private boolean membershipActive;

    public User(String userId, String name, int age, boolean membershipActive) {
        this.userId = userId;
        this.name = name;
        this.age = age;
        this.membershipActive = membershipActive;
        this.activeRentalId = null;
    }

    public String getActiveRentalId() {
        return activeRentalId;
    }

    public void setActiveRentalId(String id) {
        this.activeRentalId = id;
    }

    public boolean hasActiveRental() {
        return activeRentalId != null;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public void setMembershipActive(boolean flag) {
        this.membershipActive = flag;
    }

    public boolean isMembershipActive() {
        return membershipActive;
    }

    @Override
    public String toString() {
        String status = membershipActive ? "Active" : "Inactive";
        return userId + " " + name + " (age " + age + ") [" + status + "]";
    }
}