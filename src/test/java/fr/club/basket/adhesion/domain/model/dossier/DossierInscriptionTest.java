package fr.club.basket.adhesion.domain.model.dossier;

import fr.club.basket.adhesion.domain.event.DossierComplet;
import fr.club.basket.adhesion.domain.event.JoueurInscrit;
import fr.club.basket.adhesion.domain.event.PieceDeposee;
import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import fr.club.basket.adhesion.domain.model.adherent.AdherentId;
import fr.club.basket.adhesion.domain.model.commun.Saison;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

import static fr.club.basket.adhesion.domain.model.dossier.TypePiece.AUTORISATION_PARENTALE;
import static fr.club.basket.adhesion.domain.model.dossier.TypePiece.CERTIFICAT_MEDICAL;
import static fr.club.basket.adhesion.domain.model.dossier.TypePiece.PHOTO;
import static fr.club.basket.adhesion.domain.model.dossier.TypePiece.QUESTIONNAIRE_SANTE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DossierInscriptionTest {

    private static final Saison SAISON_2025_2026 = new Saison(2025, 2026);
    private static final LocalDate LE_10_SEPTEMBRE = LocalDate.of(2025, 9, 10);
    private static final LocalDate LE_12_SEPTEMBRE = LocalDate.of(2025, 9, 12);
    private static final LocalDate LE_20_SEPTEMBRE = LocalDate.of(2025, 9, 20);

    /** Pièces exigées pour un mineur (Damien, Emma, Paul). */
    private static final Set<TypePiece> PIECES_MINEUR = EnumSet.of(PHOTO, AUTORISATION_PARENTALE, QUESTIONNAIRE_SANTE);
    /** Pièces exigées pour un majeur. */
    private static final Set<TypePiece> PIECES_MAJEUR = EnumSet.of(PHOTO, CERTIFICAT_MEDICAL);

    private static DossierInscription nouveauDossier(Set<TypePiece> piecesObligatoires) {
        return DossierInscription.ouvrir(DossierId.nouveau(), AdherentId.nouveau(), SAISON_2025_2026, piecesObligatoires);
    }

    private static void deposerToutesLesPieces(DossierInscription dossier) {
        dossier.piecesObligatoires().forEach(type -> dossier.deposerPiece(type, type.name().toLowerCase() + ".pdf", LE_10_SEPTEMBRE));
    }

    private static void validerToutesLesPieces(DossierInscription dossier) {
        dossier.pieces().forEach(piece -> dossier.validerPiece(piece.id()));
    }

    @Nested
    class Exemples_de_l_example_mapping {

        @Test
        void damien_12_ans_a_depose_et_fait_valider_toutes_ses_pieces_son_dossier_est_valide() {
            DossierInscription dossierDamien = nouveauDossier(PIECES_MINEUR);

            dossierDamien.deposerPiece(PHOTO, "photo-damien.jpg", LE_10_SEPTEMBRE);
            dossierDamien.deposerPiece(AUTORISATION_PARENTALE, "autorisation-damien.pdf", LE_10_SEPTEMBRE);
            dossierDamien.deposerPiece(QUESTIONNAIRE_SANTE, "questionnaire-damien.pdf", LE_12_SEPTEMBRE);
            validerToutesLesPieces(dossierDamien);
            dossierDamien.valider(LE_20_SEPTEMBRE);

            assertThat(dossierDamien.statut()).isEqualTo(StatutDossier.VALIDE);
        }

        @Test
        void emma_15_ans_n_a_depose_aucun_document_son_dossier_reste_en_attente() {
            DossierInscription dossierEmma = nouveauDossier(PIECES_MINEUR);

            assertThat(dossierEmma.statut()).isEqualTo(StatutDossier.EN_COURS);
            assertThat(dossierEmma.pieces()).isEmpty();
            assertThat(dossierEmma.piecesManquantes()).containsExactlyInAnyOrder(PHOTO, AUTORISATION_PARENTALE, QUESTIONNAIRE_SANTE);
        }

        @Test
        void emma_15_ans_sans_aucun_document_ne_peut_pas_etre_inscrite() {
            DossierInscription dossierEmma = nouveauDossier(PIECES_MINEUR);

            assertThatThrownBy(() -> dossierEmma.valider(LE_20_SEPTEMBRE))
                    .isInstanceOf(InvariantMetierException.class)
                    .hasMessageContaining("non validée");
            assertThat(dossierEmma.statut()).isEqualTo(StatutDossier.EN_COURS);
        }

        @Test
        void paul_9_ans_a_depose_toutes_ses_pieces_son_dossier_est_complet_et_attend_le_controle_du_club() {
            DossierInscription dossierPaul = nouveauDossier(PIECES_MINEUR);

            deposerToutesLesPieces(dossierPaul);

            assertThat(dossierPaul.statut()).isEqualTo(StatutDossier.COMPLET);
            assertThat(dossierPaul.piecesManquantes()).isEmpty();
            assertThatThrownBy(() -> dossierPaul.valider(LE_20_SEPTEMBRE))
                    .isInstanceOf(InvariantMetierException.class)
                    .hasMessageContaining("non validée");
        }
    }

    @Nested
    class Ouverture_du_dossier {

        @Test
        void un_nouveau_dossier_est_en_cours_et_sans_piece() {
            DossierInscription dossier = nouveauDossier(PIECES_MAJEUR);

            assertThat(dossier.statut()).isEqualTo(StatutDossier.EN_COURS);
            assertThat(dossier.saison()).isEqualTo(SAISON_2025_2026);
            assertThat(dossier.pullEvenements()).isEmpty();
        }

        @Test
        void un_dossier_sans_photo_obligatoire_ne_peut_pas_etre_ouvert() {
            assertThatThrownBy(() -> nouveauDossier(EnumSet.of(CERTIFICAT_MEDICAL)))
                    .isInstanceOf(InvariantMetierException.class)
                    .hasMessageContaining("photo");
        }

        @Test
        void un_dossier_sans_adherent_ne_peut_pas_etre_ouvert() {
            assertThatThrownBy(() -> DossierInscription.ouvrir(DossierId.nouveau(), null, SAISON_2025_2026, PIECES_MAJEUR))
                    .isInstanceOf(InvariantMetierException.class)
                    .hasMessageContaining("adhérent");
        }

        @Test
        void un_dossier_sans_saison_ne_peut_pas_etre_ouvert() {
            assertThatThrownBy(() -> DossierInscription.ouvrir(DossierId.nouveau(), AdherentId.nouveau(), null, PIECES_MAJEUR))
                    .isInstanceOf(InvariantMetierException.class)
                    .hasMessageContaining("saison");
        }
    }

    @Nested
    class Depot_des_pieces {

        @Test
        void deposer_une_piece_l_ajoute_au_dossier_au_statut_deposee() {
            DossierInscription dossier = nouveauDossier(PIECES_MAJEUR);

            PieceId photoId = dossier.deposerPiece(PHOTO, "photo.jpg", LE_10_SEPTEMBRE);

            assertThat(dossier.pieces()).singleElement().satisfies(piece -> {
                assertThat(piece.id()).isEqualTo(photoId);
                assertThat(piece.statut()).isEqualTo(StatutPiece.DEPOSEE);
            });
            assertThat(dossier.statut()).isEqualTo(StatutDossier.EN_COURS);
        }

        @Test
        void le_dossier_devient_complet_quand_toutes_les_pieces_obligatoires_sont_deposees() {
            DossierInscription dossier = nouveauDossier(PIECES_MAJEUR);

            dossier.deposerPiece(PHOTO, "photo.jpg", LE_10_SEPTEMBRE);
            assertThat(dossier.statut()).isEqualTo(StatutDossier.EN_COURS);

            dossier.deposerPiece(CERTIFICAT_MEDICAL, "certificat.pdf", LE_12_SEPTEMBRE);
            assertThat(dossier.statut()).isEqualTo(StatutDossier.COMPLET);
        }

        @Test
        void on_ne_peut_pas_deposer_de_piece_dans_un_dossier_valide() {
            DossierInscription dossier = nouveauDossier(PIECES_MAJEUR);
            deposerToutesLesPieces(dossier);
            validerToutesLesPieces(dossier);
            dossier.valider(LE_20_SEPTEMBRE);

            assertThatThrownBy(() -> dossier.deposerPiece(PHOTO, "nouvelle-photo.jpg", LE_20_SEPTEMBRE))
                    .isInstanceOf(InvariantMetierException.class)
                    .hasMessageContaining("déjà validé");
        }

        @Test
        void un_majeur_ne_depose_pas_d_autorisation_parentale() {
            DossierInscription dossierMajeur = nouveauDossier(PIECES_MAJEUR);

            assertThatThrownBy(() -> dossierMajeur.deposerPiece(AUTORISATION_PARENTALE, "autorisation.pdf", LE_10_SEPTEMBRE))
                    .isInstanceOf(InvariantMetierException.class)
                    .hasMessageContaining("n'est pas demandée");
        }

        @Test
        void redeposer_une_piece_remplace_la_precedente() {
            DossierInscription dossier = nouveauDossier(PIECES_MAJEUR);
            PieceId premierePhoto = dossier.deposerPiece(PHOTO, "photo-floue.jpg", LE_10_SEPTEMBRE);

            PieceId secondePhoto = dossier.deposerPiece(PHOTO, "photo-nette.jpg", LE_12_SEPTEMBRE);

            assertThat(dossier.pieces()).singleElement().satisfies(piece -> {
                assertThat(piece.id()).isEqualTo(secondePhoto).isNotEqualTo(premierePhoto);
                assertThat(piece.referenceFichier()).isEqualTo("photo-nette.jpg");
            });
        }

        @Test
        void une_piece_deja_validee_ne_peut_pas_etre_remplacee() {
            DossierInscription dossier = nouveauDossier(PIECES_MAJEUR);
            PieceId photo = dossier.deposerPiece(PHOTO, "photo.jpg", LE_10_SEPTEMBRE);
            dossier.validerPiece(photo);

            assertThatThrownBy(() -> dossier.deposerPiece(PHOTO, "autre-photo.jpg", LE_12_SEPTEMBRE))
                    .isInstanceOf(InvariantMetierException.class)
                    .hasMessageContaining("déjà été validée");
        }

        @Test
        void les_pieces_ne_peuvent_pas_etre_modifiees_sans_passer_par_le_dossier() {
            DossierInscription dossier = nouveauDossier(PIECES_MAJEUR);
            dossier.deposerPiece(PHOTO, "photo.jpg", LE_10_SEPTEMBRE);

            assertThatThrownBy(() -> dossier.pieces().clear())
                    .isInstanceOf(UnsupportedOperationException.class);
            assertThatThrownBy(() -> dossier.piecesObligatoires().remove(CERTIFICAT_MEDICAL))
                    .isInstanceOf(UnsupportedOperationException.class);
        }

        @Test
        void on_ne_peut_pas_valider_une_piece_d_un_autre_dossier() {
            DossierInscription dossierDamien = nouveauDossier(PIECES_MINEUR);
            DossierInscription dossierPaul = nouveauDossier(PIECES_MINEUR);
            PieceId photoDePaul = dossierPaul.deposerPiece(PHOTO, "photo-paul.jpg", LE_10_SEPTEMBRE);

            assertThatThrownBy(() -> dossierDamien.validerPiece(photoDePaul))
                    .isInstanceOf(InvariantMetierException.class)
                    .hasMessageContaining("n'appartient pas");
        }
    }

    @Nested
    class Validation_du_dossier {

        @Test
        void un_dossier_ne_peut_pas_etre_valide_sans_certificat() {
            DossierInscription dossierMajeur = nouveauDossier(PIECES_MAJEUR);
            PieceId photo = dossierMajeur.deposerPiece(PHOTO, "photo.jpg", LE_10_SEPTEMBRE);
            dossierMajeur.validerPiece(photo);

            assertThatThrownBy(() -> dossierMajeur.valider(LE_20_SEPTEMBRE))
                    .isInstanceOf(InvariantMetierException.class)
                    .hasMessageContaining(CERTIFICAT_MEDICAL.libelle());
            assertThat(dossierMajeur.statut()).isEqualTo(StatutDossier.EN_COURS);
        }

        @Test
        void un_dossier_complet_ne_peut_pas_etre_valide_tant_qu_une_piece_n_est_pas_controlee() {
            DossierInscription dossier = nouveauDossier(PIECES_MAJEUR);
            PieceId photo = dossier.deposerPiece(PHOTO, "photo.jpg", LE_10_SEPTEMBRE);
            dossier.deposerPiece(CERTIFICAT_MEDICAL, "certificat.pdf", LE_10_SEPTEMBRE);
            dossier.validerPiece(photo);

            assertThatThrownBy(() -> dossier.valider(LE_20_SEPTEMBRE))
                    .isInstanceOf(InvariantMetierException.class)
                    .hasMessageContaining(CERTIFICAT_MEDICAL.libelle());
            assertThat(dossier.statut()).isEqualTo(StatutDossier.COMPLET);
        }

        @Test
        void une_piece_refusee_bloque_la_validation_jusqu_a_un_nouveau_depot() {
            DossierInscription dossier = nouveauDossier(PIECES_MAJEUR);
            deposerToutesLesPieces(dossier);
            PieceId certificat = dossier.pieceDeType(CERTIFICAT_MEDICAL).orElseThrow().id();
            dossier.validerPiece(dossier.pieceDeType(PHOTO).orElseThrow().id());

            dossier.refuserPiece(certificat, "Certificat non signé");

            assertThat(dossier.statut()).isEqualTo(StatutDossier.COMPLET);
            assertThat(dossier.piecesManquantes()).containsExactly(CERTIFICAT_MEDICAL);
            assertThatThrownBy(() -> dossier.valider(LE_20_SEPTEMBRE)).isInstanceOf(InvariantMetierException.class);

            PieceId nouveauCertificat = dossier.deposerPiece(CERTIFICAT_MEDICAL, "certificat-signe.pdf", LE_20_SEPTEMBRE);
            dossier.validerPiece(nouveauCertificat);
            dossier.valider(LE_20_SEPTEMBRE);

            assertThat(dossier.statut()).isEqualTo(StatutDossier.VALIDE);
        }

        @Test
        void un_dossier_valide_ne_peut_pas_etre_valide_une_seconde_fois() {
            DossierInscription dossier = nouveauDossier(PIECES_MAJEUR);
            deposerToutesLesPieces(dossier);
            validerToutesLesPieces(dossier);
            dossier.valider(LE_20_SEPTEMBRE);

            assertThatThrownBy(() -> dossier.valider(LE_20_SEPTEMBRE))
                    .isInstanceOf(InvariantMetierException.class)
                    .hasMessageContaining("Transition de statut interdite");
        }

        @Test
        void les_pieces_d_un_dossier_valide_ne_peuvent_plus_etre_refusees() {
            DossierInscription dossier = nouveauDossier(PIECES_MAJEUR);
            deposerToutesLesPieces(dossier);
            validerToutesLesPieces(dossier);
            dossier.valider(LE_20_SEPTEMBRE);
            PieceId photo = dossier.pieceDeType(PHOTO).orElseThrow().id();

            assertThatThrownBy(() -> dossier.refuserPiece(photo, "Erreur"))
                    .isInstanceOf(InvariantMetierException.class)
                    .hasMessageContaining("déjà validé");
        }
    }

    @Nested
    class Evenements_metier {

        @Test
        void deposer_une_piece_enregistre_l_evenement_piece_deposee() {
            DossierInscription dossier = nouveauDossier(PIECES_MAJEUR);

            PieceId photo = dossier.deposerPiece(PHOTO, "photo.jpg", LE_10_SEPTEMBRE);

            assertThat(dossier.pullEvenements())
                    .containsExactly(new PieceDeposee(dossier.id(), photo, PHOTO, LE_10_SEPTEMBRE));
        }

        @Test
        void la_derniere_piece_obligatoire_declenche_l_evenement_dossier_complet() {
            DossierInscription dossier = nouveauDossier(PIECES_MAJEUR);
            dossier.deposerPiece(PHOTO, "photo.jpg", LE_10_SEPTEMBRE);
            dossier.pullEvenements();

            dossier.deposerPiece(CERTIFICAT_MEDICAL, "certificat.pdf", LE_12_SEPTEMBRE);

            assertThat(dossier.pullEvenements())
                    .hasSize(2)
                    .last()
                    .isEqualTo(new DossierComplet(dossier.id(), dossier.adherentId(), SAISON_2025_2026, LE_12_SEPTEMBRE));
        }

        @Test
        void l_evenement_dossier_complet_n_est_emis_qu_une_seule_fois() {
            DossierInscription dossier = nouveauDossier(PIECES_MAJEUR);
            deposerToutesLesPieces(dossier);

            dossier.deposerPiece(PHOTO, "photo-plus-recente.jpg", LE_12_SEPTEMBRE);

            assertThat(dossier.pullEvenements())
                    .filteredOn(DossierComplet.class::isInstance)
                    .hasSize(1);
        }

        @Test
        void valider_le_dossier_enregistre_l_evenement_joueur_inscrit() {
            DossierInscription dossier = nouveauDossier(PIECES_MAJEUR);
            deposerToutesLesPieces(dossier);
            validerToutesLesPieces(dossier);
            dossier.pullEvenements();

            dossier.valider(LE_20_SEPTEMBRE);

            assertThat(dossier.pullEvenements())
                    .containsExactly(new JoueurInscrit(dossier.id(), dossier.adherentId(), SAISON_2025_2026, LE_20_SEPTEMBRE));
        }

        @Test
        void les_evenements_ne_sont_recuperes_qu_une_seule_fois() {
            DossierInscription dossier = nouveauDossier(PIECES_MAJEUR);
            dossier.deposerPiece(PHOTO, "photo.jpg", LE_10_SEPTEMBRE);

            assertThat(dossier.pullEvenements()).hasSize(1);
            assertThat(dossier.pullEvenements()).isEmpty();
        }

        @Test
        void une_operation_refusee_n_enregistre_aucun_evenement() {
            DossierInscription dossier = nouveauDossier(PIECES_MAJEUR);

            assertThatThrownBy(() -> dossier.deposerPiece(AUTORISATION_PARENTALE, "autorisation.pdf", LE_10_SEPTEMBRE))
                    .isInstanceOf(InvariantMetierException.class);

            assertThat(dossier.pullEvenements()).isEmpty();
        }
    }
}
