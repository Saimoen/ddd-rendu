package fr.club.basket.adhesion.domain.model.adherent;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import fr.club.basket.adhesion.domain.model.commun.Email;
import fr.club.basket.adhesion.domain.model.commun.NomComplet;
import fr.club.basket.adhesion.domain.model.commun.Telephone;

import java.util.Objects;

/**
 * Parent ou tuteur qui inscrit un adhérent mineur et reçoit les communications du club.
 * <p>
 * Aggregate root à part entière : un même responsable légal peut inscrire plusieurs enfants
 * (une fratrie), et ses coordonnées évoluent indépendamment des adhérents.
 */
// 💡 Junior tip : pourquoi un aggregate séparé plutôt qu'un objet DANS Adherent ?
// Si le parent de deux frères change d'e-mail, on le modifie une seule fois ici.
// S'il était copié dans chaque Adherent, il faudrait modifier deux aggregates à la fois
// (et risquer qu'ils divergent). La règle : un aggregate = une frontière de cohérence.
public class ResponsableLegal {

    private final ResponsableLegalId id;
    private final NomComplet nomComplet;
    private Email email;
    private Telephone telephone;

    private ResponsableLegal(ResponsableLegalId id, NomComplet nomComplet, Email email, Telephone telephone) {
        this.id = id;
        this.nomComplet = nomComplet;
        this.email = email;
        this.telephone = telephone;
    }

    public static ResponsableLegal enregistrer(ResponsableLegalId id, NomComplet nomComplet, Email email, Telephone telephone) {
        if (id == null) {
            throw new InvariantMetierException("L'identifiant du responsable légal est obligatoire.");
        }
        if (nomComplet == null) {
            throw new InvariantMetierException("Le nom du responsable légal est obligatoire.");
        }
        verifierCoordonnees(email, telephone);
        return new ResponsableLegal(id, nomComplet, email, telephone);
    }

    /**
     * Le responsable légal communique de nouvelles coordonnées au club.
     */
    public void changerCoordonnees(Email nouvelEmail, Telephone nouveauTelephone) {
        verifierCoordonnees(nouvelEmail, nouveauTelephone);
        this.email = nouvelEmail;
        this.telephone = nouveauTelephone;
    }

    private static void verifierCoordonnees(Email email, Telephone telephone) {
        if (email == null) {
            throw new InvariantMetierException("L'e-mail du responsable légal est obligatoire pour recevoir les convocations.");
        }
        if (telephone == null) {
            throw new InvariantMetierException("Le téléphone du responsable légal est obligatoire pour être joint en cas d'urgence.");
        }
    }

    public ResponsableLegalId id() {
        return id;
    }

    public NomComplet nomComplet() {
        return nomComplet;
    }

    public Email email() {
        return email;
    }

    public Telephone telephone() {
        return telephone;
    }

    @Override
    public boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (!(autre instanceof ResponsableLegal responsable)) {
            return false;
        }
        return id.equals(responsable.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "ResponsableLegal[" + nomComplet + ", id=" + id + "]";
    }
}
