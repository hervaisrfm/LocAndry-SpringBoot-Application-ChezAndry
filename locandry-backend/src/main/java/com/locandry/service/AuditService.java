package com.locandry.service;

import com.locandry.model.HistoriqueActions;
import com.locandry.repository.HistoriqueActionsRepository;
import com.locandry.repository.ProprietaireRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.locandry.repository.ProprietaireRepository;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final HistoriqueActionsRepository historiqueRepository;
    private final ProprietaireRepository proprietaireRepository;

    @Transactional
    public void logAction(String utilisateurType, Long utilisateurId, String action, String details) {
        HistoriqueActions historique = new HistoriqueActions();
        historique.setUtilisateurType(utilisateurType);
        historique.setUtilisateurId(utilisateurId);
        historique.setAction(action);
        historique.setDetails(details);
        
        historiqueRepository.save(historique);
    }

    @Transactional
    public void logActionFromContext(String action, String details) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        
        // Récupérer l'ID du propriétaire à partir de l'email
        Long proprietaireId = proprietaireRepository.findByEmail(email)
            .map(p -> p.getId())
            .orElse(0L);
        
        logAction("proprietaire", proprietaireId, action, details);
    }
}