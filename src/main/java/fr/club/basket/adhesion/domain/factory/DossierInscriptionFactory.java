package fr.club.basket.adhesion.domain.factory;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import fr.club.basket.adhesion.domain.model.adherent.Adherent;
import fr.club.basket.adhesion.domain.model.commun.Saison;
import fr.club.basket.adhesion.domain.model.dossier.DossierId;
import fr.club.basket.adhesion.domain.model.dossier.DossierInscription;
import fr.club.basket.adhesion.domain.model.dossier.TypePiece;
import fr.club.basket.adhesion.domain.repository.DossierInscriptionRepository;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

/**
 * Ouvre le dossier d'inscription d'un adhérent pour une saison.
 * <p>
 * Responsabilités :
 * <ul>
 *   <li>garantir qu'un adhérent n'a qu'un seul dossier par saison ;</li>
 *   <li>calculer la liste des pièces obligatoires selon que l'adhérent est mineur ou majeur.</li>
 * </ul>
 * L'âge est apprécié au premier jour de la saison (1er septembre) : un joueur qui fête ses
 * 18 ans en cours de saison fournit les pièces d'un mineur.
 */
// 💡 Junior tip : la factory existe parce que créer un dossier demande des informations que le
// dossier ne possède pas (l'âge de l'adhérent, les dossiers déjà existants). Plutôt que de
// donner au DossierInscription l'accès à un repository, on sort cette logique de création
// dans un objet dédié. Le dossier reste simple, et la règle « quelles pièces pour qui ? »
// est écrite à un seul endroit.
//
// 💡 Junior tip : la dépendance au repository arrive par le CONSTRUCTEUR (jamais @Autowired).
// La classe ne connaît pas Spring ; dans les tests, on lui passe un faux repository en mémoire.
public class DossierInscriptionFactory {

    private final DossierInscriptionRepository dossierInscriptionRepository;

    public DossierInscriptionFactory(DossierInscriptionRepository dossierInscriptionRepository) {
        if (dossierInscriptionRepository == null) {
            throw new IllegalArgumentException("Le DossierInscriptionRepository est obligatoire.");
        }
        this.dossierInscriptionRepository = dossierInscriptionRepository;
    }

    /**
     * Ouvre un nouveau dossier, au statut EN_COURS, pour l'adhérent et la saison donnés.
     */
    public DossierInscription ouvrirDossier(Adherent adherent, Saison saison) {
        if (adherent == null) {
            throw new InvariantMetierException("L'adhérent est obligatoire pour ouvrir un dossier d'inscription.");
        }
        if (saison == null) {
            throw new InvariantMetierException("La saison est obligatoire pour ouvrir un dossier d'inscription.");
        }
        if (dossierInscriptionRepository.existePourAdherentEtSaison(adherent.id(), saison)) {
            throw new InvariantMetierException(
                    adherent.nomComplet() + " a déjà un dossier d'inscription pour la saison " + saison + ".");
        }
        boolean mineur = adherent.estMineurAu(saison.dateDebut());
        if (mineur && adherent.responsableLegalId().isEmpty()) {
            throw new InvariantMetierException(
                    adherent.nomComplet() + " sera mineur(e) au début de la saison " + saison
                            + " : un responsable légal doit être rattaché avant d'ouvrir le dossier.");
        }
        return DossierInscription.ouvrir(DossierId.nouveau(), adherent.id(), saison, piecesObligatoires(mineur));
    }

    /**
     * Pièces obligatoires : PHOTO, plus AUTORISATION_PARENTALE et QUESTIONNAIRE_SANTE pour un
     * mineur, ou CERTIFICAT_MEDICAL pour un majeur.
     */
    public Set<TypePiece> piecesObligatoiresPour(Adherent adherent, Saison saison) {
        LocalDate debutSaison = saison.dateDebut();
        return piecesObligatoires(adherent.estMineurAu(debutSaison));
    }

    private static Set<TypePiece> piecesObligatoires(boolean mineur) {
        Set<TypePiece> pieces = EnumSet.of(TypePiece.PHOTO);
        if (mineur) {
            pieces.add(TypePiece.AUTORISATION_PARENTALE);
            pieces.add(TypePiece.QUESTIONNAIRE_SANTE);
        } else {
            pieces.add(TypePiece.CERTIFICAT_MEDICAL);
        }
        return pieces;
    }
}
