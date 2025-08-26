package com.LMS.Entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users") // ✅ table name "users"
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    private String MemberId;

    // ✅ maps to role_id column in DB
    @Column(name = "role_id", nullable = false)
    private Integer role;   // 0 = MEMBER, 1 = ADMIN

    private Boolean loggedIn = false;

    @Column(unique = true)
    private String sessionToken;

    private String otp;

    // ---------- Getters and Setters ----------
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getStudentId() { return MemberId; }
    public void setStudentId(String studentId) { this.MemberId = studentId; }

    public Integer getRole() { return role; }
    public void setRole(Integer role) { this.role = role; }

    public Boolean getLoggedIn() { return loggedIn; }
    public void setLoggedIn(Boolean loggedIn) { this.loggedIn = loggedIn; }

    public String getSessionToken() { return sessionToken; }
    public void setSessionToken(String sessionToken) { this.sessionToken = sessionToken; }

    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }

    public User() {}

    public User(String username, String email, String password, Integer role) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.loggedIn = false;
    }
}
