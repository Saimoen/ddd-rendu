package fr.club.basket.adhesion.domain.model.commun;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;

import java.time.LocalDate;
import java.time.Period;

/**
 * Date de naissance d'un adhérent. Toujours dans le passé.
 */
// 💡 Junior tip : pourquoi ne pas garder un simple LocalDate ? Parce qu'un LocalDate accepte
// n'importe quelle date (y compris demain) et ne sait rien du métier. Le value object porte
// la règle (« dans le passé ») ET le comportement associé (ageAu, estMineurAu) : la logique
// n'est plus dupliquée dans les services ou les contrôleurs.
public record DateNaissance(LocalDate valeur) {

    private static final int AGE_MAJORITE = 18;

    public DateNaissance {
        if (valeur == null) {
            throw new InvariantMetierException("La date de naissance est obligatoire.");
        }
        if (!valeur.isBefore(LocalDate.now())) {
            throw new InvariantMetierException(
                    "La date de naissance doit être dans le passé (reçu : " + valeur + ").");
        }
    }

    public static DateNaissance le(int annee, int mois, int jour) {
        return new DateNaissance(LocalDate.of(annee, mois, jour));
    }

    /**
     * Âge en années révolues à la date donnée.
     */
    public int ageAu(LocalDate date) {
        if (date == null) {
            throw new InvariantMetierException("La date à laquelle calculer l'âge est obligatoire.");
        }
        if (date.isBefore(valeur)) {
            throw new InvariantMetierException(
                    "Impossible de calculer un âge au " + date + " : la personne est née le " + valeur + ".");
        }
        return Period.between(valeur, date).getYears();
    }

    public boolean estMineurAu(LocalDate date) {
        return ageAu(date) < AGE_MAJORITE;
    }

    @Override
    public String toString() {
        return valeur.toString();
    }
}
