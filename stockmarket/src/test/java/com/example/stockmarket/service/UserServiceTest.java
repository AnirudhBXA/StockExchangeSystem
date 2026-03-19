package com.example.stockmarket.service;

import com.example.stockmarket.dtos.CreateUserRequest;
import com.example.stockmarket.entity.Portfolio;
import com.example.stockmarket.entity.Trade;
import com.example.stockmarket.entity.User;
import com.example.stockmarket.repository.PortfolioRepository;
import com.example.stockmarket.repository.TradeRepository;
import com.example.stockmarket.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PortfolioRepository portfolioRepository;

    @Mock
    private TradeRepository tradeRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldCreateUserWithEncodedPasswordAndDefaultReservedAmount() {
        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("anirudh");
        request.setEmail("ani@gmail.com");
        request.setPassword("plainPassword");
        request.setInitialBalance(5000.0);

        when(passwordEncoder.encode("plainPassword")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.createUser(request);

        assertNotNull(result);
        assertEquals("anirudh", result.getUsername());
        assertEquals("ani@gmail.com", result.getEmail());
        assertEquals(5000.0, result.getBalance());
        assertEquals(0.0, result.getReservedAmount());
        assertEquals("encodedPassword", result.getPassword());

        verify(passwordEncoder).encode("plainPassword");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldSaveUserWithCorrectFieldsWhenCreatingUser() {
        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("john");
        request.setEmail("john@gmail.com");
        request.setPassword("secret");
        request.setInitialBalance(2500.0);

        when(passwordEncoder.encode("secret")).thenReturn("encodedSecret");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.createUser(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertEquals("john", savedUser.getUsername());
        assertEquals("john@gmail.com", savedUser.getEmail());
        assertEquals(2500.0, savedUser.getBalance());
        assertEquals(0.0, savedUser.getReservedAmount());
        assertEquals("encodedSecret", savedUser.getPassword());
    }

    @Test
    void shouldPropagateExceptionWhenPasswordEncodingFailsDuringUserCreation() {
        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("anirudh");
        request.setEmail("ani@gmail.com");
        request.setPassword("plainPassword");
        request.setInitialBalance(5000.0);

        when(passwordEncoder.encode("plainPassword"))
                .thenThrow(new RuntimeException("Password encoding failed"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.createUser(request)
        );

        assertEquals("Password encoding failed", exception.getMessage());
        verify(passwordEncoder).encode("plainPassword");
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldPropagateExceptionWhenSavingUserFailsDuringCreation() {
        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("anirudh");
        request.setEmail("ani@gmail.com");
        request.setPassword("plainPassword");
        request.setInitialBalance(5000.0);

        when(passwordEncoder.encode("plainPassword")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class)))
                .thenThrow(new RuntimeException("User save failed"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.createUser(request)
        );

        assertEquals("User save failed", exception.getMessage());
        verify(passwordEncoder).encode("plainPassword");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldReturnUserWhenUserExists() {
        User user = new User();
        user.setUserId(1L);
        user.setUsername("anirudh");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        User result = userService.getUser(1L);

        assertNotNull(result);
        assertEquals(1L, result.getUserId());
        assertEquals("anirudh", result.getUsername());
        verify(userRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenGettingUserThatDoesNotExist() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.getUser(1L)
        );

        assertEquals("User not found", exception.getMessage());
        verify(userRepository).findById(1L);
    }

    @Test
    void shouldReturnPortfolioWhenUserExists() {
        Portfolio portfolio = new Portfolio();

        User user = new User();
        user.setUserId(1L);
        user.setPortfolio(portfolio);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        Portfolio result = userService.getPortfolio(1L);

        assertNotNull(result);
        assertSame(portfolio, result);
        verify(userRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenGettingPortfolioForMissingUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.getPortfolio(1L)
        );

        assertEquals("User not found", exception.getMessage());
        verify(userRepository).findById(1L);
    }

    @Test
    void shouldReturnUserTradesWhenUsernameExists() {
        User user = new User();
        user.setUserId(1L);
        user.setUsername("anirudh");

        Trade trade1 = new Trade();
        Trade trade2 = new Trade();

        when(userRepository.findByUsername("anirudh")).thenReturn(Optional.of(user));
        when(tradeRepository.findByBuyer_UserIdOrSeller_UserId(1L, 1L))
                .thenReturn(List.of(trade1, trade2));

        List<Trade> result = userService.getUserTrades("anirudh");

        assertNotNull(result);
        assertEquals(2, result.size());
        assertSame(trade1, result.get(0));
        assertSame(trade2, result.get(1));

        verify(userRepository).findByUsername("anirudh");
        verify(tradeRepository).findByBuyer_UserIdOrSeller_UserId(1L, 1L);
    }

    @Test
    void shouldReturnEmptyTradeListWhenUserHasNoTrades() {
        User user = new User();
        user.setUserId(1L);
        user.setUsername("anirudh");

        when(userRepository.findByUsername("anirudh")).thenReturn(Optional.of(user));
        when(tradeRepository.findByBuyer_UserIdOrSeller_UserId(1L, 1L))
                .thenReturn(List.of());

        List<Trade> result = userService.getUserTrades("anirudh");

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(userRepository).findByUsername("anirudh");
        verify(tradeRepository).findByBuyer_UserIdOrSeller_UserId(1L, 1L);
    }

    @Test
    void shouldThrowExceptionWhenGettingTradesForMissingUser() {
        when(userRepository.findByUsername("anirudh")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.getUserTrades("anirudh")
        );

        assertEquals("User not found", exception.getMessage());
        verify(userRepository).findByUsername("anirudh");
        verify(tradeRepository, never()).findByBuyer_UserIdOrSeller_UserId(anyLong(), anyLong());
    }

    @Test
    void shouldAddBalanceAndReturnUpdatedUser() {
        User user = new User();
        user.setUserId(1L);
        user.setBalance(1000.0);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.addBalance(1L, 500.0);

        assertNotNull(result);
        assertEquals(1500.0, result.getBalance());

        verify(userRepository).findById(1L);
        verify(userRepository).save(user);
    }

    @Test
    void shouldSaveUpdatedUserWhenAddingBalance() {
        User user = new User();
        user.setUserId(1L);
        user.setBalance(200.0);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.addBalance(1L, 300.0);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertEquals(500.0, savedUser.getBalance());
    }

    @Test
    void shouldAllowAddingZeroBalance() {
        User user = new User();
        user.setUserId(1L);
        user.setBalance(1000.0);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.addBalance(1L, 0.0);

        assertEquals(1000.0, result.getBalance());
        verify(userRepository).findById(1L);
        verify(userRepository).save(user);
    }

    @Test
    void shouldAllowAddingNegativeBalanceAccordingToCurrentCodeBehavior() {
        User user = new User();
        user.setUserId(1L);
        user.setBalance(1000.0);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.addBalance(1L, -200.0);

        assertEquals(800.0, result.getBalance());
        verify(userRepository).findById(1L);
        verify(userRepository).save(user);
    }

    @Test
    void shouldThrowExceptionWhenAddingBalanceToMissingUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.addBalance(1L, 500.0)
        );

        assertEquals("User not found", exception.getMessage());
        verify(userRepository).findById(1L);
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldPropagateExceptionWhenSavingUpdatedUserFailsDuringAddBalance() {
        User user = new User();
        user.setUserId(1L);
        user.setBalance(1000.0);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class)))
                .thenThrow(new RuntimeException("Failed to save updated user"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.addBalance(1L, 300.0)
        );

        assertEquals("Failed to save updated user", exception.getMessage());
        assertEquals(1300.0, user.getBalance());
        verify(userRepository).findById(1L);
        verify(userRepository).save(user);
    }

    @Test
    void shouldNotInteractWithPortfolioRepositoryDirectlyInCurrentUserServiceMethods() {
        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("anirudh");
        request.setEmail("ani@gmail.com");
        request.setPassword("plainPassword");
        request.setInitialBalance(5000.0);

        when(passwordEncoder.encode("plainPassword")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.createUser(request);

        verifyNoInteractions(portfolioRepository);
    }
}