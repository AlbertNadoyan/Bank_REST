package com.example.bankcards.service;

import com.example.bankcards.dto.card.CardRequestDto;
import com.example.bankcards.dto.card.CardResponseDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.CardStatus;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.mapper.CardMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.impl.CardServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CardServiceImplTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CardMapper cardMapper;

    @InjectMocks
    private CardServiceImpl cardService;

    private User user;
    private Card card;
    private UUID cardId;
    private CardRequestDto cardRequestDto;
    private CardResponseDto cardResponseDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        cardId = UUID.randomUUID();
        user = User.builder()
                .id(UUID.randomUUID())
                .username("testuser")
                .build();
        card = Card.builder()
                .id(cardId)
                .cardNumber("1234567890123456")
                .owner(user)
                .expirationDate(LocalDate.now().plusYears(1))
                .status(CardStatus.ACTIVE)
                .balance(BigDecimal.valueOf(1000))
                .build();
        cardRequestDto = new CardRequestDto(
                "1234567890123456",
                user.getId(),
                LocalDate.now().plusYears(1),
                "ACTIVE",
                BigDecimal.valueOf(1000)
        );
        cardResponseDto = new CardResponseDto(
                cardId,
                "1234567890123456",
                user.getId(), // ← вот тут была ошибка
                LocalDate.now().plusYears(1),
                "ACTIVE",
                BigDecimal.valueOf(1000)
        );
    }

    @Test
    void createCard_success() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(cardRepository.save(any(Card.class))).thenReturn(card);
        when(cardMapper.toDto(any(Card.class))).thenReturn(cardResponseDto);

        CardResponseDto result = cardService.createCard(cardRequestDto);

        assertNotNull(result);
        assertEquals("1234567890123456", result.getCardNumber());
        verify(cardRepository).save(any(Card.class));
    }

    @Test
    void createCard_userNotFound_throwsException() {
        when(userRepository.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> cardService.createCard(cardRequestDto));
    }

    @Test
    void getCardBalance_success() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));

        BigDecimal balance = cardService.getCardBalance(cardId, "testuser");

        assertEquals(BigDecimal.valueOf(1000), balance);
    }

    @Test
    void getCardBalance_cardNotFound_throwsException() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(cardRepository.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class, () -> cardService.getCardBalance(cardId, "testuser"));
    }

    @Test
    void getCardBalance_accessDenied_throwsException() {
        User otherUser = User.builder().id(UUID.randomUUID()).username("other").build();
        Card foreignCard = Card.builder().id(cardId).owner(otherUser).balance(BigDecimal.valueOf(1000)).build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(cardRepository.findById(cardId)).thenReturn(Optional.of(foreignCard));

        assertThrows(RuntimeException.class, () -> cardService.getCardBalance(cardId, "testuser"));
    }

    @Test
    void deleteCard_success() {
        when(cardRepository.existsById(cardId)).thenReturn(true);

        cardService.deleteCard(cardId);

        verify(cardRepository).deleteById(cardId);
    }

    @Test
    void deleteCard_notFound_throwsException() {
        when(cardRepository.existsById(cardId)).thenReturn(false);

        assertThrows(CardNotFoundException.class, () -> cardService.deleteCard(cardId));
    }

    @Test
    void blockCard_success() {
        card.setStatus(CardStatus.ACTIVE);
        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));
        when(cardRepository.save(card)).thenReturn(card);
        when(cardMapper.toDto(card)).thenReturn(cardResponseDto);

        CardResponseDto result = cardService.blockCard(cardId);

        assertEquals("ACTIVE", result.getStatus());
    }
}
