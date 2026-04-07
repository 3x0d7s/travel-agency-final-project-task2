package com.epam.finaltask.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import com.epam.finaltask.service.user.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.epam.finaltask.dto.user.CreateUserDTO;
import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.exception.CreateUserException;
import com.epam.finaltask.mapper.UserMapper;
import com.epam.finaltask.model.User;
import com.epam.finaltask.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

  @Mock
  private UserRepository userRepository;

  @Mock
  private PasswordEncoder passwordEncoder;

  @Mock
  private UserMapper userMapper;

  @InjectMocks
  private UserServiceImpl userService;

  @Test
  void getUserByUsername_UserExists_Success() {
    // Given
    String username = "existingUser";
    User user = new User();
    user.setUsername(username);

    UserDTO expectedUserDTO = new UserDTO();
    expectedUserDTO.setUsername(username);

    when(userRepository.findUserByUsername(username)).thenReturn(Optional.of(user));
    when(userMapper.toUserDTO(any(User.class))).thenReturn(expectedUserDTO);

    // When
    UserDTO result = userService.getUserByUsername(username);

    // Then
    assertNotNull(result, "The returned UserDTO should not be null");
    assertEquals(expectedUserDTO.getUsername(), result.getUsername(),
        "The username should match the expected value");

    verify(userRepository, times(1)).findUserByUsername(username);
    verify(userMapper, times(1)).toUserDTO(any(User.class));
  }

  @Test
  void changeAccountStatus_UserExist_Success() {
    // Given
    String userId = UUID.randomUUID().toString();
    UserDTO userDTO = new UserDTO();
    userDTO.setId(userId);
    userDTO.setActive(true);

    User user = new User();
    user.setId(UUID.fromString(userId));
    user.setActive(false);

    User updatedUser = new User();
    updatedUser.setId(UUID.fromString(userId));
    updatedUser.setActive(true);

    when(userRepository.findById(UUID.fromString(userId))).thenReturn(Optional.of(user));
    when(userRepository.save(any(User.class))).thenReturn(updatedUser);
    when(userMapper.toUserDTO(any(User.class))).thenReturn(userDTO);

    // When
    UserDTO resultDTO = userService.changeAccountStatus(userDTO);

    // Then
    assertNotNull(resultDTO, "The returned UserDTO should not be null");
    assertTrue(resultDTO.isActive(), "The account status should be updated to true");

    verify(userRepository, times(1)).findById(UUID.fromString(userId));
    verify(userRepository, times(1)).save(any(User.class));
  }


  @Test
  void getUserById_UserExist_Success() {
    // Given
    UUID id = UUID.randomUUID();
    User user = new User();
    user.setId(id);

    UserDTO expectedUserDTO = new UserDTO();
    expectedUserDTO.setId(id.toString());

    when(userRepository.findById(id)).thenReturn(Optional.of(user));
    when(userMapper.toUserDTO(any(User.class))).thenReturn(expectedUserDTO);

    // When
    UserDTO resultDTO = userService.getUserById(id);

    // Then
    assertNotNull(resultDTO, "The returned UserDTO should not be null");
    assertEquals(expectedUserDTO.getId(), resultDTO.getId(),
        "The user ID should match the expected value");

    verify(userRepository, times(1)).findById(id);
    verify(userMapper, times(1)).toUserDTO(any(User.class));
  }

  @Test
  void register_WeakPassword_ThrowsException() {
    CreateUserDTO dto = new CreateUserDTO();
    dto.setUsername("traveler");
    dto.setEmail("traveler@mail.com");
    dto.setPassword("weakpass");
    dto.setRepeatPassword("weakpass");

    assertThrows(CreateUserException.class, () -> userService.register(dto));
  }

  @Test
  void register_NullPayload_ThrowsException() {
    assertThrows(CreateUserException.class, () -> userService.register(null));
  }

  @Test
  void register_UsernameAlreadyExists_ThrowsException() {
    CreateUserDTO dto = new CreateUserDTO();
    dto.setUsername("traveler");
    dto.setEmail("traveler@mail.com");
    dto.setPassword("StrongPass1!");
    dto.setRepeatPassword("StrongPass1!");

    when(userRepository.existsByUsername("traveler")).thenReturn(true);

    assertThrows(CreateUserException.class, () -> userService.register(dto));
  }

  @Test
  void register_EmailAlreadyExists_ThrowsException() {
    CreateUserDTO dto = new CreateUserDTO();
    dto.setUsername("traveler");
    dto.setEmail("traveler@mail.com");
    dto.setPassword("StrongPass1!");
    dto.setRepeatPassword("StrongPass1!");

    when(userRepository.existsByUsername("traveler")).thenReturn(false);
    when(userRepository.existsByEmail("traveler@mail.com")).thenReturn(true);

    assertThrows(CreateUserException.class, () -> userService.register(dto));
  }

  @Test
  void register_InvalidEmail_ThrowsException() {
    CreateUserDTO dto = new CreateUserDTO();
    dto.setUsername("traveler");
    dto.setEmail("invalid-email");
    dto.setPassword("StrongPass1!");
    dto.setRepeatPassword("StrongPass1!");

    assertThrows(CreateUserException.class, () -> userService.register(dto));
  }

  @Test
  void register_ValidPayload_EncodesPasswordAndSavesUser() throws Exception {
    CreateUserDTO dto = new CreateUserDTO();
    dto.setUsername("traveler");
    dto.setEmail("traveler@mail.com");
    dto.setPassword("StrongPass1!");
    dto.setRepeatPassword("StrongPass1!");

    User mapped = new User();
    mapped.setUsername("traveler");
    mapped.setEmail("traveler@mail.com");

    User saved = new User();
    saved.setUsername("traveler");
    saved.setEmail("traveler@mail.com");
    saved.setPassword("encoded-value");

    UserDTO expected = new UserDTO();
    expected.setUsername("traveler");

    when(userRepository.existsByUsername("traveler")).thenReturn(false);
    when(userRepository.existsByEmail("traveler@mail.com")).thenReturn(false);
    when(userMapper.toUser(dto)).thenReturn(mapped);
    when(passwordEncoder.encode("StrongPass1!")).thenReturn("encoded-value");
    when(userRepository.save(any(User.class))).thenReturn(saved);
    when(userMapper.toUserDTO(saved)).thenReturn(expected);

    UserDTO result = userService.register(dto);

    assertNotNull(result);
    assertEquals("traveler", result.getUsername());
    verify(passwordEncoder, times(1)).encode("StrongPass1!");
    verify(userRepository, times(1)).save(any(User.class));
  }

  @Test
  void updateUser_EmptyUsername_ThrowsException() {
    UserDTO update = new UserDTO();
    assertThrows(IllegalArgumentException.class, () -> userService.updateUser(" ", update));
  }

  @Test
  void updateUser_NullPayload_ThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> userService.updateUser("traveler", null));
  }

  @Test
  void updateUser_UserNotFound_ThrowsException() {
    when(userRepository.findUserByUsername("missing")).thenReturn(Optional.empty());
    UserDTO update = new UserDTO();
    assertThrows(IllegalArgumentException.class, () -> userService.updateUser("missing", update));
  }

  @Test
  void updateUser_InvalidPhone_ThrowsException() {
    User user = new User();
    user.setUsername("traveler");
    when(userRepository.findUserByUsername("traveler")).thenReturn(Optional.of(user));

    UserDTO update = new UserDTO();
    update.setPhoneNumber("bad-phone");

    assertThrows(IllegalArgumentException.class, () -> userService.updateUser("traveler", update));
  }

  @Test
  void updateUser_NegativeBalance_ThrowsException() {
    User user = new User();
    user.setUsername("traveler");
    when(userRepository.findUserByUsername("traveler")).thenReturn(Optional.of(user));

    UserDTO update = new UserDTO();
    update.setBalance(-1.0);

    assertThrows(IllegalArgumentException.class, () -> userService.updateUser("traveler", update));
  }

  @Test
  void updateUser_ValidPayload_UpdatesPhoneAndBalance() {
    User user = new User();
    user.setUsername("traveler");
    when(userRepository.findUserByUsername("traveler")).thenReturn(Optional.of(user));
    when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
    when(userMapper.toUserDTO(any(User.class))).thenReturn(new UserDTO());

    UserDTO update = new UserDTO();
    update.setPhoneNumber("+380501112233");
    update.setBalance(123.45);

    userService.updateUser("traveler", update);

    assertEquals("+380501112233", user.getPhoneNumber());
    assertEquals(0, java.math.BigDecimal.valueOf(123.45).compareTo(user.getBalance()));
  }

  @Test
  void getUserByUsername_UserMissing_ThrowsException() {
    when(userRepository.findUserByUsername("missing")).thenReturn(Optional.empty());
    assertThrows(IllegalArgumentException.class, () -> userService.getUserByUsername("missing"));
  }

  @Test
  void getUserById_UserMissing_ThrowsException() {
    UUID id = UUID.randomUUID();
    when(userRepository.findById(id)).thenReturn(Optional.empty());
    assertThrows(IllegalArgumentException.class, () -> userService.getUserById(id));
  }

}
