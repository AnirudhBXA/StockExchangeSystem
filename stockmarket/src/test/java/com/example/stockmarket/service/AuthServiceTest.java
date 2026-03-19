package com.example.stockmarket.service;


import com.example.stockmarket.configuration.JwtUtil;
import com.example.stockmarket.dtos.LoginRequestDto;
import com.example.stockmarket.entity.User;
import com.example.stockmarket.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
//import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldReturnJwtTokenWhenLoginIsSuccessful() {
        LoginRequestDto loginRequestDto = new LoginRequestDto();
        loginRequestDto.setUsername("anirudh");
        loginRequestDto.setPassword("password123");

        com.example.stockmarket.entity.User appUser = new com.example.stockmarket.entity.User();
        appUser.setUsername("anirudh");

        UserDetails userDetails = new org.springframework.security.core.userdetails.User("anirudh", "password123", Collections.emptyList());

        when(userRepository.findByUsername("anirudh")).thenReturn(Optional.of(appUser));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(jwtUtil.generateJwtToken(userDetails)).thenReturn("mocked-jwt-token");

        String result = authService.login(loginRequestDto);

        assertEquals("mocked-jwt-token", result);

        verify(userRepository).findByUsername("anirudh");
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(authentication).getPrincipal();
        verify(jwtUtil).generateJwtToken(userDetails);
    }

    @Test
    void shouldThrowExceptionWhenUserIsNotFound() {
        LoginRequestDto loginRequestDto = new LoginRequestDto();
        loginRequestDto.setUsername("unknownUser");
        loginRequestDto.setPassword("password123");

        when(userRepository.findByUsername("unknownUser")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> authService.login(loginRequestDto)
        );

        assertEquals("unknownUser", exception.getMessage());

        verify(userRepository).findByUsername("unknownUser");
        verify(authenticationManager, never()).authenticate(any());
        verify(jwtUtil, never()).generateJwtToken(any());
    }

    @Test
    void shouldThrowExceptionWhenPasswordIsIncorrect() {
        LoginRequestDto loginRequestDto = new LoginRequestDto();
        loginRequestDto.setUsername("anirudh");
        loginRequestDto.setPassword("wrong-password");

        com.example.stockmarket.entity.User appUser = new com.example.stockmarket.entity.User();
        appUser.setUsername("anirudh");

        when(userRepository.findByUsername("anirudh")).thenReturn(Optional.of(appUser));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        BadCredentialsException exception = assertThrows(
                BadCredentialsException.class,
                () -> authService.login(loginRequestDto)
        );

        assertEquals("Bad credentials", exception.getMessage());

        verify(userRepository).findByUsername("anirudh");
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtUtil, never()).generateJwtToken(any());
    }
}
