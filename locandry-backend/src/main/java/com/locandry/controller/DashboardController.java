package com.locandry.controller;

import com.locandry.dto.DashboardDTO;
import com.locandry.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * GET /api/dashboard - Récupère tous les indicateurs pour le tableau de bord
     * Indicateurs :
     * - Total loyers du mois
     * - Taux d'occupation
     * - Nombre d'impayés
     * - Charges totales du mois
     * - Alertes impayés
     * - Contrats expirant prochainement
     * - Évolution des loyers
     * - Taux de recouvrement
     */
    @GetMapping
    public ResponseEntity<DashboardDTO> getDashboardData() {
        DashboardDTO dashboard = dashboardService.getDashboardData();
        return ResponseEntity.ok(dashboard);
    }

    /**
     * GET /api/dashboard/taux-occupation - Récupère uniquement le taux d'occupation
     */
    @GetMapping("/taux-occupation")
    public ResponseEntity<BigDecimal> getTauxOccupation() {
        BigDecimal taux = dashboardService.getTauxOccupation();
        return ResponseEntity.ok(taux);
    }

    /**
     * GET /api/dashboard/impayes - Récupère le nombre d'impayés du mois
     */
    @GetMapping("/impayes")
    public ResponseEntity<Long> getNombreImpayes() {
        Long impayes = dashboardService.getNombreImpayes();
        return ResponseEntity.ok(impayes);
    }

    /**
     * GET /api/dashboard/loyers-mois - Récupère le total des loyers du mois
     */
    @GetMapping("/loyers-mois")
    public ResponseEntity<BigDecimal> getTotalLoyersMois() {
        BigDecimal total = dashboardService.getTotalLoyersMois();
        return ResponseEntity.ok(total);
    }

    /**
     * GET /api/dashboard/charges-mois - Récupère le total des charges du mois
     */
    @GetMapping("/charges-mois")
    public ResponseEntity<BigDecimal> getTotalChargesMois() {
        BigDecimal total = dashboardService.getTotalChargesMois();
        return ResponseEntity.ok(total);
    }
} 