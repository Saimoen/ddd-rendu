package fr.club.basket.adhesion.domain.repository;

import fr.club.basket.adhesion.domain.model.adherent.Adherent;
import fr.club.basket.adhesion.domain.model.adherent.AdherentId;
import fr.club.basket.adhesion.domain.model.adherent.ResponsableLegalId;

import java.util.List;
import java.util.Optional;

/**
 * Collection de tous les adhérents du club.
 */
public interface AdherentRepository {

    void enregistrer(Adherent adherent);

    Optional<Adherent> trouverParId(AdherentId id);

    /** Tous les enfants inscrits par un même responsable légal (une fratrie). */
    List<Adherent> trouverParResponsableLegal(ResponsableLegalId responsableLegalId);
}
