package com.andrej911.bankcardsystem.dto;

import com.andrej911.bankcardsystem.crypto.CardNumberUtils;
import com.andrej911.bankcardsystem.model.Card;

import java.math.BigDecimal;

public record BalanceResponse(Long cardId, String maskedNumber, BigDecimal balance) {

    public static BalanceResponse from(Card card) {
        return new BalanceResponse(card.getId(), CardNumberUtils.masked(card.getLast4()), card.getBalance());
    }
}
