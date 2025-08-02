package com.example.bankcards.controller.admin;

import com.example.bankcards.dto.card.CardRequestDto;
import com.example.bankcards.dto.card.CardResponseDto;
import com.example.bankcards.service.CardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CardAdminController.class)
@AutoConfigureMockMvc(addFilters = false)
class CardAdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CardService cardService;

    @Autowired
    private ObjectMapper objectMapper;

    private final String BASE_URL = "/admin/cards";

    @Test
    void createCard_shouldReturnCreatedCard() throws Exception {
        CardRequestDto request = new CardRequestDto(
                "1234567890123456",
                UUID.randomUUID(),
                LocalDate.now().plusYears(1),
                "ACTIVE",
                BigDecimal.valueOf(1000)
        );
        CardResponseDto response = new CardResponseDto(
                UUID.randomUUID(),
                request.getCardNumber(),
                request.getOwnerId(),
                request.getExpirationDate(),
                request.getStatus(),
                request.getBalance()
        );

        when(cardService.createCard(any(CardRequestDto.class))).thenReturn(response);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(response.getId().toString()))
                .andExpect(jsonPath("$.cardNumber").value(response.getCardNumber()))
                .andExpect(jsonPath("$.ownerId").value(response.getOwnerId().toString()))
                .andExpect(jsonPath("$.status").value(response.getStatus()))
                .andExpect(jsonPath("$.balance").value(response.getBalance().doubleValue()));
    }

    @Test
    void blockCard_shouldReturnOk() throws Exception {
        UUID cardId = UUID.randomUUID();

        mockMvc.perform(put(BASE_URL + "/" + cardId + "/block"))
                .andExpect(status().isOk());

        verify(cardService).blockCard(cardId);
    }

    @Test
    void activateCard_shouldReturnOk() throws Exception {
        UUID cardId = UUID.randomUUID();

        mockMvc.perform(put(BASE_URL + "/" + cardId + "/activate"))
                .andExpect(status().isOk());

        verify(cardService).activateCard(cardId);
    }

    @Test
    void deleteCard_shouldReturnNoContent() throws Exception {
        UUID cardId = UUID.randomUUID();

        mockMvc.perform(delete(BASE_URL + "/" + cardId))
                .andExpect(status().isNoContent());

        verify(cardService).deleteCard(cardId);
    }

    @Test
    void getAllCards_shouldReturnList() throws Exception {
        List<CardResponseDto> cards = List.of(
                new CardResponseDto(UUID.randomUUID(), "1234567890123456", UUID.randomUUID(), LocalDate.now().plusYears(1), "ACTIVE", BigDecimal.valueOf(1000)),
                new CardResponseDto(UUID.randomUUID(), "6543210987654321", UUID.randomUUID(), LocalDate.now().plusYears(2), "BLOCKED", BigDecimal.valueOf(500))
        );

        when(cardService.getAllCards()).thenReturn(cards);

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(cards.size()))
                .andExpect(jsonPath("$[0].cardNumber").value("1234567890123456"))
                .andExpect(jsonPath("$[1].cardNumber").value("6543210987654321"));
    }
}
