package com.gabriel.marketplace.service;

import com.gabriel.marketplace.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import com.gabriel.marketplace.dto.EmailDTO.*;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender emailSender;
    private final AppMailProperties emailProperties;

    public void sendSimpleWelcomeEmail(String name, String email){
        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(emailProperties.from());
        message.setFrom(email);
        message.setText("""
                Bem-vindo,%s ao marketPlace, nosso site de produtos!!
                """.formatted(name));
        message.setSubject("Boas Vindas");

        emailSender.send(message);
    }
}
