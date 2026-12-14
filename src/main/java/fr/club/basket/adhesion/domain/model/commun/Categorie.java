package fr.club.basket.adhesion.domain.model.commun;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;

/**
 * Catégorie d'âge d'un joueur pour une saison (U7 à U20, puis Senior).
 * <p>
 * Règle de calcul (usage FFBB) : on prend l'âge atteint au 31 décembre de l'année de début
 * de saison, et le joueur est « Under N » s'il a moins de N ans à cette date.
 * Exemple, saison 2025-2026 : un enfant né en 2016 a 9 ans au 31/12/2025 → U11.
 */
// 💡 Junior tip : la catégorie est un value object qui n'est JAMAIS saisie à la main :
// la seule façon de l'obtenir à partir des données d'un adhérent est calculer(...).
// On évite ainsi qu'un bénévole inscrive par erreur un enfant de 12 ans en U9.
// C'est une enum (et non un record) car l'ensemble des valeurs possibles est fermé et connu :
// une enum Java est, elle aussi, immuable et comparée par valeur.
public enum Categorie {

    U7(7),
    U9(9),
    U11(11),
    U13(13),
    U15(15),
    U17(17),
    U20(20),
    SENIOR(Integer.MAX_VALUE);

    /** En dessous de cet âge de référence, le club ne délivre pas de licence. */
    private static final int AGE_MINIMUM_LICENCE = 5;

    private final int ageLimiteExclu;

    Categorie(int ageLimiteExclu) {
        this.ageLimiteExclu = ageLimiteExclu;
    }

    /**
     * Calcule la catégorie d'un joueur pour une saison donnée.
     */
    public static Categorie calculer(DateNaissance dateNaissance, Saison saison) {
        if (dateNaissance == null || saison == null) {
            throw new InvariantMetierException(
                    "La date de naissance et la saison sont obligatoires pour calculer la catégorie.");
        }
        int ageDeReference = saison.anneeDebut() - dateNaissance.valeur().getYear();
        if (ageDeReference < AGE_MINIMUM_LICENCE) {
            throw new InvariantMetierException(
                    "Un joueur né le " + dateNaissance + " est trop jeune pour être licencié en saison "
                            + saison + " (âge minimum : " + AGE_MINIMUM_LICENCE + " ans dans l'année).");
        }
        for (Categorie categorie : values()) {
            if (ageDeReference < categorie.ageLimiteExclu) {
                return categorie;
            }
        }
        return SENIOR;
    }

    public boolean estJeune() {
        return this != SENIOR;
    }
}
