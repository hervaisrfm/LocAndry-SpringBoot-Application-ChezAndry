package com.locandry.controller;

import com.locandry.dto.FactureJiramaDTO;
import com.locandry.service.FactureJiramaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/factures-jirama")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FactureJiramaController {

    private final FactureJiramaService factureJiramaService;

    /**
     * GET /api/factures-jirama - Récupère toutes les factures JIRAMA
     */
    @GetMapping
    public ResponseEntity<List<FactureJiramaDTO>> getAllFactures() {
        List<FactureJiramaDTO> factures = factureJiramaService.findAll();
        return ResponseEntity.ok(factures);
    }

    /**
     * GET /api/factures-jirama/{id} - Récupère une facture par son ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<FactureJiramaDTO> getFactureById(@PathVariable Long id) {
        FactureJiramaDTO facture = factureJiramaService.findById(id);
        return ResponseEntity.ok(facture);
    }

    /**
     * GET /api/factures-jirama/mois-annee?mois=X&annee=Y - Récupère une facture par mois et année
     */
    @GetMapping("/mois-annee")
    public ResponseEntity<FactureJiramaDTO> getFactureByMoisAnnee(
            @RequestParam int mois,
            @RequestParam int annee) {
        FactureJiramaDTO facture = factureJiramaService.findByMoisAnnee(mois, annee);
        return ResponseEntity.ok(facture);
    }

    /**
     * GET /api/factures-jirama/annee/{annee} - Récupère toutes les factures d'une année
     */
    @GetMapping("/annee/{annee}")
    public ResponseEntity<List<FactureJiramaDTO>> getFacturesByAnnee(@PathVariable int annee) {
        List<FactureJiramaDTO> factures = factureJiramaService.findByAnnee(annee);
        return ResponseEntity.ok(factures);
    }

    /**
     * POST /api/factures-jirama - Crée une nouvelle facture JIRAMA
     * Les montants eau et électricité sont calculés automatiquement
     * Règle : Eau = montant_total / 3, Électricité = montant_total * 2 / 3
     */
    @PostMapping
    public ResponseEntity<FactureJiramaDTO> createFacture(@Valid @RequestBody FactureJiramaDTO factureDTO) {
        FactureJiramaDTO created = factureJiramaService.create(factureDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /**
     * PUT /api/factures-jirama/{id} - Met à jour une facture
     */
    @PutMapping("/{id}")
    public ResponseEntity<FactureJiramaDTO> updateFacture(
            @PathVariable Long id,
            @Valid @RequestBody FactureJiramaDTO factureDTO) {
        FactureJiramaDTO updated = factureJiramaService.update(id, factureDTO);
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE /api/factures-jirama/{id} - Supprime une facture
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFacture(@PathVariable Long id) {
        factureJiramaService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/factures-jirama/exists?mois=X&annee=Y - Vérifie si une facture existe
     */
    @GetMapping("/exists")
    public ResponseEntity<Boolean> existsByMoisAnnee(
            @RequestParam int mois,
            @RequestParam int annee) {
        boolean exists = factureJiramaService.existsByMoisAnnee(mois, annee);
        return ResponseEntity.ok(exists);
    }

    /**
     * GET /api/factures-jirama/total-charges?mois=X&annee=Y - Calcule le total des charges
     */
    @GetMapping("/total-charges")
    public ResponseEntity<BigDecimal> getTotalCharges(
            @RequestParam int mois,
            @RequestParam int annee) {
        BigDecimal total = factureJiramaService.getTotalCharges(mois, annee);
        return ResponseEntity.ok(total);
    }
}