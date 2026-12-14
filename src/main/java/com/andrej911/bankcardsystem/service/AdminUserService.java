package com.andrej911.bankcardsystem.service;

import com.andrej911.bankcardsystem.dto.UserResponse;
import com.andrej911.bankcardsystem.exception.BusinessRuleException;
import com.andrej911.bankcardsystem.exception.ResourceNotFoundException;
import com.andrej911.bankcardsystem.model.User;
import com.andrej911.bankcardsystem.repository.CardRepository;
import com.andrej911.bankcardsystem.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AdminUserService {

    private final UserRepository userRepository;
    private final CardRepository cardRepository;

    public AdminUserService(UserRepository userRepository, CardRepository cardRepository) {
        this.userRepository = userRepository;
        this.cardRepository = cardRepository;
    }

    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserResponse::from);
    }

    @Transactional
    public UserResponse disableUser(Long userId, String actingUsername) {
        User user = findUserOrThrow(userId);
        if (user.getUsername().equals(actingUsername)) {
            throw new BusinessRuleException("You cannot disable your own account");
        }
        user.disable();
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse enableUser(Long userId) {
        User user = findUserOrThrow(userId);
        user.enable();
        return UserResponse.from(user);
    }

    @Transactional
    public void deleteUser(Long userId, String actingUsername) {
        User user = findUserOrThrow(userId);
        if (user.getUsername().equals(actingUsername)) {
            throw new BusinessRuleException("You cannot delete your own account");
        }

        if (cardRepository.existsByOwnerId(userId)) {
            throw new BusinessRuleException("User has cards and cannot be deleted");
        }
        userRepository.delete(user);
    }

    private User findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}