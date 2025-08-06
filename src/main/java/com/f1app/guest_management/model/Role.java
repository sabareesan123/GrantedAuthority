package com.f1app.guest_management.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "roles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Role {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    @Column(unique = true, nullable = false)
    private RoleType name;
    
    @Column(length = 500)
    private String description;
    
    public enum RoleType {
        ROLE_ADMIN,
        ROLE_MANAGER,
        ROLE_STAFF,
        ROLE_GUEST
    }
}
