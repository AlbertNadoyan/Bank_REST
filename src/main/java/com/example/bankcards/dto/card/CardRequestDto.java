package com.example.bankcards.dto.card;

import jakarta.validation.constraints.*;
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
public class CardRequestDto{

        @NotBlank(message = "Card number is required")
        @Pattern(regexp = "\\d{16}", message = "Card number must be 16 digits")
        String cardNumber;

        @NotNull(message = "Owner Id is required")
        UUID ownerId;

        @NotNull(message = "Expiration date is required")
        @Future(message = "Expiration date must be in the future")
        LocalDate expirationDate;

        @NotNull(message = "Card status is required")
        String status;

        @NotNull(message = "Balance is required")
        @DecimalMin(value = "0.0", message = "Balance cannot be negative")
        BigDecimal balance;
}
