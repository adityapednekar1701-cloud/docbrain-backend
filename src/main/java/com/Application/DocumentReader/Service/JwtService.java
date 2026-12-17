package com.Application.DocumentReader.Service;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

@Service
public class JwtService {

	@Value("${jwt.secret}")
	private String secret;

	@Value("${jwt.expiration}")
	private long expiration;

	private SecretKey signingKey;

	@PostConstruct
	public void init() {
		if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
			throw new IllegalStateException("JWT_SECRET must be set and at least 32 bytes (256 bits) long.");
		}
		this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
	}

	public String generateToken(UserDetails userDetails) {
		String role = userDetails.getAuthorities().stream().map(GrantedAuthority::getAuthority).findFirst()
				.orElse("ROLE_USER");

		return Jwts.builder().subject(userDetails.getUsername()).claim("role", role).issuedAt(new Date())
				.expiration(new Date(System.currentTimeMillis() + expiration)).signWith(signingKey).compact();
	}

	public Claims getPayload(String token) {
		return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
	}

	public String extractUsername(String token) {
		return getPayload(token).getSubject();
	}

	public boolean isTokenExpired(String token) {
		return getPayload(token).getExpiration().before(new Date());
	}

	public boolean isTokenValid(String token, UserDetails userDetails) {
		Claims claims = getPayload(token);
		String username = claims.getSubject();
		Date tokenExpiration = claims.getExpiration();
		return username != null && username.equals(userDetails.getUsername()) && tokenExpiration != null
				&& !tokenExpiration.before(new Date());
	}
}
