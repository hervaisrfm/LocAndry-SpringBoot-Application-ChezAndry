package com.locandry.controller;

import com.locandry.dto.LocataireDTO;
import com.locandry.service.LocataireService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locataires")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class LocataireController {

    private final LocataireService locataireService;

    /**
     * GET /api/locataires - Récupère tous les locataires
     */
    @GetMapping
    public ResponseEntity<List<LocataireDTO>> getAllLocataires() {
        List<LocataireDTO> locataires = locataireService.findAll();
        return ResponseEntity.ok(locataires);
    }

    /**
     * GET /api/locataires/{id} - Récupère un locataire par son ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<LocataireDTO> getLocataireById(@PathVariable Long id) {
        LocataireDTO locataire = locataireService.findById(id);
        return ResponseEntity.ok(locataire);
    }

    /**
     * GET /api/locataires/email/{email} - Récupère un locataire par son email
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<LocataireDTO> getLocataireByEmail(@PathVariable String email) {
        LocataireDTO locataire = locataireService.findByEmail(email);
        return ResponseEntity.ok(locataire);
    }

    /**
     * GET /api/locataires/search?keyword=... - Recherche des locataires
     */
    @GetMapping("/search")
    public ResponseEntity<List<LocataireDTO>> searchLocataires(@RequestParam String keyword) {
        List<LocataireDTO> locataires = locataireService.search(keyword);
        return ResponseEntity.ok(locataires);
    }

    /**
     * POST /api/locataires - Crée un nouveau locataire
     */
    @PostMapping
    public ResponseEntity<LocataireDTO> createLocataire(@Valid @RequestBody LocataireDTO locataireDTO) {
        LocataireDTO created = locataireService.create(locataireDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /**
     * PUT /api/locataires/{id} - Met à jour un locataire
     */
    @PutMapping("/{id}")
    public ResponseEntity<LocataireDTO> updateLocataire(
            @PathVariable Long id,
            @Valid @RequestBody LocataireDTO locataireDTO) {
        LocataireDTO updated = locataireService.update(id, locataireDTO);
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE /api/locataires/{id} - Supprime un locataire
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLocataire(@PathVariable Long id) {
        locataireService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/locataires/count - Compte le nombre total de locataires
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countLocataires() {
        long count = locataireService.count();
        return ResponseEntity.ok(count);
    }
}