package com.LMS.Controller;

import com.LMS.Entity.Role;
import com.LMS.Repository.RoleRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
public class RoleController {

    private final RoleRepository roleRepository;

    public RoleController(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @GetMapping("/api/roles")
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }
}

