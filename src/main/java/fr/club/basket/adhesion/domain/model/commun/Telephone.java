package fr.club.basket.adhesion.domain.model.commun;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Numéro de téléphone français (fixe ou mobile), stocké au format national sur 10 chiffres.
 * <p>
 * Formats acceptés : « 0612345678 », « 06 12 34 56 78 », « 06.12.34.56.78 »,
 * « 06-12-34-56-78 », « +33 6 12 34 56 78 », « 0033612345678 ».
 */
// 💡 Junior tip : le value object accepte plusieurs saisies mais n'en garde qu'une forme
// canonique (« 0612345678 »). Deux saisies différentes du même numéro donnent donc deux
// objets égaux, et l'affichage est uniforme partout dans l'application.
public record Telephone(String valeur) {

    private static final Pattern SEPARATEURS = Pattern.compile("[\\s.\\-]");
    private static final Pattern FORMAT_FRANCAIS = Pattern.compile("^(?:\\+33|0033|0)([1-9]\\d{8})$");

    public Telephone {
        if (valeur == null || valeur.isBlank()) {
            throw new InvariantMetierException("Le numéro de téléphone est obligatoire.");
        }
        String saisieSansSeparateurs = SEPARATEURS.matcher(valeur.strip()).replaceAll("");
        Matcher matcher = FORMAT_FRANCAIS.matcher(saisieSansSeparateurs);
        if (!matcher.matches()) {
            throw new InvariantMetierException(
                    "Le numéro « " + valeur + " » n'est pas un numéro de téléphone français valide.");
        }
        valeur = "0" + matcher.group(1);
    }

    /** Affichage lisible : « 06 12 34 56 78 ». */
    public String affichage() {
        return valeur.replaceAll("(\\d{2})(?=\\d)", "$1 ");
    }

    @Override
    public String toString() {
        return affichage();
    }
}
