package com.example.demo;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/etudiants")
public class EtudiantController {

    private final EtudiantService etudiantService;

    public EtudiantController(EtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    /**
     * Endpoint gourmand (mis en cache par Varnish).
     * Ajout du paramètre 'search' pour filtrer par nom ou prénom.
     */
    @GetMapping
    public ResponseEntity<List<Etudiant>> getEtudiants(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size,
            @RequestParam(required = false) String search) {

        List<Etudiant> etudiants = etudiantService.getEtudiants(page, size, search);

        // Définition de l'en-tête Cache-Control pour Varnish (TTL = 3 minutes)
        CacheControl cacheControl = CacheControl.maxAge(180, TimeUnit.SECONDS).cachePublic();

        return ResponseEntity.ok()
                .cacheControl(cacheControl)
                .header("X-Total-Count", String.valueOf(etudiantService.getTotalEtudiants()))
                .body(etudiants);
    }

    /**
     * Endpoint pour simuler une modification (provoque invalidation du cache).
     */
    @PostMapping
    public ResponseEntity<String> saveEtudiant(@RequestBody Etudiant etudiant) {
        etudiantService.saveEtudiant(etudiant);

        return ResponseEntity.ok("Étudiant enregistré. Pensez à purger le cache Varnish.");
    }
}
