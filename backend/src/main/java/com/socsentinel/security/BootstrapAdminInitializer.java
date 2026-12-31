package com.socsentinel.security;

import com.socsentinel.entity.Role;
import com.socsentinel.entity.User;
import com.socsentinel.entity.enums.RoleName;
import com.socsentinel.repository.RoleRepository;
import com.socsentinel.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * Optionally creates an initial SUPER_ADMIN account ONLY when explicitly enabled
 * via environment variables and when no users exist yet. Never hardcodes passwords.
 */
@Component
public class BootstrapAdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(BootstrapAdminInitializer.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${soc.security.bootstrap-admin.enabled:false}")
    private boolean enabled;

    @Value("${soc.security.bootstrap-admin.username:admin}")
    private String username;

    @Value("${soc.security.bootstrap-admin.email:admin@socsentinel.local}")
    private String email;

    @Value("${soc.security.bootstrap-admin.password:}")
    private String password;

    public BootstrapAdminInitializer(UserRepository userRepository,
                                     RoleRepository roleRepository,
                                     PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled) {
            return;
        }
        if (userRepository.count() > 0) {
            return;
        }
        if (password == null || password.length() < 8) {
            log.warn("BOOTSTRAP_ADMIN_ENABLED=true but BOOTSTRAP_ADMIN_PASSWORD is missing or shorter than 8 chars; skipping admin creation.");
            return;
        }
        Role superAdminRole = roleRepository.findByName(RoleName.SUPER_ADMIN)
                .orElseThrow(() -> new IllegalStateException("SUPER_ADMIN role not found in database."));

        User admin = new User();
        admin.setUsername(username.trim());
        admin.setEmail(email.trim().toLowerCase());
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setFullName("Platform Administrator");
        admin.setJobTitle("SOC Super Admin");
        admin.setActive(true);
        admin.setRoles(Set.of(superAdminRole));
        userRepository.save(admin);

        log.info("Bootstrapped initial SUPER_ADMIN account '{}'.", admin.getUsername());
    }
}
