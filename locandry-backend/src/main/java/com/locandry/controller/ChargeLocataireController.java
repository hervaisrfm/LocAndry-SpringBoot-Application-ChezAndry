package com.locandry.controller;

import com.locandry.dto.ChargeLocataireDTO;
import com.locandry.service.ChargeLocataireService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/charges")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ChargeLocataireController {

    private final ChargeLocataireService chargeLocataireService;

    /**
     * GET /api/charges - Récupère toutes les charges
     */
    @GetMapping
    public ResponseEntity<List<ChargeLocataireDTO>> getAllCharges() {
        List<ChargeLocataireDTO> charges = chargeLocataireService.findAll();
        return ResponseEntity.ok(charges);
    }

    /**
     * GET /api/charges/{id} - Récupère une charge par son ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ChargeLocataireDTO> getChargeById(@PathVariable Long id) {
        ChargeLocataireDTO charge = chargeLocataireService.findById(id);
        return ResponseEntity.ok(charge);
    }

    /**
     * GET /api/charges/contrat/{contratId} - Récupère les charges d'un contrat
     */
    @GetMapping("/contrat/{contratId}")
    public ResponseEntity<List<ChargeLocataireDTO>> getChargesByContrat(@PathVariable Long contratId) {
        List<ChargeLocataireDTO> charges = chargeLocataireService.findByContrat(contratId);
        return ResponseEntity.ok(charges);
    }

    /**
     * GET /api/charges/mois-annee?mois=X&annee=Y - Récupère les charges d'un mois et année
     */
    @GetMapping("/mois-annee")
    public ResponseEntity<List<ChargeLocataireDTO>> getChargesByMoisAnnee(
            @RequestParam int mois,
            @RequestParam int annee) {
        List<ChargeLocataireDTO> charges = chargeLocataireService.findByMoisAnnee(mois, annee);
        return ResponseEntity.ok(charges);
    }

    /**
     * POST /api/charges/generer?mois=X&annee=Y - Génère automatiquement les charges pour tous les locataires actifs
     * Règle RG5, RG6, RG7 :
     * - Eau répartie par personne (RG6)
     * - Électricité répartie par chambre (RG7)
     * - Facture totale = Eau (1/3) + Électricité (2/3) (RG5)
     */
    @PostMapping("/generer")
    public ResponseEntity<Void> genererChargesMensuelles(
            @RequestParam int mois,
            @RequestParam int annee) {
        
        // Vérifier si une facture JIRAMA existe pour ce mois
        // Cette vérification est faite dans le service
        
        chargeLocataireService.genererChargesMensuelles(mois, annee);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /**
     * DELETE /api/charges/mois-annee?mois=X&annee=Y - Supprime toutes les charges d'un mois (pour régénération)
     */
    @DeleteMapping("/mois-annee")
    public ResponseEntity<Void> supprimerChargesDuMois(
            @RequestParam int mois,
            @RequestParam int annee) {
        chargeLocataireService.supprimerChargesDuMois(mois, annee);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/charges/total?mois=X&annee=Y - Calcule le total des charges pour un mois
     */
    @GetMapping("/total")
    public ResponseEntity<BigDecimal> getTotalCharges(
            @RequestParam int mois,
            @RequestParam int annee) {
        BigDecimal total = chargeLocataireService.getTotalCharges(mois, annee);
        return ResponseEntity.ok(total);
    }

    /**
     * GET /api/charges/exists?mois=X&annee=Y - Vérifie si des charges existent pour un mois
     */
    @GetMapping("/exists")
    public ResponseEntity<Boolean> chargesExistent(
            @RequestParam int mois,
            @RequestParam int annee) {
        boolean exists = chargeLocataireService.chargesExistent(mois, annee);
        return ResponseEntity.ok(exists);
    }
}