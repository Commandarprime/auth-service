package com.banking.auth.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.banking.auth.entity.User;
import com.banking.auth.repository.UserRepository;
import com.banking.auth.util.JwtUtil;



	@Service 
	public class AuthService {
		
		
		@Autowired
		private UserRepository userRepository;
		
		@Autowired
		private JwtUtil jwtUtil;
		
		@Autowired
		private PasswordEncoder passwordEncoder;
		
		public String register(String email, String password, String fullName) {
			
			if(userRepository.findByEmail(email).isPresent()) {
				throw new RuntimeException("Email already registered");
				
			}
			User user = new User();
			user.setEmail(email);
			user.setFullName(fullName);
			
			user.setPassword(passwordEncoder.encode(password));
			
			userRepository.save(user);
			
			return jwtUtil.generateToken(email);
			
		}
		
		public String login(String email, String password) {
			
			User user = userRepository.findByEmail(email)
					.orElseThrow(()-> new RuntimeException("User not found"));
			
			if(!passwordEncoder.matches(password, user.getPassword())) {
				throw new RuntimeException("Wrong Password");
			}
			
			return jwtUtil.generateToken(email);
			
	}
}
