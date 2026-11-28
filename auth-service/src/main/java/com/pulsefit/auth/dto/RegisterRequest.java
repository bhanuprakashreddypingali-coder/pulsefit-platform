package com.pulsefit.auth.dto;

public class RegisterRequest {
    private String username;
    private String email;
    private String password;
    private String role; // e.g. ROLE_MEMBER, ROLE_ADMIN
    private String facilityId;

    public RegisterRequest() {}

    public RegisterRequest(String username, String email, String password, String role, String facilityId) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.facilityId = facilityId;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getFacilityId() { return facilityId; }
    public void setFacilityId(String facilityId) { this.facilityId = facilityId; }
}
