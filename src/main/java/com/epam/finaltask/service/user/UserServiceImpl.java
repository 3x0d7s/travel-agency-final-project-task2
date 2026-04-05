package com.epam.finaltask.service.user;

import java.math.BigDecimal;
import java.util.UUID;

import com.epam.finaltask.dto.user.CreateUserDTO;
import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.exception.CreateUserException;
import com.epam.finaltask.mapper.UserMapper;
import com.epam.finaltask.model.User;
import com.epam.finaltask.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {
	private final UserRepository userRepository;
	private final UserMapper userMapper;
	private final PasswordEncoder passwordEncoder;

	@Transactional
	@Override
	public UserDTO register(CreateUserDTO createUser) throws CreateUserException {
		if (createUser == null) {
			throw new CreateUserException("User payload cannot be null.");
		}

		if (createUser.getUsername() == null || createUser.getUsername().isBlank()) {
			throw new CreateUserException("Username cannot be empty.");
		}

		if (createUser.getPassword() == null || createUser.getRepeatPassword() == null
				|| !createUser.getPassword().equals(createUser.getRepeatPassword())) {
			throw new CreateUserException("New password doesn't match with the repeated one.");
		}

		if (userRepository.existsByUsername(createUser.getUsername())) {
			throw new CreateUserException("User with this username already exists.");
		}
		if (userRepository.existsByEmail(createUser.getEmail())) {
			throw new CreateUserException("User with this email already exists.");
		}

		User user = userMapper.toUser(createUser);
		user.setPassword(passwordEncoder.encode(createUser.getPassword()));
		User savedUser = userRepository.save(user);

		return userMapper.toUserDTO(savedUser);
	}

	@Transactional
	@Override
	public UserDTO updateUser(String username, UserDTO userDTO) {
		User user = userRepository.findUserByUsername(username)
				.orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

		if (userDTO.getPhoneNumber() != null) {
			user.setPhoneNumber(userDTO.getPhoneNumber());
		}
		if (userDTO.getBalance() != null) {
			user.setBalance(BigDecimal.valueOf(userDTO.getBalance()));
		}

		User updated = userRepository.save(user);
		return userMapper.toUserDTO(updated);
	}

	@Override
	public UserDTO getUserByUsername(String username) {
		User user = userRepository.findUserByUsername(username)
				.orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

		return userMapper.toUserDTO(user);
	}

	@Transactional
	@Override
	@PreAuthorize("hasRole('ADMIN')")
	public UserDTO changeAccountStatus(UserDTO userDTO) {
		UUID userId = UUID.fromString(userDTO.getId());
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new IllegalArgumentException("User not found by id: " + userDTO.getId()));

		user.setActive(userDTO.isActive());
		User saved = userRepository.save(user);
		return userMapper.toUserDTO(saved);
	}

	@Override
	public UserDTO getUserById(UUID id) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("User not found by id: " + id));

		return userMapper.toUserDTO(user);
	}

	@Override
	@PreAuthorize("hasRole('ADMIN')")
	public Page<UserDTO> findAll(Pageable pageable) {
		return userRepository.findAll(pageable)
				.map(userMapper::toUserDTO);
	}

}
