package com.locandry.controller;

import com.locandry.model.Notification;
import com.locandry.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * GET /api/notifications - Récupère toutes les notifications non lues
     */
    @GetMapping
    public ResponseEntity<List<Notification>> getNotificationsNonLues() {
        return ResponseEntity.ok(notificationService.getNotificationsNonLues());
    }

    /**
     * PUT /api/notifications/{id}/lu - Marque une notification comme lue
     */
    @PutMapping("/{id}/lu")
    public ResponseEntity<Void> marquerCommeLue(@PathVariable Long id) {
        notificationService.marquerCommeLue(id);
        return ResponseEntity.ok().build();
    }

    /**
     * PUT /api/notifications/marquer-toutes-lues - Marque toutes les notifications comme lues
     */
    @PutMapping("/marquer-toutes-lues")
    public ResponseEntity<Void> marquerToutesCommeLues() {
        notificationService.marquerToutesCommeLues();
        return ResponseEntity.ok().build();
    }
}