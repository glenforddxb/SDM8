package com.cth.sdm.config;

import com.cth.sdm.model.User;
import com.cth.sdm.repository.UserRepository;
import com.cth.sdm.service.SettingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class CustomAuthenticationProviderTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private SettingService settingService;

    @InjectMocks
    private CustomAuthenticationProvider authProvider;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testAuthenticate_LdapSuccess() {
        when(settingService.isLdapEnabled()).thenReturn(true);
        when(userRepository.findByUsername("ldap_user")).thenReturn(Optional.empty());

        Authentication auth = new UsernamePasswordAuthenticationToken("ldap_user", "password");
        Authentication result = authProvider.authenticate(auth);

        assertNotNull(result);
        assertTrue(result.isAuthenticated());
        assertEquals("ldap_user", result.getName());
    }

    @Test
    public void testAuthenticate_LocalSuccess() {
        when(settingService.isLdapEnabled()).thenReturn(false);
        User user = User.builder()
                .username("local_user")
                .password("hashed_password")
                .role("MAKER")
                .failedAttempts(0)
                .accountLocked(false)
                .build();

        when(userRepository.findByUsername("local_user")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "hashed_password")).thenReturn(true);

        Authentication auth = new UsernamePasswordAuthenticationToken("local_user", "password");
        Authentication result = authProvider.authenticate(auth);

        assertNotNull(result);
        assertTrue(result.isAuthenticated());
        assertEquals("local_user", result.getName());
    }

    @Test
    public void testAuthenticate_LocalFailed_IncrementsAttemptsAndLocks() {
        when(settingService.isLdapEnabled()).thenReturn(false);
        when(settingService.getMaxFailedAttempts()).thenReturn(3);

        User user = User.builder()
                .username("local_user")
                .password("hashed_password")
                .role("MAKER")
                .failedAttempts(2)
                .accountLocked(false)
                .build();

        when(userRepository.findByUsername("local_user")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong_password", "hashed_password")).thenReturn(false);

        Authentication auth = new UsernamePasswordAuthenticationToken("local_user", "wrong_password");

        assertThrows(BadCredentialsException.class, () -> {
            authProvider.authenticate(auth);
        });

        assertEquals(3, user.getFailedAttempts());
        assertTrue(user.getAccountLocked());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    public void testAuthenticate_LockedUser_ThrowsLockedException() {
        when(settingService.isLdapEnabled()).thenReturn(false);
        User user = User.builder()
                .username("locked_user")
                .accountLocked(true)
                .build();

        when(userRepository.findByUsername("locked_user")).thenReturn(Optional.of(user));

        Authentication auth = new UsernamePasswordAuthenticationToken("locked_user", "any");

        assertThrows(LockedException.class, () -> {
            authProvider.authenticate(auth);
        });
    }
}
