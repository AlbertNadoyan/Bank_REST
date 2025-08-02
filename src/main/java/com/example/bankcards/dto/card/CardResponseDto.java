package com.example.bankcards.dto.card;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CardResponseDto {

    private UUID id;
    private String cardNumber;
    private UUID ownerId;
    private LocalDate expirationDate;
    private String status;
    private BigDecimal balance;
}
