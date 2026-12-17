package com.Application.DocumentReader.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.Application.DocumentReader.Dto.LoginRequest;
import com.Application.DocumentReader.Dto.LoginResponse;
import com.Application.DocumentReader.Dto.RegisterUserRequest;
import com.Application.DocumentReader.Dto.UserDto;
import com.Application.DocumentReader.Model.User;
import com.Application.DocumentReader.Repo.UserRepository;
import com.Application.DocumentReader.Service.CustomUserDetail;
import com.Application.DocumentReader.Service.JwtService;
import com.Application.DocumentReader.Service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

	private final UserService userService;
	private final AuthenticationManager authenticationManager;
	private final UserRepository userRepository;
	private final JwtService jwtService;

	public AuthController(UserService userService, AuthenticationManager authenticationManager,
			UserRepository userRepository, JwtService jwtService) {
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.userRepository = userRepository;
		this.userService = userService;
	}

	@PostMapping("/login")
	public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
		String normalizedUsername = loginRequest.username().trim();

		authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(normalizedUsername, loginRequest.password()));

		User user = userRepository.findByUsername(normalizedUsername)
				.orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

		String token = jwtService.generateToken(new CustomUserDetail(user));
		LoginResponse response = new LoginResponse(token,
				new UserDto(user.getId(), user.getUsername(), user.getEmail(), user.getRole()));
		return ResponseEntity.ok(response);
	}

	@PostMapping("/register")
	public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterUserRequest registerUserRequest) {
		UserDto userDto = userService.registerUser(registerUserRequest);
		return ResponseEntity.status(HttpStatus.CREATED).body(userDto);
	}
}
