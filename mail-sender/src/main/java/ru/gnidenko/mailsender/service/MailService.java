package ru.gnidenko.mailsender.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;
    private final KafkaConsumer<String, String> consumer;
    private final ExecutorService executor;
    private final AtomicBoolean isRunning;
    @Value("${spring.mail.username}")
    private String from;
    @Value("${mail.subject}")
    private String subject;
    @Value("${mail.text}")
    private String text;


    @PostConstruct
    public void start() {
        executor.submit(() -> {
            while (isRunning.get()) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(50));
                if (!records.isEmpty()) {
                    for (ConsumerRecord<String, String> record : records) {
                        System.out.println("Email: " + record.key() + "\tCode: " + record.value());
                        //sendMessage(email, code);
                    }
                }
            }
        });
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
