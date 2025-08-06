package com.f1app.guest_management.config;

import com.f1app.guest_management.model.Role;
import com.f1app.guest_management.model.User;
import com.f1app.guest_management.repository.RoleRepository;
import com.f1app.guest_management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        initializeRoles();
        initializeUsers();
        log.info("Data initialization completed successfully!");
    }
    
    private void initializeRoles() {
        if (roleRepository.count() == 0) {
            log.info("Initializing roles...");
            
            Role adminRole = new Role();
            adminRole.setName(Role.RoleType.ROLE_ADMIN);
            adminRole.setDescription("Administrator with full system access");
            roleRepository.save(adminRole);
            
            Role managerRole = new Role();
            managerRole.setName(Role.RoleType.ROLE_MANAGER);
            managerRole.setDescription("Manager with elevated privileges");
            roleRepository.save(managerRole);
            
            Role staffRole = new Role();
            staffRole.setName(Role.RoleType.ROLE_STAFF);
            staffRole.setDescription("Staff member with basic access");
            roleRepository.save(staffRole);
            
            Role guestRole = new Role();
            guestRole.setName(Role.RoleType.ROLE_GUEST);
            guestRole.setDescription("Guest with limited access");
            roleRepository.save(guestRole);
            
            log.info("Roles initialized successfully!");
        }
    }
    
    private void initializeUsers() {
        if (userRepository.count() == 0) {
            log.info("Initializing sample users...");
            
            // Create Admin User
            User adminUser = new User();
            adminUser.setUsername("admin");
            adminUser.setPassword(passwordEncoder.encode("admin123"));
            adminUser.setEmail("admin@f1app.com");
            adminUser.setFirstName("Admin");
            adminUser.setLastName("User");
            adminUser.setEnabled(true);
            
            Set<Role> adminRoles = new HashSet<>();
            adminRoles.add(roleRepository.findByName(Role.RoleType.ROLE_ADMIN).orElseThrow());
            adminUser.setRoles(adminRoles);
            userRepository.save(adminUser);
            
            // Create Manager User
            User managerUser = new User();
            managerUser.setUsername("manager");
            managerUser.setPassword(passwordEncoder.encode("manager123"));
            managerUser.setEmail("manager@f1app.com");
            managerUser.setFirstName("Manager");
            managerUser.setLastName("User");
            managerUser.setEnabled(true);
            
            Set<Role> managerRoles = new HashSet<>();
            managerRoles.add(roleRepository.findByName(Role.RoleType.ROLE_MANAGER).orElseThrow());
            managerUser.setRoles(managerRoles);
            userRepository.save(managerUser);
            
            // Create Staff User
            User staffUser = new User();
            staffUser.setUsername("staff");
            staffUser.setPassword(passwordEncoder.encode("staff123"));
            staffUser.setEmail("staff@f1app.com");
            staffUser.setFirstName("Staff");
            staffUser.setLastName("User");
            staffUser.setEnabled(true);
            
            Set<Role> staffRoles = new HashSet<>();
            staffRoles.add(roleRepository.findByName(Role.RoleType.ROLE_STAFF).orElseThrow());
            staffUser.setRoles(staffRoles);
            userRepository.save(staffUser);
            
            // Create Guest User
            User guestUser = new User();
            guestUser.setUsername("guest");
            guestUser.setPassword(passwordEncoder.encode("guest123"));
            guestUser.setEmail("guest@f1app.com");
            guestUser.setFirstName("Guest");
            guestUser.setLastName("User");
            guestUser.setEnabled(true);
            
            Set<Role> guestRoles = new HashSet<>();
            guestRoles.add(roleRepository.findByName(Role.RoleType.ROLE_GUEST).orElseThrow());
            guestUser.setRoles(guestRoles);
            userRepository.save(guestUser);
            
            log.info("Sample users initialized successfully!");
            log.info("Admin credentials: admin/admin123");
            log.info("Manager credentials: manager/manager123");
            log.info("Staff credentials: staff/staff123");
            log.info("Guest credentials: guest/guest123");
        }
    }
}
