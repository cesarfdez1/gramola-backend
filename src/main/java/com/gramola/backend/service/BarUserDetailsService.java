package com.gramola.backend.service;

import com.gramola.backend.domain.BarUser;
import com.gramola.backend.repository.BarUserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Service;

@Service
public class BarUserDetailsService implements UserDetailsService {

    private final BarUserRepository barRepo;

    public BarUserDetailsService(BarUserRepository barRepo) {
        this.barRepo = barRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        BarUser bar = barRepo.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (!bar.isEnabled()) {
            throw new DisabledException("Account not confirmed");
        }

        return User.builder()
                .username(bar.getEmail())
                .password(bar.getPasswordHash())
                .roles("BAR")
                .build();
    }
}
