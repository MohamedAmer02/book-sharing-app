package com.global.auth;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.global.email.EmailService;
import com.global.email.EmailTemplateName;
import com.global.role.RoleRepository;
import com.global.security.JwtService;
import com.global.user.Token;
import com.global.user.TokenRepository;
import com.global.user.User;
import com.global.user.UserRepository;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

	private final RoleRepository roleRepository;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final TokenRepository tokenRepository;
	private final EmailService emailService;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	
	@Value("${application.mailing.frontend.activation-url}")
	private String activationUrl;
	
	public void register(RegistrationRequest request) throws MessagingException {
		var userRole = roleRepository.findByName("USER")
				.orElseThrow(() -> new RuntimeException("User role not Found"));
		var user = User.builder()
				.firstName(request.getFirstname())
				.lastName(request.getLastname())
				.email(request.getEmail())
				.password(passwordEncoder.encode(request.getPassword()))
				.accountLocked(false)
				.enable(false)
				.roles(List.of(userRole))
				.build();
		userRepository.save(user);
		sendValidationEmail(user);
	}

	private void sendValidationEmail(User user) throws MessagingException {
		var newToken = generateAndSaveActivationToken(user);
		
		emailService.sendEmail(
				user.getEmail(),
				user.fullName(),
				EmailTemplateName.ACTIVATE_ACCOUNT,
				activationUrl,
				newToken,
				"Account activation");
		
	}

	private String generateAndSaveActivationToken(User user) {
		String activationCode = generateActivationCode(6);
		var token = Token.builder()
				.token(activationCode)
				.createdAt(LocalDateTime.now())
				.expiresAt(LocalDateTime.now().plusMinutes(15))
				.user(user)
				.build();
		tokenRepository.save(token);
		return activationCode;
	}

	private String generateActivationCode(int length) {
		String characters = "0123456789";
		StringBuilder codeBuilder = new StringBuilder();
		SecureRandom random = new SecureRandom();
		for (int i = 0; i < length; i++) {
			int randomIndex = random.nextInt(characters.length());
			codeBuilder.append(characters.charAt(randomIndex));
		}
		return codeBuilder.toString();
	}

	public AuthenticationResponse authenticate(AuthenticationRequest request) {
		var auth = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(
						request.getEmail(), request.getPassword()
				)
		);
		var claims = new HashMap<String, Object>();
		var user = ((User)auth.getPrincipal());
		claims.put("fullName", user.fullName());
		var jwtToken = jwtService.generateToken(claims, user);
		return AuthenticationResponse.builder()
				.token(jwtToken)
				.build();
	}

	public void activateAccount(String token) throws MessagingException {
		Token savedToken = tokenRepository.findByToken(token)
				.orElseThrow(()-> new RuntimeException("Invalid Token"));
		if (LocalDateTime.now().isAfter(savedToken.getExpiresAt())) {
			sendValidationEmail(savedToken.getUser());
			throw new RuntimeException("Activation token is expire. A new token has been send");
		}
		var user = userRepository.findById(savedToken.getUser().getId())
				.orElseThrow(()-> new UsernameNotFoundException("User not found"));
		user.setEnable(true);
		userRepository.save(user);
		savedToken.setValidatedAt(LocalDateTime.now());
		tokenRepository.save(savedToken);
	}

}
