package com.andrej911.bankcardsystem.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class CardExpirationScheduler {

    private static final Logger log = LoggerFactory.getLogger(CardExpirationScheduler.class);

    private final CardService cardService;

    public CardExpirationScheduler(CardService cardService) {
        this.cardService = cardService;
    }

    @Scheduled(cron = "${app.card.expiration-cron}")
    public void runOnSchedule() {
        run("scheduled");
    }

    @EventListener(ApplicationReadyEvent.class)
    public void runOnStartup() {
        run("startup");
    }

    private void run(String trigger) {
  
        try {
            int count = cardService.expireOutdatedCards(LocalDate.now());
            log.info("Card expiration job ({}) finished: {} card(s) marked as EXPIRED", trigger, count);
        } catch (Exception e) {
         
            log.error("Card expiration job ({}) failed", trigger, e);
        }
    }
}