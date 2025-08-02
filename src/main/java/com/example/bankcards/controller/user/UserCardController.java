package com.example.bankcards.controller.user;

import com.example.bankcards.dto.card.CardResponseDto;
import com.example.bankcards.dto.cardTransfer.CardTransferRequestDto;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.CardTransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/user/cards")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@Tag(name = "User Cards", description = "User's bank card operations")
public class UserCardController {

    private final CardService cardService;
    private final CardTransferService cardTransferService;

    @GetMapping
    @Operation(summary = "Get user cards", description = "Search and paginate user's bank cards")
    public ResponseEntity<Page<CardResponseDto>> getUserCards(
            @RequestParam(name = "search", defaultValue = "") String search,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Principal principal) {
        String username = principal.getName();
        log.info("User '{}' requesting cards with search='{}', page={}, size={}", username, search, page, size);
        Page<CardResponseDto> cards = cardService.getCardsByUsernameAndSearch(username, search, page, size);
        log.info("Returned {} cards for user '{}'", cards.getTotalElements(), username);
        return ResponseEntity.ok(cards);
    }

    @PutMapping("/{id}/block")
    @Operation(summary = "Request card block", description = "User requests to block their bank card")
    public ResponseEntity<Void> requestBlockCard(@PathVariable("id") UUID id) {
        log.info("User requested to block card: id={}", id);
        cardService.blockCard(id);
        log.info("Card successfully blocked: id={}", id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/transfer")
    @Operation(summary = "Transfer between cards", description = "Transfers funds between user's own cards")
    public ResponseEntity<Void> transferBetweenCards(@RequestBody @Valid CardTransferRequestDto requestDto) {
        log.info("User requested card transfer from {} to {}, amount={}",
                requestDto.getFromCardId(), requestDto.getToCardId(), requestDto.getAmount());
        cardTransferService.transfer(requestDto);
        log.info("Transfer completed");
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/balance")
    @Operation(summary = "Get card balance", description = "Retrieves the balance of user's bank card")
    public ResponseEntity<BigDecimal> getCardBalance(@PathVariable("id") UUID id, Principal principal) {
        String username = principal.getName();
        log.info("User '{}' requested balance for card: {}", username, id);
        BigDecimal balance = cardService.getCardBalance(id, username);
        log.info("Balance for card {}: {}", id, balance);
        return ResponseEntity.ok(balance);
    }
}
