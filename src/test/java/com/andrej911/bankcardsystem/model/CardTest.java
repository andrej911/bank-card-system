package com.andrej911.bankcardsystem.model;

import com.andrej911.bankcardsystem.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CardTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 29);

    private Card card(CardStatus status, LocalDate expiryDate) {
        Card card = new Card();
        card.setStatus(status);
        card.setExpiryDate(expiryDate);
        return card;
    }

    @Test
    void block_activeCard_becomesBlocked() {
        Card card = card(CardStatus.ACTIVE, TODAY.plusYears(1));

        card.block();

        assertThat(card.getStatus()).isEqualTo(CardStatus.BLOCKED);
    }

    @Test
    void block_alreadyBlockedCard_throws() {
        Card card = card(CardStatus.BLOCKED, TODAY.plusYears(1));

        assertThatThrownBy(card::block).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void block_expiredCard_throws() {
        Card card = card(CardStatus.EXPIRED, TODAY.minusDays(1));

        assertThatThrownBy(card::block).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void activate_blockedCard_becomesActive() {
        Card card = card(CardStatus.BLOCKED, TODAY.plusYears(1));

        card.activate(TODAY);

        assertThat(card.getStatus()).isEqualTo(CardStatus.ACTIVE);
    }

    @Test
    void activate_alreadyActiveCard_throws() {
        Card card = card(CardStatus.ACTIVE, TODAY.plusYears(1));

        assertThatThrownBy(() -> card.activate(TODAY)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void activate_expiredStatus_throws() {
        Card card = card(CardStatus.EXPIRED, TODAY.minusDays(1));

        assertThatThrownBy(() -> card.activate(TODAY)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void activate_blockedCardWithPastExpiryDate_throws() {
        Card card = card(CardStatus.BLOCKED, TODAY.minusDays(1));

        assertThatThrownBy(() -> card.activate(TODAY)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void activate_onLastDayOfValidity_works() {

        Card card = card(CardStatus.BLOCKED, TODAY);

        card.activate(TODAY);

        assertThat(card.getStatus()).isEqualTo(CardStatus.ACTIVE);
    }
    
    @Test
    void expire_activeCard_becomesExpired() {
        Card card = card(CardStatus.ACTIVE, TODAY.minusDays(1));

        card.expire();

        assertThat(card.getStatus()).isEqualTo(CardStatus.EXPIRED);
    }

    @Test
    void expire_blockedCard_becomesExpired() {
        Card card = card(CardStatus.BLOCKED, TODAY.minusDays(1));

        card.expire();

        assertThat(card.getStatus()).isEqualTo(CardStatus.EXPIRED);
    }

    @Test
    void expire_alreadyExpiredCard_staysExpired() {
        Card card = card(CardStatus.EXPIRED, TODAY.minusDays(1));

        card.expire();

        assertThat(card.getStatus()).isEqualTo(CardStatus.EXPIRED);
    }
}