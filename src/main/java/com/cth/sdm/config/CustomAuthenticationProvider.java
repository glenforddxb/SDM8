package com.cth.sdm.config;

import com.cth.sdm.model.User;
import com.cth.sdm.repository.UserRepository;
import com.cth.sdm.service.SettingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class CustomAuthenticationProvider implements AuthenticationProvider {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SettingService settingService;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        String password = authentication.getCredentials().toString();

        log.info("Attempting authentication for user: {}", username);

        boolean ldapEnabled = settingService.isLdapEnabled();
        log.info("LDAP Authentication Active: {}", ldapEnabled);

        if (ldapEnabled) {
            // Simulated Active Directory / LDAP authentication:
            // For Demo Purposes, if LDAP toggle is on:
            // Accept any password equal to 'password' or identical to username, or 'ldap123'
            if ("password".equals(password) || username.equals(password) || "ldap123".equals(password)) {
                log.info("LDAP Authentication Successful for user: {}", username);

                // Fetch or automatically provision user in local DB with a standard role
                Optional<User> localUserOpt = userRepository.findByUsername(username);
                String role = "MAKER";
                if (localUserOpt.isPresent()) {
                    role = localUserOpt.get().getRole();
                    if (Boolean.TRUE.equals(localUserOpt.get().getAccountLocked())) {
                        throw new LockedException("Account is locked (LDAP synced)");
                    }
                }
                return new UsernamePasswordAuthenticationToken(
                        username, password, Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role))
                );
            } else {
                throw new BadCredentialsException("Invalid Active Directory credentials");
            }
        } else {
            // Local Database Authentication with Security Rules
            Optional<User> userOpt = userRepository.findByUsername(username);
            if (userOpt.isPresent()) {
                User user = userOpt.get();

                if (Boolean.TRUE.equals(user.getAccountLocked())) {
                    throw new LockedException("User account is locked. Please contact the administrator.");
                }

                if (passwordEncoder.matches(password, user.getPassword())) {
                    // Reset failed attempts upon successful login
                    if (user.getFailedAttempts() > 0) {
                        user.setFailedAttempts(0);
                        userRepository.save(user);
                    }
                    log.info("Local DB Authentication Successful for user: {}", username);
                    return new UsernamePasswordAuthenticationToken(
                            username, password, Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole()))
                    );
                } else {
                    // Record failed attempts and lock account if limit reached
                    int attempts = user.getFailedAttempts() + 1;
                    user.setFailedAttempts(attempts);
                    int maxAllowed = settingService.getMaxFailedAttempts();
                    if (attempts >= maxAllowed) {
                        user.setAccountLocked(true);
                        log.warn("User {} has exceeded max login attempts and is now locked.", username);
                    }
                    userRepository.save(user);
                    throw new BadCredentialsException("Invalid username or password");
                }
            } else {
                throw new BadCredentialsException("Invalid username or password");
            }
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
