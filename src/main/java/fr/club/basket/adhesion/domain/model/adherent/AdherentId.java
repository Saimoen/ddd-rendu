package fr.club.basket.adhesion.domain.model.adherent;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;

import java.util.UUID;

/**
 * Identifiant d'un adhérent du club.
 */
public record AdherentId(UUID valeur) {

    public AdherentId {
        if (valeur == null) {
            throw new InvariantMetierException("L'identifiant de l'adhérent est obligatoire.");
        }
    }

    public static AdherentId nouveau() {
        return new AdherentId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return valeur.toString();
    }
}
