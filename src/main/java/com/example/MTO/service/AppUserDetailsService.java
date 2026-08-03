package com.example.MTO.service;

import com.example.MTO.models.AppUserDetails;
import com.example.MTO.models.Roles;
import com.example.MTO.repositories.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Slf4j
@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public AppUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.info("=== LOADING USER BY EMAIL: " + email + " ===");

        return userRepository.findByEmail(email)
                .map(dbUser -> {
                    log.info("User found in DB:" +
                            "\n- Username: " + dbUser.getUsername() +
                            "\n- Email: " + dbUser.getEmail() +
                            "\n- Password hash: " + dbUser.getPassword());

                    return new AppUserDetails(
                            dbUser.getUsername(),
                            dbUser.getEmail(),
                            dbUser.getPassword(),
                            Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + Roles.editor))
                    );
                })
                .orElseThrow(() -> {
                    log.info("User NOT found: " + email);
                    return new UsernameNotFoundException(email + " was not found!");
                });
    }
}