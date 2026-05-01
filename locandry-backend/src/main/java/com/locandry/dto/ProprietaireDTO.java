package com.locandry.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProprietaireDTO {

    private Long id;
    private String email;
    private String nom;
    private String prenom;
    private String telephone;
    private LocalDateTime dateInscription;
}