package com.andrej911.bankcardsystem.service;

import com.andrej911.bankcardsystem.dto.UserResponse;
import com.andrej911.bankcardsystem.exception.BusinessRuleException;
import com.andrej911.bankcardsystem.exception.ResourceNotFoundException;
import com.andrej911.bankcardsystem.model.Role;
import com.andrej911.bankcardsystem.model.User;
import com.andrej911.bankcardsystem.repository.CardRepository;
import com.andrej911.bankcardsystem.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private CardRepository cardRepository;

    @InjectMocks
    private AdminUserService adminUserService;

    private User user(Long id, String username) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setPassword("hash");
        user.setRole(Role.ROLE_USER);
        return user;
    }

    @Test
    void getAllUsers_returnsPageOfResponses() {
        Pageable pageable = PageRequest.of(0, 10);
        when(userRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(user(2L, "bob")), pageable, 1));

        Page<UserResponse> result = adminUserService.getAllUsers(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).username()).isEqualTo("bob");
        assertThat(result.getContent().get(0).enabled()).isTrue();
    }

    @Test
    void disableUser_disablesAnotherUser() {
        when(userRepository.findById(2L)).thenReturn(Optional.of(user(2L, "bob")));

        UserResponse response = adminUserService.disableUser(2L, "admin");

        assertThat(response.enabled()).isFalse();
    }

    @Test
    void disableUser_ownAccount_throwsAndKeepsUserEnabled() {
        User admin = user(1L, "admin");
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> adminUserService.disableUser(1L, "admin"))
                .isInstanceOf(BusinessRuleException.class);

        assertThat(admin.isEnabled()).isTrue();
    }

    @Test
    void disableUser_unknownUser_throwsNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminUserService.disableUser(99L, "admin"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void enableUser_enablesDisabledUser() {
        User bob = user(2L, "bob");
        bob.disable();
        when(userRepository.findById(2L)).thenReturn(Optional.of(bob));

        UserResponse response = adminUserService.enableUser(2L);

        assertThat(response.enabled()).isTrue();
    }

    @Test
    void deleteUser_withoutCards_deletesUser() {
        User bob = user(2L, "bob");
        when(userRepository.findById(2L)).thenReturn(Optional.of(bob));
        when(cardRepository.existsByOwnerId(2L)).thenReturn(false);

        adminUserService.deleteUser(2L, "admin");

        verify(userRepository).delete(bob);
    }

    @Test
    void deleteUser_withCards_throwsAndDoesNotDelete() {
        when(userRepository.findById(2L)).thenReturn(Optional.of(user(2L, "bob")));
        when(cardRepository.existsByOwnerId(2L)).thenReturn(true);

        assertThatThrownBy(() -> adminUserService.deleteUser(2L, "admin"))
                .isInstanceOf(BusinessRuleException.class);

        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    void deleteUser_ownAccount_throwsAndDoesNotDelete() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L, "admin")));

        assertThatThrownBy(() -> adminUserService.deleteUser(1L, "admin"))
                .isInstanceOf(BusinessRuleException.class);

        verify(userRepository, never()).delete(any(User.class));
    }
}
