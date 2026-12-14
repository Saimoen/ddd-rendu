package fr.club.basket.adhesion.domain.model.adherent;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import fr.club.basket.adhesion.domain.model.commun.DateNaissance;
import fr.club.basket.adhesion.domain.model.commun.NomComplet;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Personne inscrite (ou en cours d'inscription) au club.
 * <p>
 * Invariant : un adhérent mineur a toujours un responsable légal.
 */
// 💡 Junior tip : l'adhérent référence son responsable légal par ResponsableLegalId,
// JAMAIS par l'objet ResponsableLegal. Les deux sont des aggregates distincts : garder
// seulement l'id empêche de modifier le parent « par la bande » via adherent.responsable().set…,
// et permet de charger un adhérent sans charger toute sa famille.
public class Adherent {

    private final AdherentId id;
    private final NomComplet nomComplet;
    private final DateNaissance dateNaissance;
    private ResponsableLegalId responsableLegalId;

    private Adherent(AdherentId id, NomComplet nomComplet, DateNaissance dateNaissance, ResponsableLegalId responsableLegalId) {
        this.id = id;
        this.nomComplet = nomComplet;
        this.dateNaissance = dateNaissance;
        this.responsableLegalId = responsableLegalId;
    }

    /**
     * Enregistre un adhérent mineur, obligatoirement rattaché à son responsable légal.
     */
    public static Adherent enregistrerMineur(AdherentId id, NomComplet nomComplet, DateNaissance dateNaissance,
                                             ResponsableLegalId responsableLegalId, LocalDate dateEnregistrement) {
        verifierIdentite(id, nomComplet, dateNaissance, dateEnregistrement);
        if (!dateNaissance.estMineurAu(dateEnregistrement)) {
            throw new InvariantMetierException(
                    nomComplet + " est majeur(e) au " + dateEnregistrement + " : utiliser l'enregistrement d'un majeur.");
        }
        if (responsableLegalId == null) {
            throw new InvariantMetierException(
                    nomComplet + " est mineur(e) : un responsable légal est obligatoire.");
        }
        return new Adherent(id, nomComplet, dateNaissance, responsableLegalId);
    }

    /**
     * Enregistre un adhérent majeur, qui s'inscrit lui-même.
     */
    public static Adherent enregistrerMajeur(AdherentId id, NomComplet nomComplet, DateNaissance dateNaissance,
                                             LocalDate dateEnregistrement) {
        verifierIdentite(id, nomComplet, dateNaissance, dateEnregistrement);
        if (dateNaissance.estMineurAu(dateEnregistrement)) {
            throw new InvariantMetierException(
                    nomComplet + " est mineur(e) au " + dateEnregistrement + " : un responsable légal est obligatoire.");
        }
        return new Adherent(id, nomComplet, dateNaissance, null);
    }

    /**
     * Le club rattache l'adhérent à un autre responsable légal (changement de garde, par exemple).
     */
    public void changerResponsableLegal(ResponsableLegalId nouveauResponsable) {
        if (nouveauResponsable == null) {
            throw new InvariantMetierException("Le nouveau responsable légal est obligatoire.");
        }
        this.responsableLegalId = nouveauResponsable;
    }

    public int ageAu(LocalDate date) {
        return dateNaissance.ageAu(date);
    }

    public boolean estMineurAu(LocalDate date) {
        return dateNaissance.estMineurAu(date);
    }

    private static void verifierIdentite(AdherentId id, NomComplet nomComplet, DateNaissance dateNaissance,
                                         LocalDate dateEnregistrement) {
        if (id == null) {
            throw new InvariantMetierException("L'identifiant de l'adhérent est obligatoire.");
        }
        if (nomComplet == null) {
            throw new InvariantMetierException("Le nom de l'adhérent est obligatoire.");
        }
        if (dateNaissance == null) {
            throw new InvariantMetierException("La date de naissance de l'adhérent est obligatoire.");
        }
        if (dateEnregistrement == null) {
            throw new InvariantMetierException("La date d'enregistrement de l'adhérent est obligatoire.");
        }
    }

    public AdherentId id() {
        return id;
    }

    public NomComplet nomComplet() {
        return nomComplet;
    }

    public DateNaissance dateNaissance() {
        return dateNaissance;
    }

    public Optional<ResponsableLegalId> responsableLegalId() {
        return Optional.ofNullable(responsableLegalId);
    }

    @Override
    public boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (!(autre instanceof Adherent adherent)) {
            return false;
        }
        return id.equals(adherent.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Adherent[" + nomComplet + ", né(e) le " + dateNaissance + ", id=" + id + "]";
    }
}
