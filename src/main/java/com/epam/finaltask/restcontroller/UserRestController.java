package com.epam.finaltask.restcontroller;

import com.epam.finaltask.dto.api.ApiResponse;
import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.service.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserRestController {
    private final UserService userService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserDTO>>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(
                Math.max(0, page),
                Math.min(Math.max(1, size), 100),
                Sort.by(Sort.Order.asc("username"))
        );
        Page<UserDTO> users = userService.findAll(pageable);
        return ResponseEntity.ok(
                ApiResponse.of(HttpStatus.OK, "Users fetched successfully", users.getContent())
        );
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserDTO>> getById(@PathVariable UUID userId) {
        UserDTO user = userService.getUserById(userId);
        return ResponseEntity.ok(
                ApiResponse.of(HttpStatus.OK, "User fetched successfully", user)
        );
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<ApiResponse<UserDTO>> getByUsername(@PathVariable String username) {
        UserDTO user = userService.getUserByUsername(username);
        return ResponseEntity.ok(
                ApiResponse.of(HttpStatus.OK, "User fetched successfully", user)
        );
    }

    @PatchMapping("/{userId}/status")
    public ResponseEntity<ApiResponse<UserDTO>> changeStatus(
            @PathVariable UUID userId,
            @RequestParam boolean active
    ) {
        UserDTO user = userService.getUserById(userId);
        user.setActive(active);
        UserDTO updated = userService.changeAccountStatus(user);
        return ResponseEntity.ok(
                ApiResponse.of(HttpStatus.OK, "User status changed successfully", updated)
        );
    }

    @PatchMapping("/username/{username}")
    public ResponseEntity<ApiResponse<UserDTO>> updateProfile(
            @PathVariable String username,
            @RequestBody UserDTO userDTO
    ) {
        UserDTO updated = userService.updateUser(username, userDTO);
        return ResponseEntity.ok(
                ApiResponse.of(HttpStatus.OK, "User updated successfully", updated)
        );
    }
}
