package fr.club.basket.adhesion.domain.model.commun;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Adresse e-mail valide, normalisée en minuscules.
 */
// 💡 Junior tip : la normalisation (trim + minuscules) se fait dans le constructeur compact.
// Ainsi « Parent@Mail.FR » et « parent@mail.fr » sont le même Email (equals = true) :
// impossible de créer deux comptes pour la même adresse à cause d'une majuscule.
public record Email(String valeur) {

    private static final Pattern FORMAT_EMAIL =
            Pattern.compile("^[a-z0-9._%+-]+@[a-z0-9](?:[a-z0-9-]*[a-z0-9])?(?:\\.[a-z0-9](?:[a-z0-9-]*[a-z0-9])?)*\\.[a-z]{2,}$");

    public Email {
        if (valeur == null || valeur.isBlank()) {
            throw new InvariantMetierException("L'adresse e-mail est obligatoire.");
        }
        valeur = valeur.strip().toLowerCase(Locale.ROOT);
        if (!FORMAT_EMAIL.matcher(valeur).matches()) {
            throw new InvariantMetierException("L'adresse e-mail « " + valeur + " » n'est pas valide.");
        }
    }

    @Override
    public String toString() {
        return valeur;
    }
}
