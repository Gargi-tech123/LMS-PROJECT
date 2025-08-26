package com.LMS.Controller;

import com.LMS.Entity.User;
import com.LMS.Repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")   // 👈 changed from /api/auth to avoid conflict
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ✅ Get all users (ADMIN only)
    @GetMapping
    public ResponseEntity<?> getAllUsers(@RequestParam String email) {
        User user = userRepository.findByEmail(email);

        if (user == null) {
            return ResponseEntity.status(404).body("User not found");
        }

        if (!"ADMIN".equals(user.getRole())) {
            return ResponseEntity.status(403).body("Access denied: only ADMIN can view all users");
        }

        return ResponseEntity.ok(userRepository.findAll());
    }

    // ✅ Get single user by id
    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ✅ Update user (self or ADMIN)
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id,
                                        @RequestParam String email,
                                        @RequestBody User userDetails) {
        User currentUser = userRepository.findByEmail(email);

        if (currentUser == null) {
            return ResponseEntity.status(404).body("User not found");
        }

        // ✅ If not ADMIN, can only update self
        if (!"ADMIN".equals(currentUser.getRole()) && !currentUser.getId().equals(id)) {
            return ResponseEntity.status(403).body("Access denied: you can only update your own profile");
        }

        return userRepository.findById(id).map(user -> {
            user.setUsername(userDetails.getUsername());
            user.setEmail(userDetails.getEmail());
            user.setPassword(userDetails.getPassword()); // ⚠️ later hash this
            return ResponseEntity.ok(userRepository.save(user));
        }).orElse(ResponseEntity.notFound().build());
    }

    // ✅ Delete user (ADMIN only)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id,
                                             @RequestParam String email) {
        User currentUser = userRepository.findByEmail(email);

        if (currentUser == null) {
            return ResponseEntity.status(404).body("User not found");
        }

        if (!"ADMIN".equals(currentUser.getRole())) {
            return ResponseEntity.status(403).body("Access denied: only ADMIN can delete users");
        }

        return userRepository.findById(id).map(user -> {
            userRepository.delete(user);
            return ResponseEntity.ok("User deleted successfully!");
        }).orElse(ResponseEntity.notFound().build());
    }
}
