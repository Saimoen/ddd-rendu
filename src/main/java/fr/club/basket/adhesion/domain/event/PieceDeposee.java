package fr.club.basket.adhesion.domain.event;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import fr.club.basket.adhesion.domain.model.dossier.DossierId;
import fr.club.basket.adhesion.domain.model.dossier.PieceId;
import fr.club.basket.adhesion.domain.model.dossier.TypePiece;

import java.time.LocalDate;

/**
 * Une pièce justificative a été déposée dans un dossier d'inscription.
 */
public record PieceDeposee(DossierId dossierId, PieceId pieceId, TypePiece typePiece, LocalDate dateEvenement)
        implements EvenementMetier {

    public PieceDeposee {
        if (dossierId == null || pieceId == null || typePiece == null || dateEvenement == null) {
            throw new InvariantMetierException(
                    "L'événement PieceDeposee doit préciser le dossier, la pièce, son type et sa date.");
        }
    }
}
