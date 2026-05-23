package ru.gnidenko.authmodule.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.gnidenko.authmodule.dto.RegisterDto;
import ru.gnidenko.authmodule.dto.ResponseDto;
import ru.gnidenko.authmodule.dto.VerifyDto;
import ru.gnidenko.authmodule.exception.VerificationException;
import ru.gnidenko.authmodule.exception.EmailNotRegistered;
import ru.gnidenko.authmodule.model.RegistrationEntity;
import ru.gnidenko.authmodule.repo.RegistrationRepository;
import ru.gnidenko.authmodule.util.CodeGenerator;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final RegistrationRepository repo;
    private final CodeGenerator generator;
    private final JwtService jwtService;
    @Value("${kafka.topic.register}")
    private String registerTopic;

    @Transactional
    public void register(RegisterDto registerDto) {
        if (!repo.existsByEmail(registerDto.email())) {
            String code = generator.generate();
            RegistrationEntity entity = new RegistrationEntity();
            entity.setEmail(registerDto.email());
            entity.setVerified(false);
            entity.setCodeExpiresAt(Instant.now().plus(30, ChronoUnit.MINUTES));
            entity.setCode(code);
            repo.save(entity);
            kafkaTemplate.send(registerTopic, registerDto.email(), code);
            return;
        }
        //сделать свое исключение
        throw new VerificationException("Email already registered");
    }

    @Transactional
    public ResponseDto verify(VerifyDto verifyDto) {
        if (!repo.existsByEmail(verifyDto.email())) {
            //добавить свою ошибку
            throw new VerificationException("Email not registered");
        }
        RegistrationEntity entity = repo.findByEmail(verifyDto.email());
        if (entity.isVerified()) {
            throw new VerificationException("Email already verified");
        }
        if (!entity.getCode().equals(verifyDto.code())) {
            //Свои ошибки
            throw new VerificationException("Code does not match");
        }
        if (Instant.now().isAfter(entity.getCodeExpiresAt())) {
            throw new VerificationException("Code expired");
        }
        entity.setVerified(true);
        ResponseDto dto = new ResponseDto(
            jwtService.generateToken(verifyDto.email())
        );
        return dto;
    }
}
