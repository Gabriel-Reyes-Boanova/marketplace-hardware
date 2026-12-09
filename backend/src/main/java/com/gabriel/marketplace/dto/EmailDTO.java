package com.gabriel.marketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

public class EmailDTO {

    private EmailDTO() {}

    @ConfigurationProperties(prefix = "app.mail")
    @Validated
    public record AppMailProperties(
            @NotBlank String provider,          // smtp, resend, sendgrid ou log (veja mais adiante)
            @NotBlank @Email String from,       // remetente: precisa ser do SEU domínio autenticado
            @NotBlank String fromName,          // nome que aparece:
            Resend resend,
            SendGrid sendgrid
    ) {
        public record Resend(String apiKey) { }
        public record SendGrid(String apiKey) { }
    }
}
