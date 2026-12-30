package com.Franco_Triboulard.Fabricio_Armagno.tramos.mail;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.MediaType;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;

/** Manda mails con la API de Resend (https://resend.com/docs/api-reference/emails/send-email). */
@Slf4j
@Service
@EnableConfigurationProperties(MailProperties.class)
public class MailService {

    private final MailProperties properties;
    private final RestClient resend;

    public MailService(MailProperties properties) {
        this.properties = properties;

        // Con tiempos cortos: el ADMIN está esperando la respuesta mientras se manda el mail.
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build());
        requestFactory.setReadTimeout(Duration.ofSeconds(5));
        this.resend = RestClient.builder()
                .baseUrl(properties.resendUrl())
                // Con buffer se manda Content-Length; sin él, el body sale en partes (chunked).
                .requestFactory(new BufferingClientHttpRequestFactory(requestFactory))
                .build();

        if (!properties.configurado()) {
            log.warn("Falta la variable de entorno RESEND_API_KEY: no se van a mandar mails");
        }
    }

    /**
     * Nunca lanza una excepción: cuando se llama, los datos ya están guardados y el ADMIN puede reenviar.
     * No se loguea el contenido porque puede llevar un link de activación.
     */
    public void enviar(String destinatario, String asunto, String html) {
        if (!properties.configurado()) {
            log.warn("Mail \"{}\" sin mandar: falta RESEND_API_KEY", asunto);
            return;
        }
        try {
            resend.post()
                    .uri("/emails")
                    .headers(headers -> headers.setBearerAuth(properties.resendApiKey()))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new MailResend(properties.remitente(), List.of(destinatario), asunto, html))
                    .retrieve()
                    .toBodilessEntity();
            log.info("Mail \"{}\" entregado a Resend", asunto);
        } catch (RestClientResponseException e) {
            log.error("Resend rechazó el mail \"{}\": {} {}", asunto, e.getStatusCode(), e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            log.error("No se pudo conectar con Resend para mandar \"{}\": {}", asunto, e.getMessage());
        } catch (RuntimeException e) {
            // Solo el tipo: el mensaje de un header inválido incluiría la API key.
            log.error("Error al mandar el mail \"{}\": {}", asunto, e.getClass().getSimpleName());
        }
    }

    private record MailResend(String from, List<String> to, String subject, String html) {
    }
}
