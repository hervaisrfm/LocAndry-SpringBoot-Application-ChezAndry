package com.locandry.service;

import com.locandry.model.*;
import com.locandry.repository.*;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.awt.Color;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PdfGeneratorService {

    private final LocataireRepository locataireRepository;
    private final LogementRepository logementRepository;
    private final ContratRepository contratRepository;
    private final PaiementRepository paiementRepository;
    private final ChargeLocataireRepository chargeLocataireRepository;
    private final FactureJiramaRepository factureJiramaRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd MMMM yyyy");
    private static final DateTimeFormatter DATE_FORMATTER_FILE = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter DATE_FORMATTER_SIMPLE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String[] MOIS_NOMS = {"Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
                                                "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"};

    // ==================== RECU DE PAIEMENT ====================

    public byte[] genererRecuPaiement(Paiement paiement) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        
        try {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, out);
            document.open();
            
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font greenFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(0, 128, 0));
            
            // Titre
            Paragraph title = new Paragraph("LOCANDRY", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            
            Paragraph subtitle = new Paragraph("Cité Andry - Gestion Locative", normalFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            document.add(subtitle);
            
            document.add(Chunk.NEWLINE);
            document.add(new Paragraph("_____________________________________________________________________"));
            document.add(Chunk.NEWLINE);
            
            Paragraph recuTitle = new Paragraph("RECU DE PAIEMENT", boldFont);
            recuTitle.setAlignment(Element.ALIGN_CENTER);
            document.add(recuTitle);
            document.add(Chunk.NEWLINE);
            
            // Informations du reçu
            document.add(new Paragraph("N° Reçu : REC-" + paiement.getDatePaiement().format(DATE_FORMATTER_FILE) + "-" + paiement.getId(), normalFont));
            document.add(new Paragraph("Date : " + paiement.getDatePaiement().format(DATE_FORMATTER), normalFont));
            document.add(Chunk.NEWLINE);
            
            String locataireNom = paiement.getContrat().getLocataire().getNom();
            String locatairePrenom = paiement.getContrat().getLocataire().getPrenom();
            document.add(new Paragraph("Locataire : " + locatairePrenom + " " + locataireNom, normalFont));
            document.add(new Paragraph("Logement : " + paiement.getContrat().getLogement().getNumero(), normalFont));
            
            String moisNom = getMoisNom(paiement.getMois());
            document.add(new Paragraph("Paiement de loyer - " + moisNom + " " + paiement.getAnnee(), normalFont));
            document.add(new Paragraph("Montant : " + formatMontant(paiement.getMontant()) + " Ariary", boldFont));
            
            String modePaiement = paiement.getModePaiement().name().replace("_", " ");
            document.add(new Paragraph("Mode : " + modePaiement, normalFont));
            
            if (paiement.getReference() != null) {
                document.add(new Paragraph("Référence : " + paiement.getReference(), normalFont));
            }
            
            document.add(Chunk.NEWLINE);
            
            Paragraph statut = new Paragraph("Statut : / PAYÉ", greenFont);
            statut.setAlignment(Element.ALIGN_CENTER);
            document.add(statut);
            
            document.add(Chunk.NEWLINE);
            document.add(Chunk.NEWLINE);
            
            Paragraph merci = new Paragraph("Merci pour votre paiement !", normalFont);
            merci.setAlignment(Element.ALIGN_CENTER);
            document.add(merci);
            
            document.close();
            
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du PDF", e);
        }
        
        return out.toByteArray();
    }

    // ==================== EXPORT DES LISTES ====================

    public byte[] exportLocataires() {
        List<Locataire> locataires = locataireRepository.findAll();
        return generatePdf("Liste des locataires", 
            new String[]{"Nom", "Prénom", "Email", "Téléphone", "Adresse"},
            locataires.stream().map(l -> new String[]{
                l.getNom(),
                l.getPrenom(),
                l.getEmail() != null ? l.getEmail() : "-",
                l.getTelephone() != null ? l.getTelephone() : "-",
                l.getAdresse() != null ? l.getAdresse() : "-"
            }).toArray(String[][]::new));
    }

    public byte[] exportLogements() {
        List<Logement> logements = logementRepository.findAll();
        return generatePdf("Liste des logements",
            new String[]{"Numéro", "Type", "Loyer", "Capacité", "Statut"},
            logements.stream().map(l -> new String[]{
                l.getNumero(),
                l.getType().name(),
                formatMontant(l.getLoyerBase()),
                l.getCapaciteMax() + " pers.",
                l.getStatut().name().equals("En_travaux") ? "En travaux" : l.getStatut().name()
            }).toArray(String[][]::new));
    }

    public byte[] exportContrats() {
        List<Contrat> contrats = contratRepository.findAll();
        return generatePdf("Liste des contrats",
            new String[]{"Logement", "Locataire", "Début", "Fin", "Loyer", "Statut"},
            contrats.stream().map(c -> new String[]{
                c.getLogement().getNumero(),
                c.getLocataire().getPrenom() + " " + c.getLocataire().getNom(),
                c.getDateDebut().format(DATE_FORMATTER_SIMPLE),
                c.getDateFin() != null ? c.getDateFin().format(DATE_FORMATTER_SIMPLE) : "En cours",
                formatMontant(c.getMontantLoyer()),
                c.getStatut().name()
            }).toArray(String[][]::new));
    }

    public byte[] exportPaiementsParMois(int mois, int annee) {
        List<Paiement> paiements = paiementRepository.findAll().stream()
                .filter(p -> p.getMois() == mois && p.getAnnee() == annee)
                .toList();

        double totalPaye = paiements.stream()
                .filter(p -> p.getStatut().name().equals("Payé"))
                .mapToDouble(p -> p.getMontant().doubleValue()).sum();
        double totalEnRetard = paiements.stream()
                .filter(p -> p.getStatut().name().equals("En_retard"))
                .mapToDouble(p -> p.getMontant().doubleValue()).sum();
        double totalImpaye = paiements.stream()
                .filter(p -> p.getStatut().name().equals("Impayé"))
                .mapToDouble(p -> p.getMontant().doubleValue()).sum();
        double totalGeneral = totalPaye + totalEnRetard + totalImpaye;

        String titre = "Paiements - " + MOIS_NOMS[mois - 1] + " " + annee;
        String[][] data = paiements.stream().map(p -> new String[]{
                p.getContrat().getLogement().getNumero(),
                p.getContrat().getLocataire().getPrenom() + " " + p.getContrat().getLocataire().getNom(),
                formatMontant(p.getMontant()),
                p.getModePaiement() != null ? p.getModePaiement().name().replace("_", " ") : "-",
                getStatutLabel(p.getStatut().name())
        }).toArray(String[][]::new);

        return generatePdfWithTotals(titre, new String[]{"Logement", "Locataire", "Montant", "Mode", "Statut"}, 
                data, totalPaye, totalEnRetard, totalImpaye, totalGeneral);
    }

    public byte[] exportChargesParMois(int mois, int annee) {
        List<ChargeLocataire> charges = chargeLocataireRepository.findByMoisAndAnnee(mois, annee);

        double totalGeneral = charges.stream()
                .mapToDouble(c -> c.getMontantTotal() != null ? c.getMontantTotal().doubleValue() : 0)
                .sum();

        String titre = "Charges - " + MOIS_NOMS[mois - 1] + " " + annee;
        String[][] data = charges.stream().map(c -> new String[]{
                c.getContrat().getLogement().getNumero(),
                c.getContrat().getLocataire().getPrenom() + " " + c.getContrat().getLocataire().getNom(),
                formatMontant(c.getMontantEau()),
                formatMontant(c.getMontantElec()),
                formatMontant(c.getMontantTotal())
        }).toArray(String[][]::new);

        return generatePdfWithSingleTotal(titre, new String[]{"Logement", "Locataire", "Eau", "Électricité", "Total"},
                data, totalGeneral, "TOTAL GÉNÉRAL DES CHARGES");
    }

    public byte[] exportImpayes(int mois, int annee) {
        List<Paiement> impayes = paiementRepository.findImpayesByMoisAnnee(mois, annee);

        double totalImpaye = impayes.stream().mapToDouble(p -> p.getMontant().doubleValue()).sum();

        String titre = "Liste des impayés - " + MOIS_NOMS[mois - 1] + " " + annee;
        String[][] data = impayes.stream().map(p -> new String[]{
                p.getContrat().getLogement().getNumero(),
                p.getContrat().getLocataire().getPrenom() + " " + p.getContrat().getLocataire().getNom(),
                formatMontant(p.getMontant()),
                p.getMois() + "/" + p.getAnnee()
        }).toArray(String[][]::new);

        return generatePdfWithSingleTotal(titre, new String[]{"Logement", "Locataire", "Montant", "Mois/Année"},
                data, totalImpaye, "TOTAL IMPAYÉ");
    }

    // ==================== MÉTHODES PRIVÉES ====================

    private byte[] generatePdf(String title, String[] headers, String[][] data) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            Document document = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(document, out);
            document.open();

            addHeader(document, title);
            addTable(document, headers, data);
            document.close();

        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du PDF", e);
        }

        return out.toByteArray();
    }

    private byte[] generatePdfWithTotals(String title, String[] headers, String[][] data,
                                          double totalPaye, double totalEnRetard, double totalImpaye, double totalGeneral) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            Document document = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(document, out);
            document.open();

            addHeader(document, title);
            addTable(document, headers, data);

            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);

            float y = document.getPageSize().getHeight() - 80;
            document.add(new Paragraph(" ", normalFont));
            document.add(new Paragraph(" ", normalFont));

            document.add(new Paragraph("Total payé : " + formatMontant(BigDecimal.valueOf(totalPaye)), normalFont));
            document.add(new Paragraph("Total en retard : " + formatMontant(BigDecimal.valueOf(totalEnRetard)), normalFont));
            document.add(new Paragraph("Total impayé : " + formatMontant(BigDecimal.valueOf(totalImpaye)), normalFont));
            document.add(new Paragraph(" ", normalFont));
            document.add(new Paragraph("TOTAL GÉNÉRAL : " + formatMontant(BigDecimal.valueOf(totalGeneral)), boldFont));

            document.close();

        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du PDF", e);
        }

        return out.toByteArray();
    }

    private byte[] generatePdfWithSingleTotal(String title, String[] headers, String[][] data,
                                               double total, String label) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            Document document = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(document, out);
            document.open();

            addHeader(document, title);
            addTable(document, headers, data);

            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);

            document.add(new Paragraph(" ", boldFont));
            document.add(new Paragraph(label + " : " + formatMontant(BigDecimal.valueOf(total)), boldFont));

            document.close();

        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du PDF", e);
        }

        return out.toByteArray();
    }

    private void addHeader(Document document, String title) throws DocumentException {
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Font dateFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

        Paragraph titlePara = new Paragraph("LOCANDRY", titleFont);
        titlePara.setAlignment(Element.ALIGN_CENTER);
        document.add(titlePara);

        Paragraph subTitle = new Paragraph("Cité Andry - Gestion Locative", dateFont);
        subTitle.setAlignment(Element.ALIGN_CENTER);
        document.add(subTitle);

        document.add(Chunk.NEWLINE);

        Paragraph titleDoc = new Paragraph(title, titleFont);
        titleDoc.setAlignment(Element.ALIGN_CENTER);
        document.add(titleDoc);

        Paragraph datePara = new Paragraph("Généré le " + LocalDate.now().format(DATE_FORMATTER_SIMPLE), dateFont);
        datePara.setAlignment(Element.ALIGN_CENTER);
        document.add(datePara);

        document.add(Chunk.NEWLINE);
    }

    private void addTable(Document document, String[] headers, String[][] data) throws DocumentException {
        PdfPTable table = new PdfPTable(headers.length);
        table.setWidthPercentage(100);

        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
        Font dataFont = FontFactory.getFont(FontFactory.HELVETICA, 9);

        for (String header : headers) {
            table.addCell(new Phrase(header, headerFont));
        }

        for (String[] row : data) {
            for (String cell : row) {
                table.addCell(new Phrase(cell, dataFont));
            }
        }

        document.add(table);
    }

    private String getMoisNom(int mois) {
        return MOIS_NOMS[mois - 1];
    }

    private String formatMontant(BigDecimal montant) {
        if (montant == null) return "0 Ar";
        return String.format("%,.0f", montant).replace(",", " ") + " Ar";
    }

    private String getStatutLabel(String statut) {
        switch (statut) {
            case "Payé": return "Payé";
            case "En_retard": return "En retard";
            case "Impayé": return "Impayé";
            default: return statut;
        }
    }

        /**
     * Exporte les factures JIRAMA et les charges par mois
     */
    public byte[] exportFacturesEtCharges(int mois, int annee) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        
        try {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, out);
            document.open();
            
            // En-tête
            addSiteHeader(document);
            
            // Titre principal
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Paragraph mainTitle = new Paragraph("RAPPORT DES CHARGES", titleFont);
            mainTitle.setAlignment(Element.ALIGN_CENTER);
            document.add(mainTitle);
            
            Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA, 11);
            Paragraph period = new Paragraph(getMoisNom(mois) + " " + annee, subTitleFont);
            period.setAlignment(Element.ALIGN_CENTER);
            document.add(period);
            
            document.add(Chunk.NEWLINE);
            
            // Section Facture JIRAMA
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Paragraph factureTitle = new Paragraph("Facture JIRAMA", sectionFont);
            factureTitle.setAlignment(Element.ALIGN_LEFT);
            document.add(factureTitle);
            document.add(Chunk.NEWLINE);
            
            // Récupérer la facture
            FactureJirama facture = factureJiramaRepository.findByMoisAndAnnee(mois, annee)
                .orElse(null);
            
            if (facture != null) {
                PdfPTable factureTable = new PdfPTable(5);
                factureTable.setWidthPercentage(100);
                factureTable.setWidths(new float[]{1.5f, 2f, 1.5f, 1.5f, 1.5f});
                
                // En-têtes facture
                addTableHeader(factureTable, new String[]{"Période", "N° Facture", "Montant total", "Eau (1/3)", "Électricité (2/3)"});
                
                // Données facture
                BigDecimal montantEau = facture.getMontantTotal().divide(new BigDecimal(3), 2, RoundingMode.HALF_UP);
                BigDecimal montantElec = facture.getMontantTotal().multiply(new BigDecimal(2))
                    .divide(new BigDecimal(3), 2, RoundingMode.HALF_UP);
                
                addTableCell(factureTable, getMoisNom(mois) + " " + annee);
                addTableCell(factureTable, facture.getNumeroFacture());
                addTableCell(factureTable, formatMontant(facture.getMontantTotal()));
                addTableCell(factureTable, formatMontant(montantEau));
                addTableCell(factureTable, formatMontant(montantElec));
                
                document.add(factureTable);
            } else {
                Paragraph noFacture = new Paragraph("Aucune facture enregistrée pour cette période", 
                    FontFactory.getFont(FontFactory.HELVETICA, 10));
                noFacture.setAlignment(Element.ALIGN_CENTER);
                document.add(noFacture);
            }
            
            document.add(Chunk.NEWLINE);
            document.add(Chunk.NEWLINE);
            
            // Section Répartition des charges
            Paragraph chargesTitle = new Paragraph("Répartition des charges", sectionFont);
            chargesTitle.setAlignment(Element.ALIGN_LEFT);
            document.add(chargesTitle);
            document.add(Chunk.NEWLINE);
            
            // Récupérer les charges
            List<ChargeLocataire> charges = chargeLocataireRepository.findByMoisAndAnnee(mois, annee);
            
            if (!charges.isEmpty()) {
                PdfPTable chargesTable = new PdfPTable(5);
                chargesTable.setWidthPercentage(100);
                chargesTable.setWidths(new float[]{1.5f, 2f, 1.5f, 1.5f, 1.5f});
                
                // En-têtes charges
                addTableHeader(chargesTable, new String[]{"Logement", "Locataire", "Eau", "Électricité", "Total"});
                
                // Données charges
                BigDecimal totalGeneral = BigDecimal.ZERO;
                
                for (ChargeLocataire charge : charges) {
                    String locataireNom = charge.getContrat().getLocataire().getPrenom() + " " + 
                                        charge.getContrat().getLocataire().getNom();
                    
                    // Vérifier les valeurs null
                    BigDecimal montantEau = charge.getMontantEau() != null ? charge.getMontantEau() : BigDecimal.ZERO;
                    BigDecimal montantElec = charge.getMontantElec() != null ? charge.getMontantElec() : BigDecimal.ZERO;
                    BigDecimal montantTotal = charge.getMontantTotal() != null ? 
                        charge.getMontantTotal() : montantEau.add(montantElec);
                    
                    addTableCell(chargesTable, charge.getContrat().getLogement().getNumero());
                    addTableCell(chargesTable, locataireNom);
                    addTableCell(chargesTable, formatMontant(montantEau));
                    addTableCell(chargesTable, formatMontant(montantElec));
                    addTableCell(chargesTable, formatMontant(montantTotal));
                    
                    totalGeneral = totalGeneral.add(montantTotal);
                }
                
                document.add(chargesTable);
                document.add(Chunk.NEWLINE);
                
                // Total général simplifié
                Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
                Paragraph totalPara = new Paragraph("Total général : " + formatMontant(totalGeneral), boldFont);
                totalPara.setAlignment(Element.ALIGN_RIGHT);
                document.add(totalPara);
                
            } else {
                Paragraph noCharges = new Paragraph("Aucune charge générée pour cette période", 
                    FontFactory.getFont(FontFactory.HELVETICA, 10));
                noCharges.setAlignment(Element.ALIGN_CENTER);
                document.add(noCharges);
            }
            
            // Pied de page
            document.add(Chunk.NEWLINE);
            document.add(Chunk.NEWLINE);
            addSiteFooter(document);
            
            document.close();
            
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de la génération du PDF: " + e.getMessage());
        }
        
        return out.toByteArray();
    }

    private void addSiteHeader(Document document) throws DocumentException {
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
        
        Paragraph title = new Paragraph("LOCANDRY", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        
        Paragraph subtitle = new Paragraph("Cité Andry - Gestion Locative", subtitleFont);
        subtitle.setAlignment(Element.ALIGN_CENTER);
        document.add(subtitle);
        
        Paragraph date = new Paragraph("Généré le " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), subtitleFont);
        date.setAlignment(Element.ALIGN_CENTER);
        document.add(date);
        
        document.add(Chunk.NEWLINE);
        document.add(new Paragraph("_____________________________________________________________________"));
        document.add(Chunk.NEWLINE);
    }

    private void addSiteFooter(Document document) throws DocumentException {
        Font footerFont = FontFactory.getFont(FontFactory.HELVETICA, 8);
        Paragraph footer = new Paragraph("© " + LocalDate.now().getYear() + " LOCANDRY - Tous droits réservés", footerFont);
        footer.setAlignment(Element.ALIGN_CENTER);
        document.add(footer);
    }

    private void addTableHeader(PdfPTable table, String[] headers) {
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
            cell.setBackgroundColor(new Color(44, 62, 80));
            cell.setPadding(8);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }
    }

    private void addTableCell(PdfPTable table, String text) {
        Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 9);
        PdfPCell cell = new PdfPCell(new Phrase(text, cellFont));
        cell.setPadding(6);
        table.addCell(cell);
    }

    private void addTableCell(PdfPTable table, String text, int colspan) {
        Font cellFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9); // Mettre en gras
        PdfPCell cell = new PdfPCell(new Phrase(text, cellFont));
        cell.setColspan(colspan);
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(cell);
    }

    private void addTableCell(PdfPTable table, String text, boolean isBold) {
        Font font = isBold ? FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10) 
                        : FontFactory.getFont(FontFactory.HELVETICA, 9);
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(cell);
    }
}