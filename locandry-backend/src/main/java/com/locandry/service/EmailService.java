package com.locandry.service;

import com.locandry.model.Paiement;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String fromEmail;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd MMMM yyyy");
    private static final DateTimeFormatter DATE_FORMATTER_SIMPLE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Envoie un email de confirmation de paiement
     */
    public void envoyerConfirmationPaiement(Paiement paiement, byte[] pdfBytes) {
        try {
            String to = paiement.getContrat().getLocataire().getEmail();
            String sujet = "Confirmation de paiement - LOCANDRY";
            
            Context context = new Context();
            context.setVariable("locataireNom", paiement.getContrat().getLocataire().getNom());
            context.setVariable("locatairePrenom", paiement.getContrat().getLocataire().getPrenom());
            context.setVariable("logementNumero", paiement.getContrat().getLogement().getNumero());
            context.setVariable("mois", getMoisNom(paiement.getMois()));
            context.setVariable("annee", paiement.getAnnee());
            context.setVariable("montant", formatMontant(paiement.getMontant()));
            context.setVariable("datePaiement", paiement.getDatePaiement().format(DATE_FORMATTER));
            context.setVariable("modePaiement", paiement.getModePaiement().name().replace("_", " "));
            context.setVariable("reference", paiement.getReference());
            
            String htmlContent = templateEngine.process("email-paiement", context);
            
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(sujet);
            helper.setText(htmlContent, true);
            
            helper.addAttachment("recu_paiement_" + paiement.getId() + ".pdf", 
                new org.springframework.core.io.ByteArrayResource(pdfBytes));
            
            mailSender.send(message);
            
        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email", e);
        }
    }

    /**
     * Envoie un email d'alerte pour un paiement en retard
     */
    public void envoyerAlerteRetard(Paiement paiement) {
        try {
            String to = paiement.getContrat().getLocataire().getEmail();
            String sujet = "⚠️ ALERTE : Paiement de loyer en retard - LOCANDRY";
            
            Context context = new Context();
            context.setVariable("locataireNom", paiement.getContrat().getLocataire().getNom());
            context.setVariable("locatairePrenom", paiement.getContrat().getLocataire().getPrenom());
            context.setVariable("logementNumero", paiement.getContrat().getLogement().getNumero());
            context.setVariable("mois", getMoisNom(paiement.getMois()));
            context.setVariable("annee", paiement.getAnnee());
            context.setVariable("montant", formatMontant(paiement.getMontant()));
            
            // Date limite : le 10 du mois
            LocalDate dateLimite = LocalDate.of(paiement.getAnnee(), paiement.getMois(), 10);
            context.setVariable("dateLimite", dateLimite.format(DATE_FORMATTER_SIMPLE));
            
            String htmlContent = templateEngine.process("email-alerte-retard", context);
            
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(sujet);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            
        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'alerte", e);
        }
    }
    
    private String getMoisNom(int mois) {
        String[] moisNoms = {"Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
                             "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"};
        return moisNoms[mois - 1];
    }
    
    private String formatMontant(BigDecimal montant) {
        return String.format("%,.0f", montant).replace(",", " ");
    }
}