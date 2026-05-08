package com.epam.finaltask.service.user;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.regex.Pattern;

import com.epam.finaltask.dto.user.CreateUserDTO;
import com.epam.finaltask.dto.user.UpdateUserRoleDTO;
import com.epam.finaltask.dto.user.UserDTO;
import com.epam.finaltask.dsl.event.UserAccountStatusChangedEvent;
import com.epam.finaltask.exception.CreateUserException;
import com.epam.finaltask.mapper.UserMapper;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.VoucherStatus;
import com.epam.finaltask.repository.UserRepository;
import com.epam.finaltask.repository.VoucherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {
	private static final Pattern PASSWORD_POLICY = Pattern
			.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^\\w\\s])(?!.*\\s).{8,100}$");
	private static final Pattern EMAIL_FORMAT = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
	private static final Pattern PHONE_FORMAT = Pattern.compile("^\\+?[0-9\\-()\\s]{7,20}$");

	private final UserRepository userRepository;
	private final VoucherRepository voucherRepository;
	private final UserMapper userMapper;
	private final PasswordEncoder passwordEncoder;
	private final ApplicationEventPublisher eventPublisher;

	@Transactional
	@Override
	public UserDTO register(CreateUserDTO createUser) throws CreateUserException {
		validateCreateUserDTO(createUser);

		User user = userMapper.toUser(createUser);
		user.setPassword(passwordEncoder.encode(createUser.getPassword()));
		User savedUser = userRepository.save(user);

		return userMapper.toUserDTO(savedUser);
	}

	private void validateCreateUserDTO(CreateUserDTO createUser) throws CreateUserException {
		if (createUser == null) {
			throw new CreateUserException("User payload cannot be null.");
		}

		if (createUser.getUsername() == null || createUser.getUsername().isBlank()) {
			throw new CreateUserException("Username cannot be empty.");
		}
		if (createUser.getUsername().length() < 3 || createUser.getUsername().length() > 100) {
			throw new CreateUserException("Username length must be between 3 and 100 characters.");
		}
		if (createUser.getEmail() == null || createUser.getEmail().isBlank()) {
			throw new CreateUserException("Email cannot be empty.");
		}
		if (!EMAIL_FORMAT.matcher(createUser.getEmail()).matches()) {
			throw new CreateUserException("Email format is invalid.");
		}

		if (createUser.getPassword() == null || createUser.getRepeatPassword() == null
				|| !createUser.getPassword().equals(createUser.getRepeatPassword())) {
			throw new CreateUserException("New password doesn't match with the repeated one.");
		}
		if (!PASSWORD_POLICY.matcher(createUser.getPassword()).matches()) {
			throw new CreateUserException(
					"Password must be 8-100 chars and include upper/lower case letters, number, special character, and no spaces.");
		}

		if (userRepository.existsByUsername(createUser.getUsername())) {
			throw new CreateUserException("User with this username already exists.");
		}
		if (userRepository.existsByEmail(createUser.getEmail())) {
			throw new CreateUserException("User with this email already exists.");
		}
	}

	@Transactional
	@Override
	public UserDTO updateUser(String username, UserDTO userDTO) {
		if (username == null || username.isBlank()) {
			throw new IllegalArgumentException("Username cannot be empty.");
		}
		if (userDTO == null) {
			throw new IllegalArgumentException("User update payload cannot be null.");
		}

		User user = userRepository.findUserByUsername(username)
				.orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

		if (userDTO.getPhoneNumber() != null) {
			String phone = userDTO.getPhoneNumber().trim();
			if (!phone.isEmpty() && !PHONE_FORMAT.matcher(phone).matches()) {
				throw new IllegalArgumentException("Phone number format is invalid.");
			}
			user.setPhoneNumber(userDTO.getPhoneNumber());
		}
		if (userDTO.getBalance() != null) {
			if (userDTO.getBalance() < 0) {
				throw new IllegalArgumentException("Balance cannot be negative.");
			}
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
		boolean previousActive = user.isActive();

		boolean isBlockingAction = user.isActive() && !userDTO.isActive();
		if (isBlockingAction && hasPendingVouchers(userId)) {
			throw new IllegalStateException("User has pending vouchers and cannot be blocked.");
		}

		user.setActive(userDTO.isActive());
		User saved = userRepository.save(user);
		if (eventPublisher != null) {
			eventPublisher.publishEvent(UserAccountStatusChangedEvent.of(saved.getId(), previousActive, saved.isActive()));
		}
		return userMapper.toUserDTO(saved);
	}

	@Transactional
	@Override
	@PreAuthorize("hasRole('ADMIN')")
	public UserDTO changeAccountRole(UpdateUserRoleDTO userDTO) {
		UUID userId = UUID.fromString(userDTO.getId());
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new IllegalArgumentException("User not found by id: " + userDTO.getId()));

		user.setRole(userDTO.getRole());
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

	@Override
	public boolean hasPendingVouchers(UUID userId) {
		return voucherRepository.existsByUserIdAndStatus(userId, VoucherStatus.REGISTERED);
	}

}
