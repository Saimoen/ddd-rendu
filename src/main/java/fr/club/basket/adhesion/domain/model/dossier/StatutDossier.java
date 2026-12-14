package fr.club.basket.adhesion.domain.model.dossier;

/**
 * Statut d'un dossier d'inscription.
 * <ul>
 *   <li>EN_COURS : des pièces obligatoires manquent encore ;</li>
 *   <li>COMPLET : toutes les pièces obligatoires ont été déposées, le club doit les contrôler ;</li>
 *   <li>VALIDE : le club a validé le dossier, le joueur est inscrit pour la saison.</li>
 * </ul>
 * Seules les transitions EN_COURS → COMPLET → VALIDE sont autorisées.
 */
// 💡 Junior tip : la machine à états vit DANS l'enum. Personne ne peut écrire
// « statut = VALIDE » ailleurs dans le code sans passer par peutPasserA() :
// la règle des transitions est écrite une seule fois, au plus près de la donnée.
public enum StatutDossier {

    EN_COURS,
    COMPLET,
    VALIDE;

    public boolean peutPasserA(StatutDossier cible) {
        return switch (this) {
            case EN_COURS -> cible == COMPLET;
            case COMPLET -> cible == VALIDE;
            case VALIDE -> false;
        };
    }
}
