package com.example.bankcards.mapper;

import com.example.bankcards.dto.card.CardResponseDto;
import com.example.bankcards.entity.Card;
import org.springframework.stereotype.Component;

@Component
public class CardMapper {

    public CardResponseDto toDto(Card card) {
        return new CardResponseDto(
                card.getId(),
                maskCardNumber(card.getCardNumber()),
                card.getOwner().getId(),
                card.getExpirationDate(),
                card.getStatus().name(),
                card.getBalance()
        );
    }

    private String maskCardNumber(String cardNumber) {
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }
}
