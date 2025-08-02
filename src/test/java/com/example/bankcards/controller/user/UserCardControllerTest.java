package com.example.bankcards.controller.user;

import com.example.bankcards.dto.card.CardResponseDto;
import com.example.bankcards.dto.cardTransfer.CardTransferRequestDto;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.CardTransferService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserCardController.class)
@AutoConfigureMockMvc(addFilters = false)
public class UserCardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CardService cardService;

    @MockBean
    private CardTransferService cardTransferService;

    @Autowired
    private ObjectMapper objectMapper;

    private final String BASE_URL = "/user/cards";

    @Test
    void getUserCards_shouldReturnPageOfCards() throws Exception {
        CardResponseDto dto = new CardResponseDto(
                UUID.randomUUID(), "1234-5678-9012-3456",
                UUID.randomUUID(), LocalDate.now().plusYears(1),
                "ACTIVE", BigDecimal.valueOf(1000)
        );
        Page<CardResponseDto> page = new PageImpl<>(List.of(dto));

        when(cardService.getCardsByUsernameAndSearch(eq("testuser"), eq(""), eq(0), eq(10)))
                .thenReturn(page);

        mockMvc.perform(get(BASE_URL)
                        .param("search", "")
                        .param("page", "0")
                        .param("size", "10")
                        .principal(() -> "testuser"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].cardNumber").value("1234-5678-9012-3456"));
    }

    @Test
    void requestBlockCard_shouldReturnOk() throws Exception {
        UUID cardId = UUID.randomUUID();

        mockMvc.perform(put(BASE_URL + "/" + cardId + "/block"))
                .andExpect(status().isOk());

        verify(cardService).blockCard(cardId);
    }

    @Test
    void transferBetweenCards_shouldTransferAndReturnOk() throws Exception {
        CardTransferRequestDto requestDto = new CardTransferRequestDto(
                UUID.randomUUID(), UUID.randomUUID(), BigDecimal.valueOf(500)
        );

        mockMvc.perform(post(BASE_URL + "/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk());

        verify(cardTransferService).transfer(any(CardTransferRequestDto.class));
    }

    @Test
    void getCardBalance_shouldReturnBalance() throws Exception {
        UUID cardId = UUID.randomUUID();
        BigDecimal balance = BigDecimal.valueOf(1500);

        when(cardService.getCardBalance(eq(cardId), eq("testuser"))).thenReturn(balance);

        mockMvc.perform(get(BASE_URL + "/" + cardId + "/balance")
                        .principal(() -> "testuser"))
                .andExpect(status().isOk())
                .andExpect(content().string("1500"));
    }
}
