package com.Franco_Triboulard.Fabricio_Armagno.tramos.mail;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuración del envío de mails (prefijo "tramos.mail" en application.properties).
 * La API key sale siempre de una variable de entorno. Sin ella la app arranca igual, pero no manda mails.
 */
@ConfigurationProperties(prefix = "tramos.mail")
public record MailProperties(
        String resendUrl,
        String resendApiKey,
        String remitente,
        String frontUrl
) {
    public MailProperties {
        resendApiKey = resendApiKey == null ? "" : resendApiKey.trim();
        frontUrl = frontUrl.replaceAll("/+$", "");
    }

    public boolean configurado() {
        return !resendApiKey.isEmpty();
    }

    /** Sin la API key, para que no termine en un log. */
    @Override
    public String toString() {
        return "MailProperties[remitente=" + remitente + ", frontUrl=" + frontUrl + ", configurado=" + configurado() + "]";
    }
}
