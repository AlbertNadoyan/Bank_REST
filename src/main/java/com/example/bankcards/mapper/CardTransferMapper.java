package com.example.bankcards.mapper;

import com.example.bankcards.dto.cardTransfer.CardTransferResponseDto;
import com.example.bankcards.entity.CardTransfer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CardTransferMapper {

    @Mapping(source = "fromCard.id", target = "fromCardId")
    @Mapping(source = "toCard.id", target = "toCardId")
    CardTransferResponseDto toDto(CardTransfer transfer);
}
