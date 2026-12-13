package com.andrej911.bankcardsystem.controller;

import com.andrej911.bankcardsystem.dto.BalanceResponse;
import com.andrej911.bankcardsystem.dto.CardResponse;
import com.andrej911.bankcardsystem.model.CardStatus;
import com.andrej911.bankcardsystem.service.UserCardService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/user/cards")
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
public class UserCardController {

    private final UserCardService userCardService;

    public UserCardController(UserCardService userCardService) {
        this.userCardService = userCardService;
    }

    @GetMapping
    public PagedModel<CardResponse> getMyCards(
            Principal principal,
            @RequestParam(required = false) CardStatus status,
            @RequestParam(required = false)
            @Pattern(regexp = "\\d{4}", message = "last4 must be exactly 4 digits") String last4,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        return new PagedModel<>(userCardService.getMyCards(principal.getName(), status, last4, pageable));
    }

    @GetMapping("/{id}")
    public CardResponse getMyCard(Principal principal, @PathVariable Long id) {
        return userCardService.getMyCard(principal.getName(), id);
    }

    @GetMapping("/{id}/balance")
    public BalanceResponse getMyBalance(Principal principal, @PathVariable Long id) {
        return userCardService.getMyBalance(principal.getName(), id);
    }
    
    @PostMapping("/{id}/block-request")
    public ResponseEntity<CardResponse> requestBlock(Principal principal, @PathVariable Long id) {
        CardResponse response = userCardService.requestBlock(principal.getName(), id);
        return ResponseEntity.accepted().body(response);
    }
}