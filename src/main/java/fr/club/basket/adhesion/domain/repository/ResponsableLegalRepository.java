package fr.club.basket.adhesion.domain.repository;

import fr.club.basket.adhesion.domain.model.adherent.ResponsableLegal;
import fr.club.basket.adhesion.domain.model.adherent.ResponsableLegalId;
import fr.club.basket.adhesion.domain.model.commun.Email;

import java.util.Optional;

/**
 * Collection de tous les responsables légaux connus du club.
 */
public interface ResponsableLegalRepository {

    void enregistrer(ResponsableLegal responsableLegal);

    Optional<ResponsableLegal> trouverParId(ResponsableLegalId id);

    /** Permet de retrouver un parent qui inscrit un deuxième enfant. */
    Optional<ResponsableLegal> trouverParEmail(Email email);
}
