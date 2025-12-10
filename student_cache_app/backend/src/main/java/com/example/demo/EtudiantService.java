package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EtudiantService {

    @Autowired
    private EtudiantRepository etudiantRepository;

    /**
     * Récupère une page d'étudiants avec ou sans recherche.
     */
    public List<Etudiant> getEtudiants(int page, int size, String search) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Etudiant> etudiantPage;

        if (search != null && !search.trim().isEmpty()) {
            // 🔎 Recherche filtrée + pagination
            etudiantPage = etudiantRepository
                    .findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(search, search, pageable);
        } else {
            // 📄 Liste normale + pagination
            etudiantPage = etudiantRepository.findAll(pageable);
        }

        // 🕒 Simulation d'une latence BD pour tester Varnish
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return etudiantPage.getContent();
    }

    public void saveEtudiant(Etudiant etudiant) {
        etudiantRepository.save(etudiant);
        System.out.println("Modification/Ajout d'un étudiant. Le cache Varnish DOIT être purgé.");
    }

    public long getTotalEtudiants() {
        return etudiantRepository.count();
    }
}
