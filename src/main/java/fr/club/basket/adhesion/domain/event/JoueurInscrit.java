package fr.club.basket.adhesion.domain.event;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import fr.club.basket.adhesion.domain.model.adherent.AdherentId;
import fr.club.basket.adhesion.domain.model.commun.Saison;
import fr.club.basket.adhesion.domain.model.dossier.DossierId;

import java.time.LocalDate;

/**
 * Le club a validé le dossier : l'adhérent est inscrit comme joueur pour la saison.
 */
public record JoueurInscrit(DossierId dossierId, AdherentId adherentId, Saison saison, LocalDate dateEvenement)
        implements EvenementMetier {

    public JoueurInscrit {
        if (dossierId == null || adherentId == null || saison == null || dateEvenement == null) {
            throw new InvariantMetierException(
                    "L'événement JoueurInscrit doit préciser le dossier, l'adhérent, la saison et la date.");
        }
    }
}
