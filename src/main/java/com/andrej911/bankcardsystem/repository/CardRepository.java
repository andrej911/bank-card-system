package com.andrej911.bankcardsystem.repository;

import com.andrej911.bankcardsystem.model.Card;
import com.andrej911.bankcardsystem.model.CardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


public interface CardRepository extends JpaRepository<Card, Long>, JpaSpecificationExecutor<Card> {

    boolean existsByNumberHash(String numberHash);

    List<Card> findByStatusNotAndExpiryDateBefore(CardStatus status, LocalDate date);

    @Override
    @EntityGraph(attributePaths = "owner")
    Page<Card> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "owner")
    Page<Card> findAll(Specification<Card> spec, Pageable pageable);

    @EntityGraph(attributePaths = "owner")
    Optional<Card> findByIdAndOwnerUsername(Long id, String ownerUsername);
    
    @EntityGraph(attributePaths = "owner")
    Page<Card> findByBlockRequestedTrue(Pageable pageable);
    
    boolean existsByOwnerId(Long ownerId);
}