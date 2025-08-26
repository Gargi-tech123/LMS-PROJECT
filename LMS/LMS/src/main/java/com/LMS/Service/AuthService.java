//package com.LMS.Service;
//
//import com.LMS.Entity.Role;
//import com.LMS.Entity.User;
//import com.LMS.Repository.RoleRepository;
//import com.LMS.Repository.UserRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.HashMap;
//import java.util.Map;
//import java.util.Random;
//
//@Service
//public class AuthService {
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Autowired
//    private RoleRepository roleRepository;
//
//    // Login method
//    public User login(String usernameOrEmail, String password) {
//        User user = userRepository.findByUsername(usernameOrEmail);
//        if (user == null) {
//            user = userRepository.findByEmail(usernameOrEmail);
//        }
//
//        if (user != null && user.getPassword().equals(password)) {
//            return user;
//        } else {
//            return null;
//        }
//    }
//
//    // Register method
//    public User register(Map<String, String> request) {
//        String username = request.get("username");      // optional for librarian
//        String memberId = request.get("memberId");      // only for member
//        String email = request.get("email");
//        String password = request.get("password");
//        String role = request.get("role");
//
//        // Perform validation
//        if(role.equals("member") && (username == null || memberId == null)) {
//            throw new IllegalArgumentException("Member name and ID required");
//        }
//        if(role.equals("admin") && username == null) {
//            throw new IllegalArgumentException("Admin name required");
//        }
//
//        User user = new User();
//        user.setUsername(username);
//        user.setMemberId(memberId);
//        user.setEmail(email);
//        user.setPassword(password);
//        user.setRole(role);
//
//        // Save user to DB
//        return userRepository.save(user);
//    }
//
//
//
//    // Logout method
//    public Map<String, Object> logout(String token) {
//        // For now, we'll just simulate logout (token management can be added later)
//        Map<String, Object> response = new HashMap<>();
//        response.put("status", "success");
//        response.put("message", "User logged out successfully");
//        return response;
//    }
//
//    // Send OTP method
//    public Map<String, Object> sendOtp(String email) {
//        Map<String, Object> response = new HashMap<>();
//        User user = userRepository.findByEmail(email);
//
//        if (user != null) {
//            // Generate 6-digit OTP
//            int otp = new Random().nextInt(900000) + 100000;
//            // In a real app, send OTP via email. Here, just return it.
//            response.put("status", "success");
//            response.put("otp", otp);
//            response.put("message", "OTP sent successfully");
//        } else {
//            response.put("status", "error");
//            response.put("message", "Email not found");
//        }
//
//        return response;
//    }
//
//    // Reset Password method
//    public Map<String, Object> resetPassword(String email, String otp, String newPassword) {
//        Map<String, Object> response = new HashMap<>();
//        User user = userRepository.findByEmail(email);
//
//        if (user != null) {
//            // In real app, verify OTP. Here, assume OTP is correct.
//            user.setPassword(newPassword);
//            userRepository.save(user);
//
//            response.put("status", "success");
//            response.put("message", "Password reset successfully");
//        } else {
//            response.put("status", "error");
//            response.put("message", "Email not found");
//        }
//
//        return response;
//    }
//}
