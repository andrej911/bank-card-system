package com.andrej911.bankcardsystem.controller;

import com.andrej911.bankcardsystem.dto.UserResponse;
import com.andrej911.bankcardsystem.service.AdminUserService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public PagedModel<UserResponse> getAllUsers(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        return new PagedModel<>(adminUserService.getAllUsers(pageable));
    }

    @PatchMapping("/{id}/disable")
    public UserResponse disableUser(@PathVariable Long id, Principal principal) {
        return adminUserService.disableUser(id, principal.getName());
    }

    @PatchMapping("/{id}/enable")
    public UserResponse enableUser(@PathVariable Long id) {
        return adminUserService.enableUser(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id, Principal principal) {
        adminUserService.deleteUser(id, principal.getName());
        return ResponseEntity.noContent().build();
    }
}