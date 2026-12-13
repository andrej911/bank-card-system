package com.andrej911.bankcardsystem.service;

import com.andrej911.bankcardsystem.dto.BalanceResponse;
import com.andrej911.bankcardsystem.dto.CardResponse;
import com.andrej911.bankcardsystem.exception.ResourceNotFoundException;
import com.andrej911.bankcardsystem.model.Card;
import com.andrej911.bankcardsystem.model.CardStatus;
import com.andrej911.bankcardsystem.model.User;
import com.andrej911.bankcardsystem.repository.CardRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserCardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @InjectMocks
    private UserCardService userCardService;

    private Card card() {
        Card card = new Card();
        card.setOwner(new User());
        card.setLast4("1111");
        card.setExpiryDate(LocalDate.now().plusYears(1));
        card.setBalance(new BigDecimal("250.00"));
        return card;
    }

    @Test
    void getMyCard_returnsMaskedCard_andAsksRepositoryForThisUsersCard() {
        when(cardRepository.findByIdAndOwnerUsername(5L, "alice")).thenReturn(Optional.of(card()));

        CardResponse response = userCardService.getMyCard("alice", 5L);

        assertThat(response.maskedNumber()).isEqualTo("**** **** **** 1111");
        verify(cardRepository).findByIdAndOwnerUsername(5L, "alice");
    }

    @Test
    void getMyCard_ofAnotherUserOrMissing_throwsNotFound() {
        when(cardRepository.findByIdAndOwnerUsername(5L, "mallory")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userCardService.getMyCard("mallory", 5L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Card not found");
    }

    @Test
    void getMyBalance_returnsBalanceOfOwnCard() {
        when(cardRepository.findByIdAndOwnerUsername(5L, "alice")).thenReturn(Optional.of(card()));

        BalanceResponse response = userCardService.getMyBalance("alice", 5L);

        assertThat(response.balance()).isEqualByComparingTo("250.00");
        assertThat(response.maskedNumber()).isEqualTo("**** **** **** 1111");
    }

    @Test
    void getMyBalance_ofAnotherUser_throwsNotFound() {
        when(cardRepository.findByIdAndOwnerUsername(5L, "mallory")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userCardService.getMyBalance("mallory", 5L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getMyCards_returnsPageOfMaskedCards() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Card> page = new PageImpl<>(List.of(card()), pageable, 1);
        when(cardRepository.findAll(ArgumentMatchers.<Specification<Card>>any(), eq(pageable)))
                .thenReturn(page);

        Page<CardResponse> result = userCardService.getMyCards("alice", CardStatus.ACTIVE, "1111", pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).maskedNumber()).isEqualTo("**** **** **** 1111");
    }
    
    @Test
    void requestBlock_marksOwnCard() {
        Card card = card();
        when(cardRepository.findByIdAndOwnerUsername(5L, "alice")).thenReturn(Optional.of(card));

        CardResponse response = userCardService.requestBlock("alice", 5L);

        assertThat(response.blockRequested()).isTrue();
        assertThat(card.isBlockRequested()).isTrue();
    }

    @Test
    void requestBlock_ofAnotherUser_throwsNotFound() {
        when(cardRepository.findByIdAndOwnerUsername(5L, "mallory")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userCardService.requestBlock("mallory", 5L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
