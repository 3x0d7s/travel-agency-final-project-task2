package com.epam.finaltask.restcontroller;

import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.service.user.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UserRestControllerTest {

    @Mock
    private UserService userService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders.standaloneSetup(new UserRestController(userService)).build();
    }

    @Test
    void findAll_ReturnsUserList() throws Exception {
        UserDTO user = UserDTO.builder().id(UUID.randomUUID().toString()).username("alice").build();
        when(userService.findAll(any())).thenReturn(
                new PageImpl<>(List.of(user), PageRequest.of(0, 20), 1)
        );

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value("OK"))
                .andExpect(jsonPath("$.results[0].username").value("alice"));
    }

    @Test
    void getById_ExistingUser_ReturnsUser() throws Exception {
        UUID id = UUID.randomUUID();
        UserDTO user = UserDTO.builder().id(id.toString()).username("bob").build();
        when(userService.getUserById(id)).thenReturn(user);

        mockMvc.perform(get("/api/users/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value("OK"))
                .andExpect(jsonPath("$.results.username").value("bob"));
    }

    @Test
    void getByUsername_ExistingUser_ReturnsUser() throws Exception {
        UserDTO user = UserDTO.builder().id(UUID.randomUUID().toString()).username("carol").build();
        when(userService.getUserByUsername("carol")).thenReturn(user);

        mockMvc.perform(get("/api/users/username/carol"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results.username").value("carol"));
    }

    @Test
    void changeStatus_UpdatesAndReturnsUser() throws Exception {
        UUID id = UUID.randomUUID();
        UserDTO user = UserDTO.builder().id(id.toString()).username("dave").active(false).build();
        UserDTO updated = UserDTO.builder().id(id.toString()).username("dave").active(true).build();

        when(userService.getUserById(id)).thenReturn(user);
        when(userService.changeAccountStatus(any(UserDTO.class))).thenReturn(updated);

        mockMvc.perform(patch("/api/users/" + id + "/status").param("active", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value("OK"))
                .andExpect(jsonPath("$.results.active").value(true));
    }

    @Test
    void updateProfile_UpdatesAndReturnsUser() throws Exception {
        UserDTO updated = UserDTO.builder().username("eve").phoneNumber("+380111222333").build();
        when(userService.updateUser(eq("eve"), any(UserDTO.class))).thenReturn(updated);

        mockMvc.perform(patch("/api/users/username/eve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results.username").value("eve"));
    }
}
