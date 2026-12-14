package fr.club.basket.adhesion.domain.model.commun;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SaisonTest {

    @Test
    void une_saison_couvre_deux_annees_consecutives() {
        Saison saison = new Saison(2025, 2026);

        assertThat(saison.libelle()).isEqualTo("2025-2026");
        assertThat(saison.dateDebut()).isEqualTo(LocalDate.of(2025, 9, 1));
        assertThat(saison.dateFin()).isEqualTo(LocalDate.of(2026, 6, 30));
    }

    @Test
    void une_saison_2025_2027_est_refusee() {
        assertThatThrownBy(() -> new Saison(2025, 2027))
                .isInstanceOf(InvariantMetierException.class)
                .hasMessageContaining("deux années consécutives");
    }

    @Test
    void une_saison_a_l_envers_est_refusee() {
        assertThatThrownBy(() -> new Saison(2026, 2025))
                .isInstanceOf(InvariantMetierException.class);
    }

    @Test
    void en_octobre_2025_la_saison_courante_est_2025_2026() {
        assertThat(Saison.courante(LocalDate.of(2025, 10, 15))).isEqualTo(new Saison(2025, 2026));
    }

    @Test
    void en_mars_2026_on_est_toujours_dans_la_saison_2025_2026() {
        assertThat(Saison.courante(LocalDate.of(2026, 3, 1))).isEqualTo(new Saison(2025, 2026));
    }

    @Test
    void le_30_juin_2026_est_le_dernier_jour_de_la_saison_2025_2026() {
        assertThat(Saison.courante(LocalDate.of(2026, 6, 30))).isEqualTo(new Saison(2025, 2026));
    }

    @Test
    void le_1er_septembre_2025_ouvre_la_saison_2025_2026() {
        assertThat(Saison.courante(LocalDate.of(2025, 9, 1))).isEqualTo(new Saison(2025, 2026));
    }

    @Test
    void pendant_l_intersaison_on_s_inscrit_pour_la_saison_qui_arrive() {
        assertThat(Saison.courante(LocalDate.of(2025, 7, 1))).isEqualTo(new Saison(2025, 2026));
        assertThat(Saison.courante(LocalDate.of(2025, 8, 31))).isEqualTo(new Saison(2025, 2026));
    }

    @Test
    void deux_saisons_de_memes_annees_sont_egales() {
        assertThat(Saison.commencantEn(2025)).isEqualTo(new Saison(2025, 2026));
        assertThat(Saison.commencantEn(2025).suivante()).isEqualTo(new Saison(2026, 2027));
    }
}
