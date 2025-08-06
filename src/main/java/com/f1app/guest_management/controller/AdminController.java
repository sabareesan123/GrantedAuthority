package com.f1app.guest_management.controller;

import com.f1app.guest_management.model.Role;
import com.f1app.guest_management.model.User;
import com.f1app.guest_management.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    
    private final UserService userService;
    
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }
    
    @GetMapping("/users/{userId}")
    public ResponseEntity<User> getUserById(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }
    
    @PostMapping("/users")
    public ResponseEntity<User> createUser(@RequestBody CreateUserRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEnabled(request.isEnabled());
        
        User createdUser = userService.createUser(user, request.getRoles());
        return ResponseEntity.ok(createdUser);
    }
    
    @PutMapping("/users/{userId}")
    public ResponseEntity<User> updateUser(@PathVariable Long userId, @RequestBody User userDetails) {
        return ResponseEntity.ok(userService.updateUser(userId, userDetails));
    }
    
    @DeleteMapping("/users/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/users/{userId}/roles")
    public ResponseEntity<User> addRoleToUser(@PathVariable Long userId, @RequestBody RoleRequest roleRequest) {
        return ResponseEntity.ok(userService.addRoleToUser(userId, roleRequest.getRoleType()));
    }
    
    @DeleteMapping("/users/{userId}/roles")
    public ResponseEntity<User> removeRoleFromUser(@PathVariable Long userId, @RequestBody RoleRequest roleRequest) {
        return ResponseEntity.ok(userService.removeRoleFromUser(userId, roleRequest.getRoleType()));
    }
    
    @GetMapping("/system-info")
    public ResponseEntity<SystemInfo> getSystemInfo() {
        SystemInfo systemInfo = new SystemInfo();
        systemInfo.setTotalUsers(userService.getAllUsers().size());
        systemInfo.setMessage("Admin system information");
        return ResponseEntity.ok(systemInfo);
    }
    
    // Request/Response DTOs
    public static class CreateUserRequest {
        private String username;
        private String password;
        private String email;
        private String firstName;
        private String lastName;
        private boolean enabled = true;
        private Set<Role.RoleType> roles = new HashSet<>();
        
        // Getters and Setters
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        
        public Set<Role.RoleType> getRoles() { return roles; }
        public void setRoles(Set<Role.RoleType> roles) { this.roles = roles; }
    }
    
    public static class RoleRequest {
        private Role.RoleType roleType;
        
        public Role.RoleType getRoleType() { return roleType; }
        public void setRoleType(Role.RoleType roleType) { this.roleType = roleType; }
    }
    
    public static class SystemInfo {
        private int totalUsers;
        private String message;
        
        public int getTotalUsers() { return totalUsers; }
        public void setTotalUsers(int totalUsers) { this.totalUsers = totalUsers; }
        
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}
