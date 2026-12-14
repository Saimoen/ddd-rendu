package fr.club.basket.adhesion.domain.model.commun;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;

/**
 * Prénom et nom d'une personne (adhérent ou responsable légal).
 */
// 💡 Junior tip : regrouper prénom et nom dans un même value object évite les inversions
// (passer le nom à la place du prénom dans un constructeur à deux String) et centralise
// la validation. Les espaces superflus sont retirés dès la création (normalisation).
public record NomComplet(String prenom, String nom) {

    public NomComplet {
        if (prenom == null || prenom.isBlank()) {
            throw new InvariantMetierException("Le prénom est obligatoire.");
        }
        if (nom == null || nom.isBlank()) {
            throw new InvariantMetierException("Le nom est obligatoire.");
        }
        prenom = prenom.strip();
        nom = nom.strip();
    }

    /** Format d'affichage utilisé sur les listes du club : « Emma MARTIN ». */
    public String affichage() {
        return prenom + " " + nom.toUpperCase();
    }

    @Override
    public String toString() {
        return affichage();
    }
}
