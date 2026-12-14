package fr.club.basket.adhesion.domain.model.dossier;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;

import java.util.UUID;

/**
 * Identifiant d'une pièce justificative, unique au sein de son dossier.
 */
public record PieceId(UUID valeur) {

    public PieceId {
        if (valeur == null) {
            throw new InvariantMetierException("L'identifiant de la pièce est obligatoire.");
        }
    }

    public static PieceId nouveau() {
        return new PieceId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return valeur.toString();
    }
}
