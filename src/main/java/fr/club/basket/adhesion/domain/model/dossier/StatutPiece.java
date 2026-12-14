package fr.club.basket.adhesion.domain.model.dossier;

/**
 * Cycle de vie d'une pièce justificative : déposée par la famille, puis validée ou refusée par le club.
 */
public enum StatutPiece {

    DEPOSEE,
    VALIDEE,
    REFUSEE;

    /** Une pièce déposée ou validée compte pour la complétude du dossier ; une pièce refusée, non. */
    public boolean estRecevable() {
        return this != REFUSEE;
    }
}
