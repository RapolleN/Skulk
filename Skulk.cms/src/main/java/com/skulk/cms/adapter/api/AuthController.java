package com.skulk.cms.adapter.api;

import com.skulk.cms.adapter.security.JwtService;
import com.skulk.cms.application.dto.auth.LoginResponseDto;
import com.skulk.cms.application.dto.auth.SubscribeRegisterDto;
import com.skulk.cms.application.dto.user.UserLoginDto;
import com.skulk.cms.application.usecase.AuthUsecase;
import com.skulk.cms.application.usecase.UserUsecase;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.exceptions.AuthenticationException;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import com.skulk.cms.domain.util.enums.UserType;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AuthUsecase authUsecase;
    private final UserUsecase userUsecase;

    @PostMapping("/login")
    public ResponseEntity<?> authenticate(@RequestBody @Valid UserLoginDto loginDto) {
        try {
            UsernamePasswordAuthenticationToken authenticationToken =
                    new UsernamePasswordAuthenticationToken(loginDto.email(), loginDto.password());

            Authentication authentication = authenticationManager.authenticate(authenticationToken);

            User user = userUsecase.searchByEmail(loginDto.email());
            String token = jwtService.generateToken(user.getUrl());

            ResponseCookie jwtCookie = ResponseCookie.from("token", token)
                    .httpOnly(true)
                    .secure(false)
                    .path("/")
                    .maxAge(86400)
                    .sameSite("Lax")
                    .build();

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
                    .body(new LoginResponseDto(token, "Login realizado com sucesso!"));
        } catch (AuthenticationException | EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("E-mail ou senha incorretos.");
        }
    }

    @PostMapping("/loginadm")
    public ResponseEntity<?> loginadm(@RequestBody @Valid UserLoginDto loginDto) {
        try {
            UsernamePasswordAuthenticationToken authenticationToken =
                    new UsernamePasswordAuthenticationToken(loginDto.email(), loginDto.password());

            Authentication authentication = authenticationManager.authenticate(authenticationToken);

            User user = userUsecase.searchAdminByEmailHash(loginDto.email());

            if (user.getUserType() != UserType.ADMIN) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Acesso negado: O usuário não possui privilégios de administrador.");
            }

            String token = jwtService.generateToken(user.getUrl());

            ResponseCookie jwtCookie = ResponseCookie.from("token", token)
                    .httpOnly(true)
                    .secure(false)
                    .path("/")
                    .maxAge(86400)
                    .sameSite("Lax")
                    .build();

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
                    .body(new LoginResponseDto(token, "Login de administrador realizado com sucesso!"));

        } catch (AuthenticationException | EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("E-mail ou senha incorretos.");
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        ResponseCookie cleanCookie = ResponseCookie.from("token", "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cleanCookie.toString())
                .body(Collections.singletonMap("message", "Saida registrada com sucesso!"));
    }

    @PostMapping("/subscribe")
    public ResponseEntity<User> subscribe(@Valid @RequestBody SubscribeRegisterDto registerDto) {
        User registeredUser = authUsecase.subscribe(registerDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(registeredUser);
    }
}