package com.example.bankcards.service;

import com.example.bankcards.dto.cardTransfer.CardTransferRequestDto;
import com.example.bankcards.dto.cardTransfer.CardTransferResponseDto;

public interface CardTransferService {

    CardTransferResponseDto transfer(CardTransferRequestDto requestDto);
}
