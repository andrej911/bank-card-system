package com.andrej911.bankcardsystem.repository;

import com.andrej911.bankcardsystem.model.Card;
import com.andrej911.bankcardsystem.model.CardStatus;
import org.springframework.data.jpa.domain.Specification;

public final class CardSpecifications {

    private CardSpecifications() {
    }

    public static Specification<Card> ownedBy(String username) {
        return (root, query, cb) -> cb.equal(root.get("owner").get("username"), username);
    }

    public static Specification<Card> hasStatus(CardStatus status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<Card> hasLast4(String last4) {
        return (root, query, cb) -> last4 == null ? null : cb.equal(root.get("last4"), last4);
    }
}
