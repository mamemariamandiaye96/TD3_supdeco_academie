package sn.supdeco.academieapi.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class NotificationInscriptionListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationInscriptionListener.class);
    private final JavaMailSender mailSender;

    public NotificationInscriptionListener(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void envoyerConfirmation(InscriptionCreeeEvent evt) {
        try {
            String dateJour = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom("scolarite@supdeco.sn");
            msg.setTo(evt.email());
            msg.setSubject("Confirmation d'inscription – " + evt.codeCours());
            msg.setText("Bonjour " + evt.nomComplet() + ",\n\n"
                    + "Nous vous confirmons votre inscription au cours "
                    + evt.codeCours() + " – " + evt.intituleCours()
                    + " enregistrée le " + dateJour + ".\n\n"
                    + "Cordialement,\nLa Scolarité – Supdeco Dakar");
            mailSender.send(msg);
            log.info("E-mail de confirmation envoyé à {} pour le cours {}", evt.email(), evt.codeCours());
        } catch (Exception e) {
            log.error("Échec d'envoi de l'e-mail de confirmation à {} : {}", evt.email(), e.getMessage());
        }
    }
}