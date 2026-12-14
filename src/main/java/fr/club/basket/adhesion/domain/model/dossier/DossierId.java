package fr.club.basket.adhesion.domain.model.dossier;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;

import java.util.UUID;

/**
 * Identifiant d'un dossier d'inscription.
 */
// 💡 Junior tip : on encapsule l'UUID dans un type dédié plutôt que de manipuler des UUID nus.
// Le compilateur empêche alors de passer un AdherentId là où on attend un DossierId :
// une catégorie entière de bugs disparaît sans écrire un seul test.
public record DossierId(UUID valeur) {

    public DossierId {
        if (valeur == null) {
            throw new InvariantMetierException("L'identifiant du dossier est obligatoire.");
        }
    }

    public static DossierId nouveau() {
        return new DossierId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return valeur.toString();
    }
}
