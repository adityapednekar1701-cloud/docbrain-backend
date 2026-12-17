package com.Application.DocumentReader.Service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Application.DocumentReader.Dto.RegisterUserRequest;
import com.Application.DocumentReader.Dto.UserDto;
import com.Application.DocumentReader.Model.Role;
import com.Application.DocumentReader.Model.User;
import com.Application.DocumentReader.Repo.UserRepository;

@Service
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.passwordEncoder = passwordEncoder;
		this.userRepository = userRepository;
	}

	@Transactional
	public UserDto registerUser(RegisterUserRequest registerUserRequest) {
		String normalizedUsername = registerUserRequest.username().trim();
		String normalizedEmail = registerUserRequest.email().trim().toLowerCase();

		if (userRepository.existsByUsername(normalizedUsername)) {
			throw new IllegalArgumentException("Username already exists");
		}
		if (userRepository.existsByEmail(normalizedEmail)) {
			throw new IllegalArgumentException("Email is already registered");
		}

		User user = new User();
		user.setUsername(normalizedUsername);
		user.setEmail(normalizedEmail);
		user.setPassword(passwordEncoder.encode(registerUserRequest.password()));
		user.setRole(Role.USER);

		User savedUser = userRepository.save(user);
		return new UserDto(savedUser.getId(), savedUser.getUsername(), savedUser.getEmail(), savedUser.getRole());
	}
}
