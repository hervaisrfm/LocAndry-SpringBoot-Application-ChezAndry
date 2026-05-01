package com.locandry.controller;

import com.locandry.dto.ContratDTO;
import com.locandry.service.ContratService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contrats")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ContratController {

    private final ContratService contratService;

    /**
     * GET /api/contrats - Récupère tous les contrats
     */
    @GetMapping
    public ResponseEntity<List<ContratDTO>> getAllContrats() {
        List<ContratDTO> contrats = contratService.findAll();
        return ResponseEntity.ok(contrats);
    }

    /**
     * GET /api/contrats/{id} - Récupère un contrat par son ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ContratDTO> getContratById(@PathVariable Long id) {
        ContratDTO contrat = contratService.findById(id);
        return ResponseEntity.ok(contrat);
    }

    /**
     * GET /api/contrats/locataire/{locataireId} - Récupère les contrats d'un locataire
     */
    @GetMapping("/locataire/{locataireId}")
    public ResponseEntity<List<ContratDTO>> getContratsByLocataire(@PathVariable Long locataireId) {
        List<ContratDTO> contrats = contratService.findByLocataire(locataireId);
        return ResponseEntity.ok(contrats);
    }

    /**
     * GET /api/contrats/logement/{logementId} - Récupère les contrats d'un logement
     */
    @GetMapping("/logement/{logementId}")
    public ResponseEntity<List<ContratDTO>> getContratsByLogement(@PathVariable Long logementId) {
        List<ContratDTO> contrats = contratService.findByLogement(logementId);
        return ResponseEntity.ok(contrats);
    }

    /**
     * GET /api/contrats/actifs - Récupère tous les contrats actifs
     */
    @GetMapping("/actifs")
    public ResponseEntity<List<ContratDTO>> getContratsActifs() {
        List<ContratDTO> contrats = contratService.findActifs();
        return ResponseEntity.ok(contrats);
    }

    /**
     * POST /api/contrats - Crée un nouveau contrat
     * RG2 : Une chambre ne peut avoir qu'un seul contrat actif
     */
    @PostMapping
    public ResponseEntity<ContratDTO> createContrat(@Valid @RequestBody ContratDTO contratDTO) {
        ContratDTO created = contratService.create(contratDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /**
     * PUT /api/contrats/{id} - Met à jour un contrat
     */
    @PutMapping("/{id}")
    public ResponseEntity<ContratDTO> updateContrat(
            @PathVariable Long id,
            @Valid @RequestBody ContratDTO contratDTO) {
        ContratDTO updated = contratService.update(id, contratDTO);
        return ResponseEntity.ok(updated);
    }

    /**
     * PUT /api/contrats/{id}/terminer - Termine un contrat (libère le logement)
     */
    @PutMapping("/{id}/terminer")
    public ResponseEntity<ContratDTO> terminerContrat(@PathVariable Long id) {
        ContratDTO contrat = contratService.terminer(id);
        return ResponseEntity.ok(contrat);
    }

    /**
     * PUT /api/contrats/{id}/resilier - Résilie un contrat
     */
    @PutMapping("/{id}/resilier")
    public ResponseEntity<ContratDTO> resilierContrat(@PathVariable Long id) {
        ContratDTO contrat = contratService.resilier(id);
        return ResponseEntity.ok(contrat);
    }

    /**
     * DELETE /api/contrats/{id} - Supprime un contrat
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteContrat(@PathVariable Long id) {
        contratService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/contrats/count/actifs - Compte le nombre de contrats actifs
     */
    @GetMapping("/count/actifs")
    public ResponseEntity<Long> countContratsActifs() {
        long count = contratService.countActifs();
        return ResponseEntity.ok(count);
    }

    /**
     * GET /api/contrats/total-occupants - Calcule le nombre total d'occupants
     * Utilisé pour la répartition de l'eau
     */
    @GetMapping("/total-occupants")
    public ResponseEntity<Integer> getTotalOccupantsActifs() {
        int total = contratService.getTotalOccupantsActifs();
        return ResponseEntity.ok(total);
    }
}