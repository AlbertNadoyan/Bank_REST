package com.example.bankcards.controller.admin;

import com.example.bankcards.dto.card.CardRequestDto;
import com.example.bankcards.dto.card.CardResponseDto;
import com.example.bankcards.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/admin/cards")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Cards Admin", description = "Bank card management for administrators")
public class CardAdminController {

    private final CardService cardService;

    @PostMapping
    @Operation(summary = "Create a card", description = "Creates a new bank card")
    public ResponseEntity<CardResponseDto> createCard(@RequestBody @Valid CardRequestDto requestDto) {
        log.info("Admin creating card for userId={} with number={}", requestDto.getOwnerId(), requestDto.getCardNumber());
        CardResponseDto response = cardService.createCard(requestDto);
        log.info("Card created successfully: cardId={}", response.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}/block")
    @Operation(summary = "Block a card", description = "Blocks the bank card by ID")
    public ResponseEntity<Void> blockCard(@PathVariable("id") UUID id) {
        log.info("Admin blocking card with id={}", id);
        cardService.blockCard(id);
        log.info("Card blocked: id={}", id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/activate")
    @Operation(summary = "Activate a card", description = "Activates the bank card by ID")
    public ResponseEntity<Void> activateCard(@PathVariable("id") UUID id) {
        log.info("Admin activating card with id={}", id);
        cardService.activateCard(id);
        log.info("Card activated: id={}", id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a card", description = "Deletes the bank card by ID")
    public ResponseEntity<Void> deleteCard(@PathVariable("id") UUID id) {
        log.info("Admin deleting card with id={}", id);
        cardService.deleteCard(id);
        log.info("Card deleted: id={}", id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "Get all cards", description = "Retrieves a list of all bank cards")
    public ResponseEntity<List<CardResponseDto>> getAllCards() {
        log.info("Admin requesting list of all cards");
        List<CardResponseDto> cards = cardService.getAllCards();
        log.info("Returned {} cards", cards.size());
        return ResponseEntity.ok(cards);
    }
}
