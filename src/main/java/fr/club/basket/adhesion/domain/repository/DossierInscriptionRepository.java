package fr.club.basket.adhesion.domain.repository;

import fr.club.basket.adhesion.domain.model.adherent.AdherentId;
import fr.club.basket.adhesion.domain.model.commun.Saison;
import fr.club.basket.adhesion.domain.model.dossier.DossierId;
import fr.club.basket.adhesion.domain.model.dossier.DossierInscription;

import java.util.List;
import java.util.Optional;

/**
 * Collection de tous les dossiers d'inscription du club.
 */
// 💡 Junior tip : le domaine définit l'INTERFACE du repository, dans son propre langage
// (« trouver le dossier d'un adhérent pour une saison »). L'implémentation (JPA, JDBC, mémoire)
// vit dans la couche infrastructure et dépend du domaine, jamais l'inverse : c'est
// l'inversion de dépendance. On ne crée qu'un repository par aggregate root : jamais de
// PieceJustificativeRepository, puisqu'une pièce se charge toujours avec son dossier.
public interface DossierInscriptionRepository {

    void enregistrer(DossierInscription dossier);

    Optional<DossierInscription> trouverParId(DossierId id);

    Optional<DossierInscription> trouverParAdherentEtSaison(AdherentId adherentId, Saison saison);

    boolean existePourAdherentEtSaison(AdherentId adherentId, Saison saison);

    List<DossierInscription> trouverParSaison(Saison saison);
}
