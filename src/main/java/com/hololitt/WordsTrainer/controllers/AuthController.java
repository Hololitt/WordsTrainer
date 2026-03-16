package com.hololitt.WordsTrainer.controllers;

import com.hololitt.WordsTrainer.DTO.ErrorDTO;
import com.hololitt.WordsTrainer.models.LoginForm;
import com.hololitt.WordsTrainer.models.RegistrationForm;
import com.hololitt.WordsTrainer.models.User;
import com.hololitt.WordsTrainer.services.LanguageCardService;
import com.hololitt.WordsTrainer.services.UserService;
import com.hololitt.WordsTrainer.services.UserSettingsService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@SuppressWarnings("unused")
public class AuthController {
    private final UserService userService;
    private final AuthenticationManager authManager;
    private final UserSettingsService userSettingsService;
private final LanguageCardService languageCardService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginForm loginForm, HttpServletRequest request) {
        UsernamePasswordAuthenticationToken token =
                new UsernamePasswordAuthenticationToken(loginForm.getUsername(), loginForm.getPassword());
        try {
            Authentication auth = authManager.authenticate(token);

            SecurityContextHolder.getContext().setAuthentication(auth);

            HttpSession session = request.getSession(true);
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    SecurityContextHolder.getContext());

            return ResponseEntity.ok().build();
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid credentials"));
        }
    }


    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody @Valid RegistrationForm form) {

        if (userService.isUserExists(form.getName())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErrorDTO("USERNAME_ALREADY_EXISTS"));
        }

        User user = new User(
                form.getName(),
                form.getPassword(),
                form.getEmail()
        );

        userService.saveUser(user);
        userSettingsService.setDefaultUserSettings(user.getId());

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}

