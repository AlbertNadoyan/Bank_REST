package com.example.bankcards.service.impl;

import com.example.bankcards.constant.ErrorMessagesConstants;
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
import com.example.bankcards.service.CardTransferService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CardTransferServiceImpl implements CardTransferService {

    private static final Logger logger = LoggerFactory.getLogger(CardTransferServiceImpl.class);

    private final CardRepository cardRepository;
    private final CardTransferRepository cardTransferRepository;
    private final CardTransferMapper cardTransferMapper;

    @Transactional
    @Override
    public CardTransferResponseDto transfer(CardTransferRequestDto requestDto) {
        logger.info("Initiating transfer from card {} to card {}, amount: {}",
                requestDto.getFromCardId(), requestDto.getToCardId(), requestDto.getAmount());

        Card fromCard = cardRepository.findById(requestDto.getFromCardId())
                .orElseThrow(() -> {
                    logger.warn("Sender card not found: {}", requestDto.getFromCardId());
                    return new CardNotFoundException(ErrorMessagesConstants.SENDER_CARD_NOT_FOUND);
                });

        Card toCard = cardRepository.findById(requestDto.getToCardId())
                .orElseThrow(() -> {
                    logger.warn("Receiver card not found: {}", requestDto.getToCardId());
                    return new CardNotFoundException(ErrorMessagesConstants.RECEIVER_CARD_NOT_FOUND);
                });

        if (fromCard.getStatus() != CardStatus.ACTIVE || toCard.getStatus() != CardStatus.ACTIVE) {
            logger.warn("One of the cards is inactive");
            throw new CardTransferException(ErrorMessagesConstants.CARD_TRANSFER_INACTIVE_CARDS);
        }

        if (fromCard.getBalance().compareTo(requestDto.getAmount()) < 0) {
            logger.warn("Not enough balance on sender card: {}", fromCard.getId());
            throw new CardTransferException(ErrorMessagesConstants.CARD_TRANSFER_NOT_ENOUGH_BALANCE);
        }

        fromCard.setBalance(fromCard.getBalance().subtract(requestDto.getAmount()));
        toCard.setBalance(toCard.getBalance().add(requestDto.getAmount()));

        cardRepository.save(fromCard);
        cardRepository.save(toCard);

        CardTransfer transfer = CardTransfer.builder()
                .id(UUID.randomUUID())
                .fromCard(fromCard)
                .toCard(toCard)
                .amount(requestDto.getAmount())
                .createdAt(LocalDateTime.now())
                .build();

        cardTransferRepository.save(transfer);
        logger.info("Transfer successful. TransferId: {}", transfer.getId());
        return cardTransferMapper.toDto(transfer);
    }
}
