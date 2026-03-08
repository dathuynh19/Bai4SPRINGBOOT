package com.example.huynhducdatb4.config;

import com.example.huynhducdatb4.constants.RoleEnum;
import com.example.huynhducdatb4.entities.Role;
import com.example.huynhducdatb4.entities.User;
import com.example.huynhducdatb4.repositories.IRoleRepository;
import com.example.huynhducdatb4.repositories.IUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {
    private final IRoleRepository roleRepository;
    private final IUserRepository userRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        // Ensure roles exist
        if (roleRepository.count() == 0) {
            var admin = Role.builder().name("ADMIN").build();
            var user = Role.builder().name("USER").build();
            roleRepository.save(admin);
            roleRepository.save(user);
        }

        // Ensure users have roles assigned (handles cases where user_role wasn't populated by data.sql)
        Optional<User> adminUser = userRepository.findByUsername("admin");
        if (adminUser.isPresent()) {
            Role r = roleRepository.findRoleById(RoleEnum.ADMIN.value);
            if (!adminUser.get().getRoles().contains(r)) {
                adminUser.get().getRoles().add(r);
                userRepository.save(adminUser.get());
            }
        }

        Optional<User> normalUser = userRepository.findByUsername("user");
        if (normalUser.isPresent()) {
            Role r = roleRepository.findRoleById(RoleEnum.USER.value);
            if (!normalUser.get().getRoles().contains(r)) {
                normalUser.get().getRoles().add(r);
                userRepository.save(normalUser.get());
            }
        }
    }
}
