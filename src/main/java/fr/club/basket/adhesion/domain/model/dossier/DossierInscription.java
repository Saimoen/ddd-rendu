package fr.club.basket.adhesion.domain.model.dossier;

import fr.club.basket.adhesion.domain.event.DossierComplet;
import fr.club.basket.adhesion.domain.event.EvenementMetier;
import fr.club.basket.adhesion.domain.event.JoueurInscrit;
import fr.club.basket.adhesion.domain.event.PieceDeposee;
import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import fr.club.basket.adhesion.domain.model.adherent.AdherentId;
import fr.club.basket.adhesion.domain.model.commun.Saison;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Dossier d'inscription d'un adhérent pour une saison : aggregate root du core domain Adhésion.
 * <p>
 * Cycle de vie : la famille dépose les pièces obligatoires (EN_COURS → COMPLET),
 * le club contrôle chaque pièce puis valide le dossier (COMPLET → VALIDE).
 * <p>
 * La règle « un seul dossier par adhérent et par saison » porte sur plusieurs dossiers :
 * elle ne peut donc pas être vérifiée par un dossier seul. Elle est garantie à la création
 * par la {@code DossierInscriptionFactory}, qui interroge le repository.
 */
// 💡 Junior tip : l'aggregate root est la SEULE porte d'entrée de l'aggregate. On ne récupère
// jamais une PieceJustificative pour la modifier directement : on demande au dossier
// (deposerPiece, validerPiece, refuserPiece). Le dossier peut ainsi vérifier ses invariants
// (statut, pièces obligatoires) à chaque changement, et rester toujours cohérent.
//
// 💡 Junior tip : le dossier référence l'adhérent par son AdherentId, pas par l'objet Adherent.
// Adherent est un autre aggregate, avec son propre cycle de vie : le référencer par id évite
// de charger/modifier deux aggregates dans la même transaction et garde des frontières nettes.
public class DossierInscription {

    private final DossierId id;
    private final AdherentId adherentId;
    private final Saison saison;
    private final Set<TypePiece> piecesObligatoires;
    private final List<PieceJustificative> pieces = new ArrayList<>();
    private final List<EvenementMetier> evenements = new ArrayList<>();
    private StatutDossier statut;

    private DossierInscription(DossierId id, AdherentId adherentId, Saison saison, Set<TypePiece> piecesObligatoires) {
        this.id = id;
        this.adherentId = adherentId;
        this.saison = saison;
        this.piecesObligatoires = Collections.unmodifiableSet(EnumSet.copyOf(piecesObligatoires));
        this.statut = StatutDossier.EN_COURS;
    }

    /**
     * Ouvre un nouveau dossier, au statut EN_COURS, sans aucune pièce déposée.
     * <p>
     * La liste des pièces obligatoires dépend de l'âge de l'adhérent : elle est calculée par
     * la {@code DossierInscriptionFactory}, qui est le point d'entrée normal pour créer un dossier.
     */
    // 💡 Junior tip : une méthode de création nommée (« ouvrir ») plutôt qu'un constructeur public :
    // le code se lit comme le métier (« on ouvre un dossier ») et le constructeur reste privé.
    public static DossierInscription ouvrir(DossierId id, AdherentId adherentId, Saison saison,
                                            Set<TypePiece> piecesObligatoires) {
        if (id == null) {
            throw new InvariantMetierException("L'identifiant du dossier est obligatoire.");
        }
        if (adherentId == null) {
            throw new InvariantMetierException("Un dossier d'inscription concerne obligatoirement un adhérent.");
        }
        if (saison == null) {
            throw new InvariantMetierException("Un dossier d'inscription concerne obligatoirement une saison.");
        }
        if (piecesObligatoires == null || piecesObligatoires.isEmpty()) {
            throw new InvariantMetierException("Un dossier d'inscription doit exiger au moins une pièce justificative.");
        }
        if (!piecesObligatoires.contains(TypePiece.PHOTO)) {
            throw new InvariantMetierException("La photo d'identité est obligatoire dans tout dossier d'inscription.");
        }
        return new DossierInscription(id, adherentId, saison, piecesObligatoires);
    }

    /**
     * La famille dépose une pièce justificative. Si une pièce du même type avait déjà été
     * déposée (ou refusée), la nouvelle la remplace.
     *
     * @return l'identifiant de la pièce créée
     */
    public PieceId deposerPiece(TypePiece type, String referenceFichier, LocalDate dateDepot) {
        if (statut == StatutDossier.VALIDE) {
            throw new InvariantMetierException(
                    "Le dossier est déjà validé : il n'est plus possible d'y déposer de pièce.");
        }
        if (type == null) {
            throw new InvariantMetierException("Le type de la pièce déposée est obligatoire.");
        }
        if (!piecesObligatoires.contains(type)) {
            throw new InvariantMetierException(
                    "La pièce « " + type.libelle() + " » n'est pas demandée pour ce dossier.");
        }
        Optional<PieceJustificative> pieceExistante = pieceDeType(type);
        if (pieceExistante.isPresent() && pieceExistante.get().estValidee()) {
            throw new InvariantMetierException(
                    "La pièce « " + type.libelle() + " » a déjà été validée par le club : elle ne peut pas être remplacée.");
        }

        PieceJustificative nouvellePiece = new PieceJustificative(PieceId.nouveau(), type, referenceFichier, dateDepot);
        pieceExistante.ifPresent(pieces::remove);
        pieces.add(nouvellePiece);
        evenements.add(new PieceDeposee(id, nouvellePiece.id(), type, dateDepot));

        passerACompletSiToutesLesPiecesSontDeposees(dateDepot);
        return nouvellePiece.id();
    }

    /**
     * Le club contrôle une pièce et la déclare conforme.
     */
    public void validerPiece(PieceId pieceId) {
        verifierQueLeDossierEstModifiable();
        trouverPiece(pieceId).valider();
    }

    /**
     * Le club refuse une pièce non conforme ; la famille devra en déposer une nouvelle.
     * <p>
     * Le statut du dossier ne recule jamais (EN_COURS → COMPLET → VALIDE uniquement) :
     * un dossier COMPLET dont une pièce est refusée reste COMPLET, mais ne pourra pas être
     * validé tant qu'une nouvelle pièce n'aura pas été déposée puis validée.
     */
    public void refuserPiece(PieceId pieceId, String motif) {
        verifierQueLeDossierEstModifiable();
        trouverPiece(pieceId).refuser(motif);
    }

    /**
     * Le club valide le dossier : l'adhérent devient joueur inscrit pour la saison.
     */
    public void valider(LocalDate dateValidation) {
        if (dateValidation == null) {
            throw new InvariantMetierException("La date de validation du dossier est obligatoire.");
        }
        Set<TypePiece> piecesNonValidees = piecesObligatoiresNonValidees();
        if (!piecesNonValidees.isEmpty()) {
            throw new InvariantMetierException(
                    "Le dossier ne peut pas être validé : pièce(s) obligatoire(s) non validée(s) : "
                            + libelles(piecesNonValidees) + ".");
        }
        changerStatut(StatutDossier.VALIDE);
        evenements.add(new JoueurInscrit(id, adherentId, saison, dateValidation));
    }

    /**
     * Renvoie les événements métier survenus depuis le dernier appel, puis les oublie.
     */
    // 💡 Junior tip : le dossier ne publie pas lui-même ses événements (il ne connaît ni Spring
    // ni Kafka). Il les accumule ; la couche application les « tire » après avoir sauvegardé
    // le dossier, puis les publie. « pull » = on récupère ET on vide, pour ne jamais publier
    // deux fois le même événement.
    public List<EvenementMetier> pullEvenements() {
        List<EvenementMetier> evenementsATransmettre = List.copyOf(evenements);
        evenements.clear();
        return evenementsATransmettre;
    }

    /**
     * Pièces obligatoires pour lesquelles aucune pièce recevable (déposée ou validée) n'existe.
     */
    public Set<TypePiece> piecesManquantes() {
        return piecesObligatoires.stream()
                .filter(type -> pieceDeType(type).filter(PieceJustificative::estRecevable).isEmpty())
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(TypePiece.class)));
    }

    public Optional<PieceJustificative> pieceDeType(TypePiece type) {
        return pieces.stream().filter(piece -> piece.type() == type).findFirst();
    }

    public DossierId id() {
        return id;
    }

    public AdherentId adherentId() {
        return adherentId;
    }

    public Saison saison() {
        return saison;
    }

    public StatutDossier statut() {
        return statut;
    }

    public Set<TypePiece> piecesObligatoires() {
        return piecesObligatoires;
    }

    // 💡 Junior tip : on expose une vue NON modifiable de la liste. Sinon, n'importe qui pourrait
    // faire dossier.pieces().add(...) et contourner toutes les règles de deposerPiece().
    public List<PieceJustificative> pieces() {
        return Collections.unmodifiableList(pieces);
    }

    private void passerACompletSiToutesLesPiecesSontDeposees(LocalDate dateCompletude) {
        if (statut == StatutDossier.EN_COURS && piecesManquantes().isEmpty()) {
            changerStatut(StatutDossier.COMPLET);
            evenements.add(new DossierComplet(id, adherentId, saison, dateCompletude));
        }
    }

    private void changerStatut(StatutDossier cible) {
        if (!statut.peutPasserA(cible)) {
            throw new InvariantMetierException(
                    "Transition de statut interdite : " + statut + " → " + cible
                            + " (seules EN_COURS → COMPLET → VALIDE sont autorisées).");
        }
        this.statut = cible;
    }

    private void verifierQueLeDossierEstModifiable() {
        if (statut == StatutDossier.VALIDE) {
            throw new InvariantMetierException("Le dossier est déjà validé : ses pièces ne peuvent plus être modifiées.");
        }
    }

    private PieceJustificative trouverPiece(PieceId pieceId) {
        return pieces.stream()
                .filter(piece -> piece.id().equals(pieceId))
                .findFirst()
                .orElseThrow(() -> new InvariantMetierException(
                        "La pièce " + pieceId + " n'appartient pas au dossier " + id + "."));
    }

    private Set<TypePiece> piecesObligatoiresNonValidees() {
        return piecesObligatoires.stream()
                .filter(type -> pieceDeType(type).filter(PieceJustificative::estValidee).isEmpty())
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(TypePiece.class)));
    }

    private static String libelles(Set<TypePiece> types) {
        return types.stream().map(TypePiece::libelle).collect(Collectors.joining(", "));
    }

    @Override
    public boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (!(autre instanceof DossierInscription dossier)) {
            return false;
        }
        return id.equals(dossier.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "DossierInscription[" + id + ", saison " + saison + ", " + statut + "]";
    }
}
