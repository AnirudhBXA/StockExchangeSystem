package com.example.stockmarket.configuration;

import com.example.stockmarket.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void shouldReturnUserDetailsWhenUserExists() {
        com.example.stockmarket.entity.User user = new com.example.stockmarket.entity.User();
        user.setUsername("anirudh");
        user.setPassword("encodedPassword");

        when(userRepository.findByUsername("anirudh")).thenReturn(Optional.of(user));

        UserDetails result = customUserDetailsService.loadUserByUsername("anirudh");

        assertNotNull(result);
        assertEquals("anirudh", result.getUsername());
        assertEquals("encodedPassword", result.getPassword());

        verify(userRepository).findByUsername("anirudh");
    }

    @Test
    void shouldLoadCorrectUsernameIntoUserDetails() {
        com.example.stockmarket.entity.User user = new com.example.stockmarket.entity.User();
        user.setUsername("john");
        user.setPassword("secret");

        when(userRepository.findByUsername("john")).thenReturn(Optional.of(user));

        UserDetails result = customUserDetailsService.loadUserByUsername("john");

        assertEquals("john", result.getUsername());
        verify(userRepository).findByUsername("john");
    }

    @Test
    void shouldLoadCorrectPasswordIntoUserDetails() {
        com.example.stockmarket.entity.User user = new com.example.stockmarket.entity.User();
        user.setUsername("john");
        user.setPassword("encodedSecret");

        when(userRepository.findByUsername("john")).thenReturn(Optional.of(user));

        UserDetails result = customUserDetailsService.loadUserByUsername("john");

        assertEquals("encodedSecret", result.getPassword());
        verify(userRepository).findByUsername("john");
    }

    @Test
    void shouldReturnSpringSecurityUserDetailsImplementation() {
        com.example.stockmarket.entity.User user = new com.example.stockmarket.entity.User();
        user.setUsername("anirudh");
        user.setPassword("encodedPassword");

        when(userRepository.findByUsername("anirudh")).thenReturn(Optional.of(user));

        UserDetails result = customUserDetailsService.loadUserByUsername("anirudh");

        assertInstanceOf(org.springframework.security.core.userdetails.User.class, result);
        verify(userRepository).findByUsername("anirudh");
    }

    @Test
    void shouldThrowUsernameNotFoundExceptionWhenUserDoesNotExist() {
        when(userRepository.findByUsername("missingUser")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> customUserDetailsService.loadUserByUsername("missingUser")
        );

        assertEquals("missingUser", exception.getMessage());
        verify(userRepository).findByUsername("missingUser");
    }

    @Test
    void shouldCallRepositoryWithProvidedUsername() {
        com.example.stockmarket.entity.User user = new com.example.stockmarket.entity.User();
        user.setUsername("checkUser");
        user.setPassword("password");

        when(userRepository.findByUsername("checkUser")).thenReturn(Optional.of(user));

        customUserDetailsService.loadUserByUsername("checkUser");

        verify(userRepository).findByUsername("checkUser");
    }

    @Test
    void shouldNotMakeExtraRepositoryCalls() {
        com.example.stockmarket.entity.User user = new com.example.stockmarket.entity.User();
        user.setUsername("singleCallUser");
        user.setPassword("password");

        when(userRepository.findByUsername("singleCallUser")).thenReturn(Optional.of(user));

        customUserDetailsService.loadUserByUsername("singleCallUser");

        verify(userRepository, times(1)).findByUsername("singleCallUser");
        verifyNoMoreInteractions(userRepository);
    }
}