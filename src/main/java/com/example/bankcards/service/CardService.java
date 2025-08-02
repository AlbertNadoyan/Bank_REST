package com.example.bankcards.service;

import com.example.bankcards.dto.card.CardRequestDto;
import com.example.bankcards.dto.card.CardResponseDto;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface CardService {

    CardResponseDto createCard(CardRequestDto cardDto);

    Page<CardResponseDto> getCardsByUsernameAndSearch(String username, String search, int page, int size);

    List<CardResponseDto> getAllCards();

    CardResponseDto blockCard(UUID cardId);

    CardResponseDto activateCard(UUID cardId);

    BigDecimal getCardBalance(UUID cardId, String username);

    void deleteCard(UUID cardId);
}
