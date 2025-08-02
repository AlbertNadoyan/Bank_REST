package com.example.bankcards.dto.cardTransfer;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CardTransferRequestDto {

        @NotNull(message = "Source card ID is required")
        private UUID fromCardId;

        @NotNull(message = "Destination card ID is required")
        private UUID toCardId;

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be at least 0.01")
        private BigDecimal amount;
}

