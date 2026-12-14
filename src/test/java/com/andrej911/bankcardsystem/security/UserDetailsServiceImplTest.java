package com.andrej911.bankcardsystem.security;

import com.andrej911.bankcardsystem.model.Role;
import com.andrej911.bankcardsystem.model.User;
import com.andrej911.bankcardsystem.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserDetailsServiceImpl service;

    private User user(boolean enabled) {
        User user = new User();
        user.setUsername("alice");
        user.setPassword("hash");
        user.setRole(Role.ROLE_USER);
        user.setEnabled(enabled);
        return user;
    }

    @Test
    void loadUserByUsername_enabledUser_isEnabledWithRoleAuthority() {
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user(true)));

        UserDetails details = service.loadUserByUsername("alice");

        assertThat(details.isEnabled()).isTrue();
        assertThat(details.getAuthorities()).extracting("authority").containsExactly("ROLE_USER");
    }

    @Test
    void loadUserByUsername_disabledUser_isNotEnabled() {
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user(false)));

        assertThat(service.loadUserByUsername("alice").isEnabled()).isFalse();
    }

    @Test
    void loadUserByUsername_unknownUser_throws() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadUserByUsername("ghost"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}