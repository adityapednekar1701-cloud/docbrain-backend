package com.Application.DocumentReader.Service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.Application.DocumentReader.Model.User;
import com.Application.DocumentReader.Repo.UserRepository;

import java.util.Optional;

@Service
public class CustomUserDetailService implements UserDetailsService {

	private final UserRepository userRepository;

	public CustomUserDetailService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

//        This must be the own implementation

		Optional<User> user = userRepository.findByUsername(username);
		return new CustomUserDetail(
				user.orElseThrow(() -> new UsernameNotFoundException("Invalid username or password")));

	}
}
