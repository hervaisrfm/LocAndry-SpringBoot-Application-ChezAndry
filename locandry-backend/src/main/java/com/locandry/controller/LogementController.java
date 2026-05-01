package com.locandry.controller;

import com.locandry.dto.LogementDTO;
import com.locandry.service.LogementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/logements")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class LogementController {

    private final LogementService logementService;

    /**
     * GET /api/logements - Récupère tous les logements
     */
    @GetMapping
    public ResponseEntity<List<LogementDTO>> getAllLogements() {
        List<LogementDTO> logements = logementService.findAll();
        return ResponseEntity.ok(logements);
    }

    /**
     * GET /api/logements/{id} - Récupère un logement par son ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<LogementDTO> getLogementById(@PathVariable Long id) {
        LogementDTO logement = logementService.findById(id);
        return ResponseEntity.ok(logement);
    }

    /**
     * GET /api/logements/numero/{numero} - Récupère un logement par son numéro
     */
    @GetMapping("/numero/{numero}")
    public ResponseEntity<LogementDTO> getLogementByNumero(@PathVariable String numero) {
        LogementDTO logement = logementService.findByNumero(numero);
        return ResponseEntity.ok(logement);
    }

    /**
     * GET /api/logements/statut/{statut} - Récupère les logements par statut
     * Statut possible : Libre, Occupé, En_travaux
     */
    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<LogementDTO>> getLogementsByStatut(@PathVariable String statut) {
        List<LogementDTO> logements = logementService.findByStatut(statut);
        return ResponseEntity.ok(logements);
    }

    /**
     * GET /api/logements/type/{type} - Récupère les logements par type
     * Type possible : Simple, Intermediaire, VIP
     */
    @GetMapping("/type/{type}")
    public ResponseEntity<List<LogementDTO>> getLogementsByType(@PathVariable String type) {
        List<LogementDTO> logements = logementService.findByType(type);
        return ResponseEntity.ok(logements);
    }

    /**
     * GET /api/logements/disponibles - Récupère les logements libres
     * Utilisé pour la création de contrat
     */
    @GetMapping("/disponibles")
    public ResponseEntity<List<LogementDTO>> getLogementsDisponibles() {
        List<LogementDTO> logements = logementService.findAvailable();
        return ResponseEntity.ok(logements);
    }

    /**
     * POST /api/logements - Crée un nouveau logement
     */
    @PostMapping
    public ResponseEntity<LogementDTO> createLogement(@Valid @RequestBody LogementDTO logementDTO) {
        LogementDTO created = logementService.create(logementDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /**
     * PUT /api/logements/{id} - Met à jour un logement
     */
    @PutMapping("/{id}")
    public ResponseEntity<LogementDTO> updateLogement(
            @PathVariable Long id,
            @Valid @RequestBody LogementDTO logementDTO) {
        LogementDTO updated = logementService.update(id, logementDTO);
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE /api/logements/{id} - Supprime un logement
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLogement(@PathVariable Long id) {
        logementService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/logements/count - Compte le nombre total de logements
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countLogements() {
        long count = logementService.count();
        return ResponseEntity.ok(count);
    }

    /**
     * GET /api/logements/count/statut/{statut} - Compte les logements par statut
     */
    @GetMapping("/count/statut/{statut}")
    public ResponseEntity<Long> countLogementsByStatut(@PathVariable String statut) {
        long count = logementService.countByStatut(statut);
        return ResponseEntity.ok(count);
    }
}