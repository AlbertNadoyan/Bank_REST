package com.example.bankcards.service;

import com.example.bankcards.dto.cardTransfer.CardTransferRequestDto;
import com.example.bankcards.dto.cardTransfer.CardTransferResponseDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardTransfer;
import com.example.bankcards.entity.enums.CardStatus;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.CardTransferException;
import com.example.bankcards.mapper.CardTransferMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.CardTransferRepository;
import com.example.bankcards.service.impl.CardTransferServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class CardTransferServiceImplTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private CardTransferRepository cardTransferRepository;

    @Mock
    private CardTransferMapper cardTransferMapper;

    @InjectMocks
    private CardTransferServiceImpl cardTransferService;

    private UUID fromCardId;
    private UUID toCardId;
    private Card fromCard;
    private Card toCard;
    private CardTransferRequestDto requestDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        fromCardId = UUID.randomUUID();
        toCardId = UUID.randomUUID();

        fromCard = Card.builder()
                .id(fromCardId)
                .balance(BigDecimal.valueOf(1000))
                .status(CardStatus.ACTIVE)
                .build();

        toCard = Card.builder()
                .id(toCardId)
                .balance(BigDecimal.valueOf(500))
                .status(CardStatus.ACTIVE)
                .build();

        requestDto = new CardTransferRequestDto(fromCardId, toCardId, BigDecimal.valueOf(200));
    }

    @Test
    void testTransferSuccess() {
        CardTransfer transfer = CardTransfer.builder()
                .id(UUID.randomUUID())
                .fromCard(fromCard)
                .toCard(toCard)
                .amount(requestDto.getAmount())
                .createdAt(LocalDateTime.now())
                .build();

        CardTransferResponseDto responseDto = mock(CardTransferResponseDto.class);

        when(cardRepository.findById(fromCardId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(toCardId)).thenReturn(Optional.of(toCard));
        when(cardTransferRepository.save(any(CardTransfer.class))).thenReturn(transfer);
        when(cardTransferMapper.toDto(any(CardTransfer.class))).thenReturn(responseDto);

        CardTransferResponseDto result = cardTransferService.transfer(requestDto);

        assertNotNull(result);
        verify(cardRepository).save(fromCard);
        verify(cardRepository).save(toCard);
    }

    @Test
    void testSenderCardNotFound() {
        when(cardRepository.findById(fromCardId)).thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class, () -> cardTransferService.transfer(requestDto));
    }

    @Test
    void testReceiverCardNotFound() {
        when(cardRepository.findById(fromCardId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(toCardId)).thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class, () -> cardTransferService.transfer(requestDto));
    }

    @Test
    void testInactiveCard() {
        fromCard.setStatus(CardStatus.BLOCKED);
        when(cardRepository.findById(fromCardId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(toCardId)).thenReturn(Optional.of(toCard));

        assertThrows(CardTransferException.class, () -> cardTransferService.transfer(requestDto));
    }

    @Test
    void testInsufficientBalance() {
        fromCard.setBalance(BigDecimal.valueOf(100));
        when(cardRepository.findById(fromCardId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(toCardId)).thenReturn(Optional.of(toCard));

        assertThrows(CardTransferException.class, () -> cardTransferService.transfer(requestDto));
    }
}
