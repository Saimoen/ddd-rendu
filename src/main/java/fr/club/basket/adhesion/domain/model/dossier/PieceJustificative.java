package fr.club.basket.adhesion.domain.model.dossier;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Pièce justificative déposée dans un dossier d'inscription (photo, certificat médical…).
 * <p>
 * Entity interne à l'aggregate {@link DossierInscription} : elle ne se modifie qu'à travers lui.
 */
// 💡 Junior tip : contrairement à un value object, une entity a une identité (PieceId) qui
// reste la même quand son état change : une pièce DEPOSEE puis VALIDEE est toujours « la même
// pièce ». D'où equals/hashCode basés uniquement sur l'id.
//
// 💡 Junior tip : le constructeur et les méthodes de changement d'état sont « package-private »
// (pas de mot-clé public). Seul DossierInscription, dans le même package, peut créer, valider
// ou refuser une pièce : c'est ainsi que l'aggregate root garde le contrôle de ses invariants.
public class PieceJustificative {

    private final PieceId id;
    private final TypePiece type;
    private final String referenceFichier;
    private final LocalDate dateDepot;
    private StatutPiece statut;
    private String motifRefus;

    PieceJustificative(PieceId id, TypePiece type, String referenceFichier, LocalDate dateDepot) {
        if (id == null) {
            throw new InvariantMetierException("L'identifiant de la pièce est obligatoire.");
        }
        if (type == null) {
            throw new InvariantMetierException("Le type de la pièce est obligatoire.");
        }
        if (referenceFichier == null || referenceFichier.isBlank()) {
            throw new InvariantMetierException("La référence du fichier déposé est obligatoire.");
        }
        if (dateDepot == null) {
            throw new InvariantMetierException("La date de dépôt de la pièce est obligatoire.");
        }
        this.id = id;
        this.type = type;
        this.referenceFichier = referenceFichier.strip();
        this.dateDepot = dateDepot;
        this.statut = StatutPiece.DEPOSEE;
    }

    void valider() {
        if (statut != StatutPiece.DEPOSEE) {
            throw new InvariantMetierException(
                    "Seule une pièce déposée peut être validée (la pièce « " + type.libelle() + " » est " + statut + ").");
        }
        this.statut = StatutPiece.VALIDEE;
    }

    void refuser(String motif) {
        if (motif == null || motif.isBlank()) {
            throw new InvariantMetierException("Le motif du refus est obligatoire pour prévenir la famille.");
        }
        if (statut != StatutPiece.DEPOSEE) {
            throw new InvariantMetierException(
                    "Seule une pièce déposée peut être refusée (la pièce « " + type.libelle() + " » est " + statut + ").");
        }
        this.statut = StatutPiece.REFUSEE;
        this.motifRefus = motif.strip();
    }

    public PieceId id() {
        return id;
    }

    public TypePiece type() {
        return type;
    }

    public String referenceFichier() {
        return referenceFichier;
    }

    public LocalDate dateDepot() {
        return dateDepot;
    }

    public StatutPiece statut() {
        return statut;
    }

    public Optional<String> motifRefus() {
        return Optional.ofNullable(motifRefus);
    }

    public boolean estValidee() {
        return statut == StatutPiece.VALIDEE;
    }

    public boolean estRecevable() {
        return statut.estRecevable();
    }

    @Override
    public boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (!(autre instanceof PieceJustificative piece)) {
            return false;
        }
        return id.equals(piece.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "PieceJustificative[" + type + ", " + statut + ", id=" + id + "]";
    }
}
