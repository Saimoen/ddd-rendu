package fr.club.basket.adhesion.domain.model.dossier;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PieceJustificativeTest {

    private static final LocalDate LE_15_SEPTEMBRE_2025 = LocalDate.of(2025, 9, 15);

    private PieceJustificative photoDeposee() {
        return new PieceJustificative(PieceId.nouveau(), TypePiece.PHOTO, "photo-damien.jpg", LE_15_SEPTEMBRE_2025);
    }

    @Test
    void une_piece_qui_vient_d_etre_deposee_attend_le_controle_du_club() {
        PieceJustificative photo = photoDeposee();

        assertThat(photo.statut()).isEqualTo(StatutPiece.DEPOSEE);
        assertThat(photo.estRecevable()).isTrue();
        assertThat(photo.estValidee()).isFalse();
    }

    @Test
    void une_piece_refusee_garde_le_motif_du_refus() {
        PieceJustificative photo = photoDeposee();

        photo.refuser("Photo floue");

        assertThat(photo.statut()).isEqualTo(StatutPiece.REFUSEE);
        assertThat(photo.motifRefus()).contains("Photo floue");
        assertThat(photo.estRecevable()).isFalse();
    }

    @Test
    void un_refus_sans_motif_est_interdit() {
        PieceJustificative photo = photoDeposee();

        assertThatThrownBy(() -> photo.refuser("  "))
                .isInstanceOf(InvariantMetierException.class)
                .hasMessageContaining("motif");
    }

    @Test
    void une_piece_deja_validee_ne_peut_pas_etre_refusee() {
        PieceJustificative photo = photoDeposee();
        photo.valider();

        assertThatThrownBy(() -> photo.refuser("Changement d'avis"))
                .isInstanceOf(InvariantMetierException.class);
    }

    @Test
    void une_piece_sans_fichier_est_refusee() {
        assertThatThrownBy(() -> new PieceJustificative(PieceId.nouveau(), TypePiece.PHOTO, " ", LE_15_SEPTEMBRE_2025))
                .isInstanceOf(InvariantMetierException.class)
                .hasMessageContaining("fichier");
    }

    @Test
    void deux_pieces_sont_identiques_si_elles_ont_le_meme_identifiant() {
        PieceId memeId = PieceId.nouveau();
        PieceJustificative versionDeposee = new PieceJustificative(memeId, TypePiece.PHOTO, "a.jpg", LE_15_SEPTEMBRE_2025);
        PieceJustificative versionValidee = new PieceJustificative(memeId, TypePiece.PHOTO, "a.jpg", LE_15_SEPTEMBRE_2025);
        versionValidee.valider();

        assertThat(versionDeposee).isEqualTo(versionValidee);
    }
}
