package com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.activacion.TokenActivacion;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.mail.MailProperties;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.mail.MailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.util.HtmlUtils;

/** Arma y manda el mail de una invitación. Escucha los avisos que publica InvitacionService. */
@Component
@RequiredArgsConstructor
public class AvisoInvitacionListener {

    private final MailService mailService;
    private final MailProperties mailProperties;

    /** Después del commit: si el alta se revierte, no sale ningún mail. */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void enviar(AvisoInvitacionEvent aviso) {
        String taller = aviso.tallerNombre().replaceAll("\\s+", " ");
        String asunto = taller + " te invitó a Tramos";

        if (aviso.tokenActivacion() != null) {
            mailService.enviar(aviso.email(), asunto, html(aviso.nombre(), taller,
                    "Para ver la invitación, primero elegí tu contraseña.",
                    "Crear mi contraseña",
                    mailProperties.frontUrl() + "/activar?token=" + aviso.tokenActivacion(),
                    "El link vence en " + TokenActivacion.VIGENCIA.toDays() + " días y se puede usar una sola vez. "));
        } else {
            mailService.enviar(aviso.email(), asunto, html(aviso.nombre(), taller,
                    "Iniciá sesión para aceptarla o rechazarla.",
                    "Ver la invitación",
                    mailProperties.frontUrl() + "/login",
                    ""));
        }
    }

    /** nombre y taller los escribe una persona: se escapan para que no puedan meter HTML en el mail. */
    private static String html(String nombre, String taller, String texto, String boton, String link, String aclaracion) {
        return """
                <div style="font-family:Arial,sans-serif;font-size:16px;line-height:1.5;color:#222;max-width:480px;margin:0 auto;padding:24px">
                  <p>Hola %s:</p>
                  <p><strong>%s</strong> te invitó a Tramo para que sigas el estado de tus siniestros. %s</p>
                  <p style="margin:28px 0">
                    <a href="%s" style="background:#1d4ed8;color:#fff;padding:12px 20px;border-radius:6px;text-decoration:none">%s</a>
                  </p>
                  <p style="font-size:13px;color:#666">%sSi no esperabas este mail, podés ignorarlo.</p>
                </div>
                """.formatted(HtmlUtils.htmlEscape(nombre, "UTF-8"), HtmlUtils.htmlEscape(taller, "UTF-8"), texto, link, boton, aclaracion);
    }
}
