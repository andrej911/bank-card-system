package com.andrej911.bankcardsystem.service;

import com.andrej911.bankcardsystem.crypto.CardNumberHasher;
import com.andrej911.bankcardsystem.crypto.CardNumberUtils;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardNumberHasher hasher;

    public CardService(CardRepository cardRepository,
                       UserRepository userRepository,
                       CardNumberHasher hasher) {
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
        this.hasher = hasher;
    }

    @Transactional
    public CardResponse createCard(CreateCardRequest request) {
  
        String number = CardNumberUtils.normalize(request.cardNumber());
        String hash = hasher.hash(number);


        if (cardRepository.existsByNumberHash(hash)) {
            throw new ResourceAlreadyExistsException("Card with this number already exists");
        }

        User owner = userRepository.findById(request.ownerId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Card card = new Card();
        card.setCardNumber(number);                   
        card.setLast4(CardNumberUtils.last4(number));
        card.setNumberHash(hash);
        card.setOwner(owner);
        card.setExpiryDate(request.expiryDate());

        BigDecimal balance = request.initialBalance() == null ? BigDecimal.ZERO : request.initialBalance();
        card.setBalance(balance.setScale(2, RoundingMode.UNNECESSARY));
        return CardResponse.from(cardRepository.save(card));
    }

    public CardResponse getCard(Long cardId) {
        return CardResponse.from(findCardOrThrow(cardId));
    }

    public Page<CardResponse> getAllCards(Pageable pageable) {

        return cardRepository.findAll(pageable).map(CardResponse::from);
    }

    @Transactional
    public CardResponse blockCard(Long cardId) {
        Card card = findCardOrThrow(cardId);
        card.block(); 
        return CardResponse.from(card);
    }

    @Transactional
    public CardResponse activateCard(Long cardId) {
        Card card = findCardOrThrow(cardId);
        card.activate(LocalDate.now());
        return CardResponse.from(card);
    }

    @Transactional
    public void deleteCard(Long cardId) {
        Card card = findCardOrThrow(cardId);

        if (card.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new BusinessRuleException("Card with non-zero balance cannot be deleted");
        }
        cardRepository.delete(card);
    }
    
    @Transactional
    public int expireOutdatedCards(LocalDate today) {
        List<Card> outdated = cardRepository.findByStatusNotAndExpiryDateBefore(CardStatus.EXPIRED, today);
        outdated.forEach(Card::expire);
        return outdated.size();
    }

    private Card findCardOrThrow(Long cardId) {
        return cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));
    }
    
    public Page<CardResponse> getBlockRequests(Pageable pageable) {
        return cardRepository.findByBlockRequestedTrue(pageable).map(CardResponse::from);
    }

    @Transactional
    public CardResponse declineBlockRequest(Long cardId) {
        Card card = findCardOrThrow(cardId);
        card.declineBlockRequest();
        return CardResponse.from(card);
    }
}
