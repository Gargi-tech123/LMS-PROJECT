package com.LMS.Controller;

import com.LMS.Entity.User;
import com.LMS.Service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    @Autowired
    private AuthService authService;

    // ✅ Login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        String usernameOrEmail = request.get("usernameOrEmail");
        String password = request.get("password");

        User user = authService.login(usernameOrEmail, password);

        if (user != null) {
            return ResponseEntity.ok(Map.of("message", "Login successful", "user", user));
        } else {
            return ResponseEntity.status(401).body(Map.of("message", "Invalid username/email or password"));
        }
    }
    //register

    public ResponseEntity<?> register(@RequestBody Map<String, String> request) {
        User user = authService.register(
                request.get("username"),
                request.get("memberId"),
                request.get("email"),
                request.get("password"),
                request.get("role")
        );
        return ResponseEntity.ok(Map.of("message", "Registration successful", "user", user));
    }

    // ✅ Logout
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody Map<String, String> request) {
        String token = request.get("token");
        return ResponseEntity.ok(authService.logout(token));
    }

    // ✅ Send OTP
    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        return ResponseEntity.ok(authService.sendOtp(email));
    }

    // ✅ Reset Password
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String otp = request.get("otp");
        String newPassword = request.get("newPassword");

        return ResponseEntity.ok(authService.resetPassword(email, otp, newPassword));
    }
}

