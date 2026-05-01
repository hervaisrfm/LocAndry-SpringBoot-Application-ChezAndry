package com.locandry.controller;

import com.locandry.model.HistoriqueActions;
import com.locandry.repository.HistoriqueActionsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class HistoriqueActionsController {

    private final HistoriqueActionsRepository historiqueRepository;

    /**
     * GET /api/audit - Récupère toutes les actions
     */
    @GetMapping
    public ResponseEntity<List<HistoriqueActions>> getAllActions() {
        return ResponseEntity.ok(historiqueRepository.findAll());
    }

    /**
     * GET /api/audit/last - Récupère les 10 dernières actions
     */
    @GetMapping("/last")
    public ResponseEntity<List<HistoriqueActions>> getLastActions() {
        return ResponseEntity.ok(historiqueRepository.findTop10ByOrderByDateActionDesc());
    }

    /**
     * GET /api/audit/proprietaire/{id} - Récupère les actions d'un propriétaire
     */
    @GetMapping("/proprietaire/{id}")
    public ResponseEntity<List<HistoriqueActions>> getActionsByProprietaire(@PathVariable Long id) {
        return ResponseEntity.ok(historiqueRepository.findByUtilisateurTypeAndUtilisateurId("proprietaire", id));
    }
}