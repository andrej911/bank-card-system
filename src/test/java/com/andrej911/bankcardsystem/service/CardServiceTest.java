package com.andrej911.bankcardsystem.service;

import com.andrej911.bankcardsystem.crypto.CardNumberHasher;
import com.andrej911.bankcardsystem.dto.CardResponse;
import com.andrej911.bankcardsystem.dto.CreateCardRequest;
import com.andrej911.bankcardsystem.exception.BusinessRuleException;
import com.andrej911.bankcardsystem.exception.ResourceAlreadyExistsException;
import com.andrej911.bankcardsystem.exception.ResourceNotFoundException;
import com.andrej911.bankcardsystem.model.Card;
import com.andrej911.bankcardsystem.model.CardStatus;
import com.andrej911.bankcardsystem.model.User;
import com.andrej911.bankcardsystem.repository.CardRepository;
import com.andrej911.bankcardsystem.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CardNumberHasher hasher;

    @InjectMocks
    private CardService cardService;

    private final LocalDate nextYear = LocalDate.now().plusYears(1);

    private Card existingCard(BigDecimal balance) {
        Card card = new Card();
        card.setOwner(new User());
        card.setLast4("1111");
        card.setExpiryDate(nextYear);
        card.setBalance(balance);
        return card;
    }

    @Test
    void createCard_savesNormalizedNumberHashAndLast4() {
        User owner = new User();
        when(hasher.hash("4111111111111111")).thenReturn("hash-1");
        when(cardRepository.existsByNumberHash("hash-1")).thenReturn(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CardResponse response = cardService.createCard(
                new CreateCardRequest("4111 1111 1111 1111", 1L, nextYear, new BigDecimal("100")));
        
        ArgumentCaptor<Card> captor = ArgumentCaptor.forClass(Card.class);
        verify(cardRepository).save(captor.capture());
        Card saved = captor.getValue();

        assertThat(saved.getCardNumber()).isEqualTo("4111111111111111");
        assertThat(saved.getLast4()).isEqualTo("1111");
        assertThat(saved.getNumberHash()).isEqualTo("hash-1");
        assertThat(saved.getOwner()).isSameAs(owner);
        assertThat(saved.getStatus()).isEqualTo(CardStatus.ACTIVE);
        assertThat(saved.getBalance()).isEqualByComparingTo("100");
        assertThat(saved.getBalance().scale()).isEqualTo(2);
        assertThat(response.maskedNumber()).isEqualTo("**** **** **** 1111");
    }

    @Test
    void createCard_duplicateNumber_throwsAndDoesNotSave() {
        when(hasher.hash("4111111111111111")).thenReturn("hash-1");
        when(cardRepository.existsByNumberHash("hash-1")).thenReturn(true);

        assertThatThrownBy(() -> cardService.createCard(
                new CreateCardRequest("4111111111111111", 1L, nextYear, null)))
                .isInstanceOf(ResourceAlreadyExistsException.class);

        verify(cardRepository, never()).save(any());
    }

    @Test
    void createCard_unknownOwner_throwsNotFound() {
        when(hasher.hash("4111111111111111")).thenReturn("hash-1");
        when(cardRepository.existsByNumberHash("hash-1")).thenReturn(false);
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cardService.createCard(
                new CreateCardRequest("4111111111111111", 99L, nextYear, null)))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(cardRepository, never()).save(any());
    }

    @Test
    void getCard_notFound_throws() {
        when(cardRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cardService.getCard(5L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void blockCard_changesStatusToBlocked() {
        Card card = existingCard(BigDecimal.TEN);
        when(cardRepository.findById(5L)).thenReturn(Optional.of(card));

        CardResponse response = cardService.blockCard(5L);

        assertThat(response.status()).isEqualTo(CardStatus.BLOCKED);
    }

    @Test
    void deleteCard_withMoneyOnBalance_throwsAndDoesNotDelete() {
        Card card = existingCard(new BigDecimal("10.00"));
        when(cardRepository.findById(5L)).thenReturn(Optional.of(card));

        assertThatThrownBy(() -> cardService.deleteCard(5L))
                .isInstanceOf(BusinessRuleException.class);

        verify(cardRepository, never()).delete(any(Card.class));
    }

    @Test
    void deleteCard_withZeroBalance_deletesCard() {
        Card card = existingCard(new BigDecimal("0.00"));
        when(cardRepository.findById(5L)).thenReturn(Optional.of(card));

        cardService.deleteCard(5L);

        verify(cardRepository).delete(card);
    }
    
    @Test
    void expireOutdatedCards_marksFoundCardsAsExpired_andReturnsCount() {
        LocalDate today = LocalDate.of(2026, 11, 30);
        Card active = existingCard(BigDecimal.TEN);
        Card blocked = existingCard(BigDecimal.ZERO);
        blocked.setStatus(CardStatus.BLOCKED);
        when(cardRepository.findByStatusNotAndExpiryDateBefore(CardStatus.EXPIRED, today))
                .thenReturn(List.of(active, blocked));

        int count = cardService.expireOutdatedCards(today);

        assertThat(count).isEqualTo(2);
        assertThat(active.getStatus()).isEqualTo(CardStatus.EXPIRED);
        assertThat(blocked.getStatus()).isEqualTo(CardStatus.EXPIRED);
    }

    @Test
    void expireOutdatedCards_nothingToExpire_returnsZero() {
        LocalDate today = LocalDate.of(2026, 11, 30);
        when(cardRepository.findByStatusNotAndExpiryDateBefore(CardStatus.EXPIRED, today))
                .thenReturn(List.of());

        assertThat(cardService.expireOutdatedCards(today)).isZero();
    }
    
    @Test
    void getBlockRequests_returnsPageOfCardsWithPendingRequests() {
        Pageable pageable = PageRequest.of(0, 10);
        Card card = existingCard(BigDecimal.TEN);
        card.requestBlock();
        when(cardRepository.findByBlockRequestedTrue(pageable))
                .thenReturn(new PageImpl<>(List.of(card), pageable, 1));

        Page<CardResponse> result = cardService.getBlockRequests(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).blockRequested()).isTrue();
    }

    @Test
    void declineBlockRequest_clearsFlag() {
        Card card = existingCard(BigDecimal.TEN);
        card.requestBlock();
        when(cardRepository.findById(5L)).thenReturn(Optional.of(card));

        CardResponse response = cardService.declineBlockRequest(5L);

        assertThat(response.blockRequested()).isFalse();
    }

    @Test
    void declineBlockRequest_unknownCard_throwsNotFound() {
        when(cardRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cardService.declineBlockRequest(5L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}