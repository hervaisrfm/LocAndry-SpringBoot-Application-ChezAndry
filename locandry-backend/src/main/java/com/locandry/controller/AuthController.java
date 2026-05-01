package com.locandry.controller;

import com.locandry.dto.AuthRequest;
import com.locandry.dto.AuthResponse;
import com.locandry.dto.ProprietaireInscriptionDTO;
import com.locandry.model.Proprietaire;
import com.locandry.repository.ProprietaireRepository;
import com.locandry.service.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final ProprietaireRepository proprietaireRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getMotDePasse())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(userDetails);
        
        Proprietaire proprietaire = proprietaireRepository.findByEmail(request.getEmail())
                .orElseThrow();

        return ResponseEntity.ok(new AuthResponse(
                token,
                proprietaire.getId(),
                proprietaire.getEmail(),
                proprietaire.getNom(),
                proprietaire.getPrenom()
        ));
    }

    @PostMapping("/register")
    public ResponseEntity<Proprietaire> register(@Valid @RequestBody ProprietaireInscriptionDTO request) {
        if (proprietaireRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Un utilisateur avec cet email existe déjà");
        }

        Proprietaire proprietaire = new Proprietaire();
        proprietaire.setEmail(request.getEmail());
        proprietaire.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));
        proprietaire.setNom(request.getNom());
        proprietaire.setPrenom(request.getPrenom());
        proprietaire.setTelephone(request.getTelephone());

        Proprietaire saved = proprietaireRepository.save(proprietaire);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }
}