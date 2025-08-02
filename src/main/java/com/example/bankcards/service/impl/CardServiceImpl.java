package com.example.bankcards.service.impl;

import com.example.bankcards.constant.ErrorMessagesConstants;
import com.example.bankcards.dto.card.CardRequestDto;
import com.example.bankcards.dto.card.CardResponseDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.CardStatus;
import com.example.bankcards.exception.CardAccessDeniedException;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.mapper.CardMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.CardService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private static final Logger logger = LoggerFactory.getLogger(CardServiceImpl.class);

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardMapper cardMapper;

    @Override
    public CardResponseDto createCard(CardRequestDto cardDto) {
        logger.info("Creating new card for userId: {}", cardDto.getOwnerId());
        User owner = userRepository.findById(cardDto.getOwnerId())
                .orElseThrow(() -> {
                    logger.warn("User not found with id: {}", cardDto.getOwnerId());
                    return new UserNotFoundException(ErrorMessagesConstants.USER_NOT_FOUND_MESSAGE);
                });

        Card card = Card.builder()
                .id(UUID.randomUUID())
                .cardNumber(cardDto.getCardNumber())
                .owner(owner)
                .expirationDate(cardDto.getExpirationDate())
                .status(CardStatus.valueOf(cardDto.getStatus()))
                .balance(cardDto.getBalance())
                .build();

        cardRepository.save(card);
        logger.info("Card successfully created with id: {}", card.getId());
        return cardMapper.toDto(card);
    }

    public Page<CardResponseDto> getCardsByUsernameAndSearch(String username, String search, int page, int size) {
        logger.info("Fetching cards for user: {} with search: {}", username, search);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    logger.warn("User not found with username: {}", username);
                    return new UserNotFoundException(ErrorMessagesConstants.USER_NOT_FOUND_MESSAGE);
                });

        Pageable pageable = PageRequest.of(page, size);
        Page<Card> cards;

        if (search != null && !search.isBlank()) {
            cards = cardRepository.findByOwnerIdAndCardNumberContainingIgnoreCase(user.getId(), search, pageable);
        } else {
            cards = cardRepository.findByOwnerId(user.getId(), pageable);
        }

        logger.info("Found {} cards", cards.getTotalElements());
        return cards.map(cardMapper::toDto);
    }

    @Override
    public List<CardResponseDto> getAllCards() {
        logger.info("Fetching all cards");
        return cardRepository.findAll().stream()
                .map(cardMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public CardResponseDto blockCard(UUID cardId) {
        logger.info("Blocking card with id: {}", cardId);
        return changeStatus(cardId, CardStatus.BLOCKED);
    }

    @Override
    public CardResponseDto activateCard(UUID cardId) {
        logger.info("Activating card with id: {}", cardId);
        return changeStatus(cardId, CardStatus.ACTIVE);
    }

    @Override
    public BigDecimal getCardBalance(UUID cardId, String username) {
        logger.info("Getting balance for cardId: {} by user: {}", cardId, username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    logger.warn("User not found with username: {}", username);
                    return new UserNotFoundException(ErrorMessagesConstants.USER_NOT_FOUND_MESSAGE);
                });

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> {
                    logger.warn("Card not found with id: {}", cardId);
                    return new CardNotFoundException(ErrorMessagesConstants.CARD_NOT_FOUND_MESSAGE);
                });

        if (!card.getOwner().getId().equals(user.getId())) {
            logger.warn("User {} attempted unauthorized access to card {}", username, cardId);
            throw new CardAccessDeniedException(ErrorMessagesConstants.CARD_ACCESS_DENIED);
        }

        logger.info("Returning balance for card: {}", cardId);
        return card.getBalance();
    }

    @Override
    public void deleteCard(UUID cardId) {
        logger.info("Deleting card with id: {}", cardId);
        if (!cardRepository.existsById(cardId)) {
            logger.warn("Card not found: {}", cardId);
            throw new CardNotFoundException(ErrorMessagesConstants.CARD_NOT_FOUND_MESSAGE);
        }
        cardRepository.deleteById(cardId);
        logger.info("Card deleted: {}", cardId);
    }

    private CardResponseDto changeStatus(UUID cardId, CardStatus newStatus) {
        logger.info("Changing status for card {} to {}", cardId, newStatus);

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> {
                    logger.warn("Card not found: {}", cardId);
                    return new CardNotFoundException(ErrorMessagesConstants.CARD_NOT_FOUND_MESSAGE);
                });

        card.setStatus(newStatus);
        cardRepository.save(card);

        logger.info("Card status updated: {}", cardId);
        return cardMapper.toDto(card);
    }
}
