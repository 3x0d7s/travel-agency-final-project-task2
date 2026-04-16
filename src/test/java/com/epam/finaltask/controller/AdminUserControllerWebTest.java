package com.epam.finaltask.controller;

import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.filter.JwtAuthenticationFilter;
import com.epam.finaltask.service.jwt.JwtTokenService;
import com.epam.finaltask.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminUserController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class AdminUserControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AdminUserController controller;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private JwtTokenService jwtTokenService;

    @MockBean
    private AuthenticationProvider authenticationProvider;

    @Test
    void usersPage_ReturnsViewWithModel() throws Exception {
        UserDTO user = new UserDTO();
        user.setId(UUID.randomUUID().toString());
        user.setUsername("traveler");
        when(userService.findAll(any())).thenReturn(new PageImpl<>(List.of(user), PageRequest.of(0, 15), 1));

        Model model = new ExtendedModelMap();
        String viewName = controller.users(0, 15, null, model);

        assertEquals("admin/users", viewName);
        assertTrue(model.containsAttribute("usersPage"));
        assertTrue(model.containsAttribute("users"));
    }

    @Test
    void changeStatus_Success_RedirectsWithSuccessFlash() throws Exception {
        String userId = UUID.randomUUID().toString();
        UserDTO current = new UserDTO();
        current.setId(userId);
        when(userService.getUserById(UUID.fromString(userId))).thenReturn(current);
        when(userService.changeAccountStatus(any())).thenReturn(current);

        mockMvc.perform(post("/admin/users/" + userId + "/status")
                        .with(csrf())
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attribute("successMessageKey", "admin.user.status.updated"));
    }

    @Test
    void changeStatus_Failure_RedirectsWithErrorFlash() throws Exception {
        String userId = UUID.randomUUID().toString();
        doThrow(new IllegalArgumentException("not found"))
                .when(userService).getUserById(UUID.fromString(userId));

        mockMvc.perform(post("/admin/users/" + userId + "/status")
                        .with(csrf())
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attribute("errorMessageKey", "admin.user.status.failed"));
    }
}
