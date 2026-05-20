package ru.gnidenko.authmodule.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.authentication.LockedException;
import org.springframework.stereotype.Service;
import ru.gnidenko.authmodule.dto.KafkaMessageDto;
import ru.gnidenko.authmodule.dto.RegisterDto;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    @Value("${kafka.topic.register}")
    private String registerTopic;

    public void register(RegisterDto registerDto){
        kafkaTemplate.send(registerTopic, registerDto.email());
    }

//    @KafkaListener(
//        topics = "${kafka.topic.token}"
//    )
//    private String consumeToken(KafkaMessageDto kafkaMessageDto) {
//        if (kafkaMessageDto.result()) {
//            //todo логика генерации токена
//            System.out.println("success");
//        }
//        throw new LockedException("Incorrect code! Please try again.");
//
//    }

}
