
package model;

public class Admin {

    private final int adminId;
    private final String username;
    private final String role;
    private final String status;

    public Admin(
            int adminId,
            String username,
            String role,
            String status) {

        this.adminId = adminId;
        this.username = username;
        this.role = role;
        this.status = status;
    }

    public int getAdminId() {
        return adminId;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public String getStatus() {
        return status;
    }
}
