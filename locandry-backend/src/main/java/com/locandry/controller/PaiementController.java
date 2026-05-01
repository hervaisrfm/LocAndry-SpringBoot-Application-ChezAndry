package com.locandry.controller;

import com.locandry.dto.PaiementDTO;
import com.locandry.exception.ResourceNotFoundException;
import com.locandry.model.Paiement;
import com.locandry.service.PaiementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.locandry.service.PdfGeneratorService;
import com.locandry.repository.PaiementRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.List;

@RestController
@RequestMapping("/api/paiements")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PaiementController {

    private final PaiementService paiementService;
    private final PdfGeneratorService pdfGeneratorService;
    private final PaiementRepository paiementRepository;

    /**
     * GET /api/paiements - Récupère tous les paiements
     */
    @GetMapping
    public ResponseEntity<List<PaiementDTO>> getAllPaiements() {
        List<PaiementDTO> paiements = paiementService.findAll();
        return ResponseEntity.ok(paiements);
    }

    /**
     * GET /api/paiements/{id} - Récupère un paiement par son ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<PaiementDTO> getPaiementById(@PathVariable Long id) {
        PaiementDTO paiement = paiementService.findById(id);
        return ResponseEntity.ok(paiement);
    }

    /**
     * GET /api/paiements/contrat/{contratId} - Récupère tous les paiements d'un contrat
     */
    @GetMapping("/contrat/{contratId}")
    public ResponseEntity<List<PaiementDTO>> getPaiementsByContrat(@PathVariable Long contratId) {
        List<PaiementDTO> paiements = paiementService.findByContrat(contratId);
        return ResponseEntity.ok(paiements);
    }

    /**
     * GET /api/paiements/impayes - Récupère tous les paiements impayés du mois courant
     */
    @GetMapping("/impayes")
    public ResponseEntity<List<PaiementDTO>> getImpayesDuMois() {
        List<PaiementDTO> impayes = paiementService.findImpayesDuMois();
        return ResponseEntity.ok(impayes);
    }

    /**
     * GET /api/paiements/retards - Récupère tous les paiements en retard du mois courant
     * RG4 : Paiement considéré "en retard" après le 10 du mois
     */
    @GetMapping("/retards")
    public ResponseEntity<List<PaiementDTO>> getRetardsDuMois() {
        List<PaiementDTO> retards = paiementService.findRetardsDuMois();
        return ResponseEntity.ok(retards);
    }

    /**
     * POST /api/paiements - Crée un nouveau paiement
     * Vérifie qu'un paiement pour ce mois/année n'existe pas déjà
     * Calcule automatiquement le statut (Payé/En_retard)
     */
    @PostMapping
    public ResponseEntity<PaiementDTO> createPaiement(@Valid @RequestBody PaiementDTO paiementDTO) {
        PaiementDTO created = paiementService.create(paiementDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /**
     * PUT /api/paiements/{id} - Met à jour un paiement
     */
    @PutMapping("/{id}")
    public ResponseEntity<PaiementDTO> updatePaiement(
            @PathVariable Long id,
            @Valid @RequestBody PaiementDTO paiementDTO) {
        PaiementDTO updated = paiementService.update(id, paiementDTO);
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE /api/paiements/{id} - Supprime un paiement
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePaiement(@PathVariable Long id) {
        paiementService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/paiements/total/mois?mois=X&annee=Y - Calcule le total des loyers encaissés
     */
    @GetMapping("/total")
    public ResponseEntity<Double> getTotalLoyersEncaisses(
            @RequestParam int mois,
            @RequestParam int annee) {
        Double total = paiementService.getTotalLoyersEncaisses(mois, annee);
        return ResponseEntity.ok(total);
    }

    /**
     * GET /api/paiements/{id}/recu - Télécharge le reçu de paiement au format PDF
     */
    @GetMapping("/{id}/recu")
    public ResponseEntity<byte[]> telechargerRecu(@PathVariable Long id) {
        // Récupérer l'entité complète (pour le service PDF)
        Paiement paiement = paiementRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Paiement non trouvé avec l'id : " + id));
        
        byte[] pdfBytes = pdfGeneratorService.genererRecuPaiement(paiement);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "recu_paiement_" + id + ".pdf");
        headers.setContentLength(pdfBytes.length);
        
        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }
}