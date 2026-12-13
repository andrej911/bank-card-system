package com.andrej911.bankcardsystem.service;

import com.andrej911.bankcardsystem.dto.BalanceResponse;
import com.andrej911.bankcardsystem.dto.CardResponse;
import com.andrej911.bankcardsystem.exception.ResourceNotFoundException;
import com.andrej911.bankcardsystem.model.Card;
import com.andrej911.bankcardsystem.model.CardStatus;
import com.andrej911.bankcardsystem.repository.CardRepository;
import com.andrej911.bankcardsystem.repository.CardSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserCardService {

    private final CardRepository cardRepository;

    public UserCardService(CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    public Page<CardResponse> getMyCards(String username, CardStatus status, String last4, Pageable pageable) {
        
        Specification<Card> spec = Specification.allOf(
                CardSpecifications.ownedBy(username),   
                CardSpecifications.hasStatus(status),   
                CardSpecifications.hasLast4(last4));
        return cardRepository.findAll(spec, pageable).map(CardResponse::from);
    }

    public CardResponse getMyCard(String username, Long cardId) {
        return CardResponse.from(findMyCardOrThrow(username, cardId));
    }

    public BalanceResponse getMyBalance(String username, Long cardId) {
        return BalanceResponse.from(findMyCardOrThrow(username, cardId));
    }

    private Card findMyCardOrThrow(String username, Long cardId) {
        return cardRepository.findByIdAndOwnerUsername(cardId, username)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));
    }
    
    @Transactional
    public CardResponse requestBlock(String username, Long cardId) {
        Card card = findMyCardOrThrow(username, cardId);
        card.requestBlock();
        return CardResponse.from(card);
    }
}
