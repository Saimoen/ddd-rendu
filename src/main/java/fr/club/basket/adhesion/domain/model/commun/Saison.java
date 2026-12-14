package fr.club.basket.adhesion.domain.model.commun;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;

import java.time.LocalDate;
import java.time.Month;

/**
 * Saison sportive du club, par exemple « 2025-2026 ».
 * <p>
 * Les matchs se jouent de septembre à juin. Pendant l'intersaison (juillet-août), le club
 * prend les inscriptions de la saison suivante : ces dates sont donc rattachées à la saison
 * qui va commencer.
 */
// 💡 Junior tip : un value object n'a pas d'identité. Deux saisons 2025-2026 sont la même
// saison : on les compare par leur valeur (equals/hashCode générés par le record).
// C'est pour ça qu'il doit être immuable : si on pouvait modifier une saison partagée par
// plusieurs dossiers, on changerait la saison de tous ces dossiers sans le vouloir.
public record Saison(int anneeDebut, int anneeFin) {

    private static final int ANNEE_MINIMALE = 1900;
    private static final Month MOIS_DEBUT_SAISON = Month.SEPTEMBER;
    private static final Month MOIS_FIN_SAISON = Month.JUNE;
    private static final Month MOIS_OUVERTURE_INSCRIPTIONS = Month.JULY;

    // 💡 Junior tip : le constructeur compact du record est le seul moyen de créer une Saison.
    // En y plaçant la validation, il devient impossible d'obtenir une Saison invalide
    // (« always valid object ») : le reste du code n'a plus jamais besoin de la revérifier.
    public Saison {
        if (anneeDebut < ANNEE_MINIMALE) {
            throw new InvariantMetierException(
                    "L'année de début de saison doit être supérieure ou égale à " + ANNEE_MINIMALE
                            + " (reçu : " + anneeDebut + ").");
        }
        if (anneeFin != anneeDebut + 1) {
            throw new InvariantMetierException(
                    "Une saison sportive couvre deux années consécutives : "
                            + anneeDebut + "-" + anneeFin + " est invalide.");
        }
    }

    /**
     * Crée la saison qui commence l'année donnée (2025 → saison 2025-2026).
     */
    public static Saison commencantEn(int anneeDebut) {
        return new Saison(anneeDebut, anneeDebut + 1);
    }

    /**
     * Renvoie la saison sportive à laquelle se rattache une date :
     * de septembre à juin, la saison en cours ; en juillet-août, la saison qui va commencer.
     */
    public static Saison courante(LocalDate date) {
        if (date == null) {
            throw new InvariantMetierException("La date de référence est obligatoire pour déterminer la saison.");
        }
        boolean saisonDemarreCetteAnnee = date.getMonth().compareTo(MOIS_OUVERTURE_INSCRIPTIONS) >= 0;
        int anneeDebut = saisonDemarreCetteAnnee ? date.getYear() : date.getYear() - 1;
        return commencantEn(anneeDebut);
    }

    /** Premier jour de la saison sportive (1er septembre). */
    public LocalDate dateDebut() {
        return LocalDate.of(anneeDebut, MOIS_DEBUT_SAISON, 1);
    }

    /** Dernier jour de la saison sportive (30 juin). */
    public LocalDate dateFin() {
        return LocalDate.of(anneeFin, MOIS_FIN_SAISON, 30);
    }

    public Saison suivante() {
        return commencantEn(anneeDebut + 1);
    }

    /** Libellé utilisé par le club, par exemple « 2025-2026 ». */
    public String libelle() {
        return anneeDebut + "-" + anneeFin;
    }

    @Override
    public String toString() {
        return libelle();
    }
}
