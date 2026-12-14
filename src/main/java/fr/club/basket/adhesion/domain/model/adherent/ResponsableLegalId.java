package fr.club.basket.adhesion.domain.model.adherent;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;

import java.util.UUID;

/**
 * Identifiant d'un responsable légal.
 */
public record ResponsableLegalId(UUID valeur) {

    public ResponsableLegalId {
        if (valeur == null) {
            throw new InvariantMetierException("L'identifiant du responsable légal est obligatoire.");
        }
    }

    public static ResponsableLegalId nouveau() {
        return new ResponsableLegalId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return valeur.toString();
    }
}
