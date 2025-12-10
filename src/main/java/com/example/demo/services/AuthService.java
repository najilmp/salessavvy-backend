package com.example.demo.services;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Optional;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entities.JWTToken;
import com.example.demo.entities.Users;
import com.example.demo.repositories.JWTTokenRepository;
import com.example.demo.repositories.UsersRepository;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Service
public class AuthService {
	
	private final UsersRepository usersRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JWTTokenRepository jwtTokenRepository;
    
    private final SecretKey SIGNING_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS512);

    @Autowired
    public AuthService(UsersRepository usersRepository, JWTTokenRepository jwtTokenRepository) {
        this.usersRepository = usersRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
        this.jwtTokenRepository = jwtTokenRepository;
    }
	
	public Users authenticate(String username, String password) {
		Users user = usersRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("Invalid username"));
		
		if (!passwordEncoder.matches(password, user.getPassword())) {
			throw new RuntimeException(("Invalid password"));
		}
		return user;
	}
	
	public String generateToken(Users user) {
		String token;
		LocalDateTime now = LocalDateTime.now();
		JWTToken existingToken = jwtTokenRepository.findByUserId(user.getUser_id());
		
		if (existingToken != null && now.isBefore(existingToken.getExpires_at())) {
			token = existingToken.getToken();
		} else {
			token = generateNewToken(user);
			if (existingToken != null) {
				jwtTokenRepository.delete(existingToken);
			}
			saveToken(user, token);
		}
		return token;
 	}
	
	private String generateNewToken(Users user) {
		return Jwts.builder()
				.setSubject(user.getUsername())
				.claim("role", user.getRole().name())
				.setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + 3600000))
				.signWith(SIGNING_KEY)
				.compact();		
	}
	
	private void saveToken(Users user, String token) {
		JWTToken jwtToken = new JWTToken(user, token, LocalDateTime.now().plusHours(1));
		jwtTokenRepository.save(jwtToken);
	}
	
	public String extractUsername(String token) {
	    return Jwts.parserBuilder()
	            .setSigningKey(SIGNING_KEY)
	            .build()
	            .parseClaimsJws(token)
	            .getBody()
	            .getSubject();
	}


	public boolean validateToken(String token) {
	    try {
	        Jwts.parserBuilder()
	                .setSigningKey(SIGNING_KEY)
	                .build()
	                .parseClaimsJws(token);
	        
	        Optional<JWTToken> jwtToken = jwtTokenRepository.findByToken(token);
	        if (jwtToken.isPresent()) {
	        	return jwtToken.get().getExpires_at().isAfter(LocalDateTime.now());
	        }
 	        return false;
	    } catch (Exception e) {
	        return false;
	    }
	}
	
	@Transactional
	public void logout(Users user) {
		int userId = user.getUser_id();
		JWTToken token = jwtTokenRepository.findByUserId(userId);
		
		if (token != null) {
			System.out.println("ddddd");
			jwtTokenRepository.deleteTokensByUserId(userId);
		}
	}

}
