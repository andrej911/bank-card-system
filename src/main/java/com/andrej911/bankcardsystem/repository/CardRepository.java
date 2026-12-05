package com.andrej911.bankcardsystem.repository;

import com.andrej911.bankcardsystem.model.Card;
import com.andrej911.bankcardsystem.model.CardStatus;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRepository extends JpaRepository<Card, Long> {

    boolean existsByNumberHash(String numberHash);

    @Override
    @EntityGraph(attributePaths = "owner")
    Page<Card> findAll(Pageable pageable);
    
    List<Card> findByStatusNotAndExpiryDateBefore(CardStatus status, LocalDate date);
}