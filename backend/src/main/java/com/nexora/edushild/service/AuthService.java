package com.nexora.edushild.service;

import com.nexora.edushild.dto.ApiDtos;
import com.nexora.edushild.exception.ApiException;
import com.nexora.edushild.model.LoginCode;
import com.nexora.edushild.model.Role;
import com.nexora.edushild.repository.LoginCodeRepository;
import com.nexora.edushild.repository.UserRepository;
import com.nexora.edushild.security.JwtService;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

@Service
public class AuthService {
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository users;
    private final LoginCodeRepository codes;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JavaMailSender mailSender;
    private final String mailFrom;
    private final String mailHost;

    public AuthService(
            UserRepository users,
            LoginCodeRepository codes,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String mailFrom,
            @Value("${spring.mail.host}") String mailHost) {
        this.users = users;
        this.codes = codes;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.mailSender = mailSender;
        this.mailFrom = mailFrom;
        this.mailHost = mailHost;
    }

    public ApiDtos.TokenResponse loginAdmin(ApiDtos.AdminLoginRequest request) {
        String email = normalizeEmail(request.email());
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password()));
        var user = users.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password."));
        if (user.getRole() != Role.ADMIN) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }
        return tokenFor(user);
    }

    @Transactional
    public ApiDtos.MessageResponse requestStudentCode(ApiDtos.RequestCodeRequest request) {
        String email = normalizeEmail(request.email());
        var student = users.findByEmail(email)
                .filter(user -> user.getRole() == Role.STUDENT);
        if (student.isEmpty()) {
            return new ApiDtos.MessageResponse("If the email is registered, a sign-in code will be sent.");
        }
        if (!StringUtils.hasText(mailHost) || !StringUtils.hasText(mailFrom)) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Email sign-in is not configured yet.");
        }
        Instant now = Instant.now();
        if (codes.existsByEmailAndCreatedAtAfter(email, now.minus(60, ChronoUnit.SECONDS))) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Wait a minute before requesting another code.");
        }
        codes.deleteByEmail(email);
        String code = "%06d".formatted(RANDOM.nextInt(1_000_000));
        codes.save(new LoginCode(email, passwordEncoder.encode(code), now.plus(10, ChronoUnit.MINUTES)));
        sendCode(email, code);
        return new ApiDtos.MessageResponse("If the email is registered, a sign-in code will be sent.");
    }

    @Transactional(noRollbackFor = ApiException.class)
    public ApiDtos.TokenResponse verifyStudentCode(ApiDtos.VerifyCodeRequest request) {
        String email = normalizeEmail(request.email());
        var code = codes.findTopByEmailAndConsumedFalseOrderByCreatedAtDesc(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "The code is invalid or expired."));
        if (!code.isValidAt(Instant.now())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "The code is invalid or expired.");
        }
        if (!passwordEncoder.matches(request.code(), code.getCodeHash())) {
            code.incrementAttempts();
            codes.save(code);
            throw new ApiException(HttpStatus.UNAUTHORIZED, "The code is invalid or expired.");
        }
        code.consume();
        codes.save(code);
        var user = users.findByEmail(email)
                .filter(account -> account.getRole() == Role.STUDENT)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "The code is invalid or expired."));
        return tokenFor(user);
    }

    private void sendCode(String email, String code) {
        MimeMessage message = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            helper.setFrom(mailFrom);
            helper.setTo(email);
            helper.setSubject("Your EduShild sign-in code");
            helper.setText("Your EduShild sign-in code is " + code
                    + ". It expires in 10 minutes. If you did not request this, you can ignore this email.");
            mailSender.send(message);
        } catch (jakarta.mail.MessagingException exception) {
            throw new org.springframework.mail.MailPreparationException("Could not prepare sign-in email.", exception);
        }
    }

    private ApiDtos.TokenResponse tokenFor(com.nexora.edushild.model.User user) {
        return new ApiDtos.TokenResponse(jwtService.issue(user), user.getRole().name(), user.getDisplayName());
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
