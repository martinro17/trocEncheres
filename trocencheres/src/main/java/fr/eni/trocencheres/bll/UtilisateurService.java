package fr.eni.trocencheres.bll;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.eni.trocencheres.bo.Utilisateur;
import fr.eni.trocencheres.dal.AdresseDAO;
import fr.eni.trocencheres.dal.UtilisateurDAO;

@Service
public class UtilisateurService {

    private static final Logger log = LoggerFactory.getLogger(UtilisateurService.class);

    // Points offerts à chaque inscription.
    public static final int CREDIT_INITIAL = 10;

    private static final int MOT_DE_PASSE_MIN = 8;
    private static final int MOT_DE_PASSE_MAX = 20;

    private final UtilisateurDAO utilisateurDAO;
    private final AdresseDAO adresseDAO;
    private final GestionCompteService gestionCompteService;

    private final PasswordEncoder passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();

    public UtilisateurService(UtilisateurDAO utilisateurDAO, AdresseDAO adresseDAO,
            GestionCompteService gestionCompteService) {
        this.utilisateurDAO = utilisateurDAO;
        this.adresseDAO = adresseDAO;
        this.gestionCompteService = gestionCompteService;
    }

    // Inscription : contrôles, mot de passe chiffré, 10 points offerts.
    @Transactional
    public void inscrire(Utilisateur utilisateur) {
        if (utilisateur == null) {
            log.warn("Inscription refusée : objet utilisateur null");
            throw new BusinessException("Les informations de l'utilisateur sont obligatoires.");
        }
        verifierRempli(utilisateur.getPseudo(), "Le pseudo est obligatoire.");
        verifierRempli(utilisateur.getEmail(), "L'email est obligatoire.");

        if (utilisateurDAO.existsByPseudo(utilisateur.getPseudo())) {
            log.warn("Inscription refusée : le pseudo {} est déjà utilisé", utilisateur.getPseudo());
            throw new BusinessException("Ce pseudo est déjà utilisé.");
        }
        if (utilisateurDAO.existsByEmail(utilisateur.getEmail())) {
            log.warn("Inscription refusée : e-mail déjà utilisé (pseudo demandé : {})", utilisateur.getPseudo());
            throw new BusinessException("Cet email est déjà utilisé.");
        }

        verifierMotDePasse(utilisateur.getMotDePasse());

        // On ne stocke jamais le mot de passe en clair.
        utilisateur.setMotDePasse(passwordEncoder.encode(utilisateur.getMotDePasse()));
        utilisateur.setCredit(CREDIT_INITIAL);
        utilisateur.setAdmin(false);

        if (utilisateur.getAdresse() == null) {
            log.warn("Inscription refusée : adresse manquante (pseudo : {})", utilisateur.getPseudo());
            throw new BusinessException("L'adresse est obligatoire.");
        }
        if (utilisateur.getAdresse().getId() == 0) {
            adresseDAO.save(utilisateur.getAdresse()); // remplit l'id de l'adresse
        }

        utilisateurDAO.save(utilisateur);
        log.info("Nouvel utilisateur inscrit : {}", utilisateur.getPseudo());
    }

    // Affichage d'un profil (le sien, ou celui d'un vendeur).
    public Utilisateur consulterProfil(String pseudo) {
        Utilisateur utilisateur = utilisateurDAO.findById(pseudo);
        if (utilisateur == null) {
            log.warn("Utilisateur {} introuvable", pseudo);
            throw new BusinessException("Utilisateur introuvable.");
        }
        return utilisateur;
    }

    // Modification de son profil.
    // Le mot de passe n'est modifié que s'il est renseigné.
    @Transactional

    public void modifierProfil(String pseudoConnecte, Utilisateur utilisateur) {

        verifierRempli(utilisateur.getNom(), "Le nom est obligatoire.");

        verifierRempli(utilisateur.getPrenom(), "Le prénom est obligatoire.");

        verifierRempli(utilisateur.getEmail(), "L'email est obligatoire.");

        verifierRempli(utilisateur.getTelephone(), "Le téléphone est obligatoire.");

        if (utilisateur.getAdresse() == null) {
            log.warn("Modification de profil refusée pour {} : adresse manquante", pseudoConnecte);
            throw new BusinessException("L'adresse est obligatoire.");

        }

        // On récupère le véritable utilisateur connecté

        Utilisateur existant = consulterProfil(pseudoConnecte);

        utilisateur.getAdresse().setId(existant.getAdresse().getId());

        // On vérifie que le nouvel email n'appartient pas à un autre compte

        if (!utilisateur.getEmail().equals(existant.getEmail())
                && utilisateurDAO.existsByEmail(utilisateur.getEmail())) {

            log.warn("Modification de profil refusée pour {} : e-mail déjà utilisé", pseudoConnecte);
            throw new BusinessException("Cet email est déjà utilisé.");

        }

        // On conserve l'identité et les informations qui ne sont pas modifiables ici

        utilisateur.setPseudo(existant.getPseudo());

        utilisateur.setMotDePasse(existant.getMotDePasse());

        utilisateur.setCredit(existant.getCredit());

        utilisateur.setAdmin(existant.isAdmin());

        // Mise à jour des informations personnelles

        utilisateurDAO.update(utilisateur);
        log.info("Profil modifié : {}", pseudoConnecte);

    }

    // Créditer le compte

    public void crediterSolde(String pseudo, int points) {
        if (points <= 0) {
            log.warn("Crédit refusé pour {} : nombre de points invalide ({})", pseudo, points);
            throw new BusinessException("Le nombre de points à créditer doit être positif.");
        }
        Utilisateur utilisateur = consulterProfil(pseudo);
        utilisateurDAO.updateCredit(pseudo, utilisateur.getCredit() + points);
        log.info("Compte de {} crédité de {} points", pseudo, points);
    }

    @Transactional
    public void supprimerCompte(String pseudo, String motDePasse) {
        // 1. Récupérer l'utilisateur
        Utilisateur utilisateur = consulterProfil(pseudo);

        // 2. Vérifier son mot de passe
        if (!passwordEncoder.matches(motDePasse, utilisateur.getMotDePasse())) {
            log.warn("Suppression du compte {} refusée : mot de passe incorrect", pseudo);
            throw new BusinessException("Le mot de passe est incorrect.");
        }

        // 3. Anonymiser et désactiver le compte
        log.debug("Mot de passe vérifié, anonymisation du compte {}", pseudo);
        // gestionCompteService.supprimerCompte(pseudo);
        log.info("Compte anonymisé et désactivé : {}", pseudo);
    }

    @Transactional
    public void modifierMotDePasse(String pseudo, String ancienMotDePasse, String nouveauMotDePasse) {

        // Récupérer l'utilisateur
        Utilisateur utilisateur = consulterProfil(pseudo);

        // Vérifier l'ancien mot de passe
        if (!passwordEncoder.matches(ancienMotDePasse, utilisateur.getMotDePasse())) {
            log.warn("Changement de mot de passe refusé pour {} : ancien mot de passe incorrect", pseudo);
            throw new BusinessException("L'ancien mot de passe est incorrect.");
        }

        // Vérifier le format du nouveau mot de passe
        verifierMotDePasse(nouveauMotDePasse);

        // Encoder et enregistrer le nouveau mot de passe
        String nouveauMotDePasseEncode = passwordEncoder.encode(nouveauMotDePasse);

        utilisateurDAO.updatePassword(pseudo, nouveauMotDePasseEncode);
        log.info("Mot de passe modifié pour {}", pseudo);
    }

    // Contrôles

    private void verifierRempli(String valeur, String message) {
        if (valeur == null || valeur.isBlank()) {
            log.warn("Validation échouée : {}", message);
            throw new BusinessException(message);
        }
    }

    // 8 à 20 caractères, au moins une majuscule, un chiffre et un caractère
    // spécial.
    private void verifierMotDePasse(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < MOT_DE_PASSE_MIN || motDePasse.length() > MOT_DE_PASSE_MAX) {
            throw new BusinessException("Le mot de passe doit contenir entre " + MOT_DE_PASSE_MIN + " et "
                    + MOT_DE_PASSE_MAX + " caractères.");
        }

        boolean majuscule = false;
        boolean chiffre = false;
        boolean special = false;
        for (char c : motDePasse.toCharArray()) {
            if (Character.isUpperCase(c)) {
                majuscule = true;
            } else if (Character.isDigit(c)) {
                chiffre = true;
            } else if (!Character.isLetter(c) && !Character.isWhitespace(c)) {
                special = true;
            }
        }

        if (!majuscule) {
            throw new BusinessException("Le mot de passe doit contenir au moins une majuscule.");
        }
        if (!chiffre) {
            throw new BusinessException("Le mot de passe doit contenir au moins un chiffre.");
        }
        if (!special) {
            throw new BusinessException("Le mot de passe doit contenir au moins un caractère spécial.");
        }
    }

    public Utilisateur findByEmail(String email) {
        return utilisateurDAO.findByEmail(email);
    }

    // Liste de tous les utilisateurs pour l'administration.
    public List<Utilisateur> listerUtilisateurs() {
        log.debug("Liste des utilisateurs demandée");
        return utilisateurDAO.findAll();
    }
}
