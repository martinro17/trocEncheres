
package fr.eni.trocencheres.bll;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.eni.trocencheres.dal.GestionCompteDAO;

@Service
public class GestionCompteService {

    private final GestionCompteDAO gestionCompteDAO;
    private final AnonymisationService anonymisationService;

    public GestionCompteService(GestionCompteDAO gestionCompteDAO, AnonymisationService anonymisationService) {
        this.gestionCompteDAO = gestionCompteDAO;
        this.anonymisationService = anonymisationService;
    }

    @Transactional
    public void modifierStatut(String pseudo, boolean actif) {
        gestionCompteDAO.modifierStatut(pseudo, actif);
    }

    @Transactional
    public void desactiverCompte(String pseudo) {

        anonymisationService.verifierAbsenceTransactionsEnCours(pseudo);

        modifierStatut(pseudo, false);
    }
    
    @Transactional
    public void reactiverCompte(String pseudo) {
        modifierStatut(pseudo, true);
    }
    
    @Transactional
    public void supprimerCompte(String pseudo) {
        // 1. Anonymiser le compte et préserver l'historique
        anonymisationService.anonymiserCompte(pseudo);

        // 2. Désactiver le compte
        modifierStatut(pseudo, false);
    }
}
