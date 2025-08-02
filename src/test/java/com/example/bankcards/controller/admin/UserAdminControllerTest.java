package com.example.bankcards.controller.admin;

import com.example.bankcards.dto.user.UserRequestDto;
import com.example.bankcards.dto.user.UserResponseDto;
import com.example.bankcards.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserAdminController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserAdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private final String BASE_URL = "/admin/users";

    @Test
    void createUser_shouldReturnCreatedUser() throws Exception {
        UserRequestDto request = new UserRequestDto("testuser", "password123", true, List.of("USER"));
        UserResponseDto response = new UserResponseDto(UUID.randomUUID(), request.getUsername(), request.isEnabled(), request.getRole());

        when(userService.createUser(any(UserRequestDto.class))).thenReturn(response);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(response.getId().toString()))
                .andExpect(jsonPath("$.username").value(response.getUsername()))
                .andExpect(jsonPath("$.enabled").value(response.isEnabled()))
                .andExpect(jsonPath("$.role[0]").value("USER"));
    }

    @Test
    void getAllUsers_shouldReturnListOfUsers() throws Exception {
        List<UserResponseDto> users = List.of(
                new UserResponseDto(UUID.randomUUID(), "user1", true, List.of("USER")),
                new UserResponseDto(UUID.randomUUID(), "user2", false, List.of("ADMIN"))
        );

        when(userService.getAllUsers()).thenReturn(users);

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(users.size()))
                .andExpect(jsonPath("$[0].username").value("user1"))
                .andExpect(jsonPath("$[1].role[0]").value("ADMIN"));
    }

    @Test
    void getUserById_shouldReturnUser() throws Exception {
        UUID id = UUID.randomUUID();
        UserResponseDto user = new UserResponseDto(id, "user1", true, List.of("USER"));

        when(userService.getUserById(id)).thenReturn(user);

        mockMvc.perform(get(BASE_URL + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.username").value("user1"));
    }

    @Test
    void updateUser_shouldReturnUpdatedUser() throws Exception {
        UUID id = UUID.randomUUID();
        UserRequestDto request = new UserRequestDto("updatedUser", "newpassword", false, List.of("ADMIN"));
        UserResponseDto response = new UserResponseDto(id, "updatedUser", false, List.of("ADMIN"));

        when(userService.updateUser(eq(id), any(UserRequestDto.class))).thenReturn(response);

        mockMvc.perform(put(BASE_URL + "/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.username").value("updatedUser"))
                .andExpect(jsonPath("$.enabled").value(false))
                .andExpect(jsonPath("$.role[0]").value("ADMIN"));
    }

    @Test
    void deleteUser_shouldReturnNoContent() throws Exception {
        UUID id = UUID.randomUUID();

        doNothing().when(userService).deleteUserById(id);

        mockMvc.perform(delete(BASE_URL + "/" + id))
                .andExpect(status().isNoContent());
    }
}
