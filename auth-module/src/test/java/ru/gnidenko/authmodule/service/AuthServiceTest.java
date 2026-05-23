package ru.gnidenko.authmodule.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import ru.gnidenko.authmodule.dto.RegisterDto;
import ru.gnidenko.authmodule.dto.VerifyDto;
import ru.gnidenko.authmodule.exception.EmailAlreadyExistsException;
import ru.gnidenko.authmodule.exception.VerificationException;
import ru.gnidenko.authmodule.model.RegistrationEntity;
import ru.gnidenko.authmodule.repo.RegistrationRepository;
import ru.gnidenko.authmodule.util.CodeGenerator;

import java.lang.reflect.Field;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock
    RegistrationRepository registrationRepository;

    @Mock
    KafkaTemplate<String, String> kafkaTemplate;

    @Mock
    CodeGenerator codeGenerator;

    @Mock
    JwtService jwtService;

    @InjectMocks
    AuthService authService;

    @BeforeEach
    void setUp() throws NoSuchFieldException, IllegalAccessException {
        Field field = authService.getClass().getDeclaredField("registerTopic");
        field.setAccessible(true);
        field.set(authService, "register-topic");
    }

    @Test
    void testRegisterSuccess() {
        RegisterDto registerDto = new RegisterDto("test@mail.ru");

        when(registrationRepository.existsByEmail(eq("test@mail.ru"))).thenReturn(false);

        RegistrationEntity savedEntity = new RegistrationEntity();
        when(registrationRepository.save(any(RegistrationEntity.class))).thenReturn(savedEntity);

        when(kafkaTemplate.send(eq("register-topic"), eq("test@mail.ru"), eq("123456")))
            .thenReturn(CompletableFuture.completedFuture(null));

        when(codeGenerator.generate()).thenReturn("123456");

        authService.register(registerDto);

        verify(registrationRepository, times(1)).existsByEmail("test@mail.ru");
        verify(registrationRepository, times(1)).save(any(RegistrationEntity.class));
        verify(kafkaTemplate, times(1)).send(eq("register-topic"), eq("test@mail.ru"), eq("123456"));
    }

    @Test
    void testRegisterFailure() {
        RegisterDto registerDto = new RegisterDto("test@mail.ru");

        when(registrationRepository.existsByEmail(eq("test@mail.ru"))).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> authService.register(registerDto));
        verify(registrationRepository, times(1)).existsByEmail(eq("test@mail.ru"));
    }

    @Test
    void testVerifySuccess() {
        VerifyDto verifyDto = new VerifyDto("test@mail.ru", "123456");

        RegistrationEntity savedEntity = new RegistrationEntity();
        savedEntity.setEmail("test@mail.ru");
        savedEntity.setVerified(false);
        savedEntity.setCode("123456");
        savedEntity.setCodeExpiresAt(Instant.now().plus(30, ChronoUnit.MINUTES));

        when(registrationRepository.existsByEmail(eq("test@mail.ru"))).thenReturn(true);
        when(registrationRepository.findByEmail(eq("test@mail.ru"))).thenReturn(savedEntity);
        when(jwtService.generateToken(any())).thenReturn("token");

        assertEquals("token", authService.verify(verifyDto).token());
    }

    @Test
    void testVerifyWithNotExistingEmail() {
        VerifyDto verifyDto = new VerifyDto("test@mail.ru", "123456");

        when(registrationRepository.existsByEmail(eq("test@mail.ru"))).thenReturn(false);

        assertThrows(VerificationException.class, () -> authService.verify(verifyDto));
    }

    @Test
    void testVerifyWhereEntityIsVerified() {
        VerifyDto verifyDto = new VerifyDto("test@mail.ru", "123456");
        RegistrationEntity entity = new RegistrationEntity();
        entity.setEmail("test@mail.ru");
        entity.setVerified(true);

        when(registrationRepository.existsByEmail(eq("test@mail.ru"))).thenReturn(true);
        when(registrationRepository.findByEmail(eq("test@mail.ru"))).thenReturn(entity);

        assertThrows(VerificationException.class, () -> authService.verify(verifyDto));
    }

    @Test
    void testVerifyWithIncorrectCode() {
        VerifyDto verifyDto = new VerifyDto("test@mail.ru", "123456");
        RegistrationEntity entity = new RegistrationEntity();
        entity.setEmail("test@mail.ru");
        entity.setVerified(true);
        entity.setCode("123123");

        when(registrationRepository.existsByEmail(eq("test@mail.ru"))).thenReturn(true);
        when(registrationRepository.findByEmail(eq("test@mail.ru"))).thenReturn(entity);

        assertThrows(VerificationException.class, () -> authService.verify(verifyDto));
    }

    @Test
    void testVerifyWhenCodeIsExpired() {
        VerifyDto verifyDto = new VerifyDto("test@mail.ru", "123456");
        RegistrationEntity entity = new RegistrationEntity();
        entity.setEmail("test@mail.ru");
        entity.setVerified(true);
        entity.setCode("123123");
        entity.setCodeExpiresAt(Instant.now().minus(30, ChronoUnit.MINUTES));

        when(registrationRepository.existsByEmail(eq("test@mail.ru"))).thenReturn(true);
        when(registrationRepository.findByEmail(eq("test@mail.ru"))).thenReturn(entity);

        assertThrows(VerificationException.class, () -> authService.verify(verifyDto));
    }

}