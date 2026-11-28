package com.pulsefit.auth.dto;

public class AuthResponse {
    private String token;
    private String username;
    private String role;
    private Long userId;
    private String facilityId;
    private String message;

    public AuthResponse() {}

    public AuthResponse(String token, String username, String role, Long userId, String facilityId, String message) {
        this.token = token;
        this.username = username;
        this.role = role;
        this.userId = userId;
        this.facilityId = facilityId;
        this.message = message;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getFacilityId() { return facilityId; }
    public void setFacilityId(String facilityId) { this.facilityId = facilityId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
