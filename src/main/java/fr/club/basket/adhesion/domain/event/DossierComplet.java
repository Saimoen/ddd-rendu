package fr.club.basket.adhesion.domain.event;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import fr.club.basket.adhesion.domain.model.adherent.AdherentId;
import fr.club.basket.adhesion.domain.model.commun.Saison;
import fr.club.basket.adhesion.domain.model.dossier.DossierId;

import java.time.LocalDate;

/**
 * Toutes les pièces obligatoires d'un dossier ont été déposées : le club peut le contrôler.
 */
public record DossierComplet(DossierId dossierId, AdherentId adherentId, Saison saison, LocalDate dateEvenement)
        implements EvenementMetier {

    public DossierComplet {
        if (dossierId == null || adherentId == null || saison == null || dateEvenement == null) {
            throw new InvariantMetierException(
                    "L'événement DossierComplet doit préciser le dossier, l'adhérent, la saison et la date.");
        }
    }
}
