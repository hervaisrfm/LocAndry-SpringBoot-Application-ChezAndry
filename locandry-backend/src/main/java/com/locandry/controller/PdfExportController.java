package com.locandry.controller;

import com.locandry.service.PdfGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/export")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PdfExportController {

    private final PdfGeneratorService pdfGeneratorService;

    @GetMapping("/locataires")
    public ResponseEntity<byte[]> exportLocataires() {
        byte[] pdf = pdfGeneratorService.exportLocataires();
        return buildPdfResponse(pdf, "locataires.pdf");
    }

    @GetMapping("/logements")
    public ResponseEntity<byte[]> exportLogements() {
        byte[] pdf = pdfGeneratorService.exportLogements();
        return buildPdfResponse(pdf, "logements.pdf");
    }

    @GetMapping("/contrats")
    public ResponseEntity<byte[]> exportContrats() {
        byte[] pdf = pdfGeneratorService.exportContrats();
        return buildPdfResponse(pdf, "contrats.pdf");
    }

    @GetMapping("/paiements")
    public ResponseEntity<byte[]> exportPaiementsParMois(
            @RequestParam int mois,
            @RequestParam int annee) {
        byte[] pdf = pdfGeneratorService.exportPaiementsParMois(mois, annee);
        return buildPdfResponse(pdf, "paiements_" + mois + "_" + annee + ".pdf");
    }

    @GetMapping("/charges")
    public ResponseEntity<byte[]> exportChargesParMois(
            @RequestParam int mois,
            @RequestParam int annee) {
        byte[] pdf = pdfGeneratorService.exportChargesParMois(mois, annee);
        return buildPdfResponse(pdf, "charges_" + mois + "_" + annee + ".pdf");
    }

    @GetMapping("/impayes")
    public ResponseEntity<byte[]> exportImpayes(
            @RequestParam int mois,
            @RequestParam int annee) {
        byte[] pdf = pdfGeneratorService.exportImpayes(mois, annee);
        return buildPdfResponse(pdf, "impayes_" + mois + "_" + annee + ".pdf");
    }

    private ResponseEntity<byte[]> buildPdfResponse(byte[] pdf, String filename) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", filename);
        headers.setContentLength(pdf.length);
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    @GetMapping("/factures-charges")
    public ResponseEntity<byte[]> exportFacturesEtCharges(
            @RequestParam int mois,
            @RequestParam int annee) {
        byte[] pdf = pdfGeneratorService.exportFacturesEtCharges(mois, annee);
        String filename = "rapport_charges_" + mois + "_" + annee + ".pdf";
        return buildPdfResponse(pdf, filename);
    }
}