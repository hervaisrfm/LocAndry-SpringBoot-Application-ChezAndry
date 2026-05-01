package com.locandry.controller;

import com.locandry.service.StatistiqueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistiques")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StatistiqueController {

    private final StatistiqueService statistiqueService;

    @GetMapping("/evolution-loyers")
    public ResponseEntity<List<Map<String, Object>>> getEvolutionLoyers() {
        return ResponseEntity.ok(statistiqueService.getEvolutionLoyers());
    }

    @GetMapping("/evolution-occupation")
    public ResponseEntity<List<Map<String, Object>>> getEvolutionOccupation() {
        return ResponseEntity.ok(statistiqueService.getEvolutionOccupation());
    }

    @GetMapping("/repartition-paiements")
    public ResponseEntity<Map<String, Object>> getRepartitionPaiements() {
        return ResponseEntity.ok(statistiqueService.getRepartitionPaiements());
    }

    @GetMapping("/impayes-par-mois")
    public ResponseEntity<List<Map<String, Object>>> getImpayesParMois() {
        return ResponseEntity.ok(statistiqueService.getImpayesParMois());
    }
}