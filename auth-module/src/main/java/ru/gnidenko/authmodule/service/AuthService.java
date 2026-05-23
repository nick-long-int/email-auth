package ru.gnidenko.authmodule.service;

import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.gnidenko.authmodule.dto.RegisterDto;
import ru.gnidenko.authmodule.dto.ResponseDto;
import ru.gnidenko.authmodule.dto.VerifyDto;
import ru.gnidenko.authmodule.exception.EmailAlreadyExistsException;
import ru.gnidenko.authmodule.exception.VerificationException;
import ru.gnidenko.authmodule.model.RegistrationEntity;
import ru.gnidenko.authmodule.repo.RegistrationRepository;
import ru.gnidenko.authmodule.util.CodeGenerator;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final KafkaProducer<String, String> kafkaProducer;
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
            ProducerRecord<String, String> record = new ProducerRecord<>(registerTopic, registerDto.email(), code);
            kafkaProducer.send(record);
            return;
        }
        throw new EmailAlreadyExistsException("Email already registered");
    }

    @Transactional
    public ResponseDto verify(VerifyDto verifyDto) {
        if (!repo.existsByEmail(verifyDto.email())) {
            throw new VerificationException("Email not registered");
        }
        RegistrationEntity entity = repo.findByEmail(verifyDto.email());
        if (entity.isVerified()) {
            throw new VerificationException("Email already verified");
        }
        if (!entity.getCode().equals(verifyDto.code())) {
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
