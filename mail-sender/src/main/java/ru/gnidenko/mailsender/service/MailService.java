package ru.gnidenko.mailsender.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String from;
    @Value("${mail.subject}")
    private String subject;
    @Value("${mail.text}")
    private String text;

    @KafkaListener(
        topics = "${kafka.topic.register}",
        groupId = "${kafka.group-id}",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void listen(
        @Payload String code,
        @Header(KafkaHeaders.RECEIVED_KEY) String email) {
        System.out.println("Email: " + email + "\t Code: " + code);
        //sendMessage(email, code);
    }

    private void sendMessage(String email, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject(subject);
        message.setText(text + code);
        try {
            mailSender.send(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
