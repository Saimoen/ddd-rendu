package fr.club.basket.adhesion.domain.model.commun;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DateNaissanceTest {

    private static final LocalDate DEBUT_INSCRIPTIONS_2025 = LocalDate.of(2025, 10, 1);

    @Test
    void damien_ne_le_12_avril_2013_a_12_ans_a_la_rentree_2025() {
        DateNaissance damien = DateNaissance.le(2013, 4, 12);

        assertThat(damien.ageAu(DEBUT_INSCRIPTIONS_2025)).isEqualTo(12);
        assertThat(damien.estMineurAu(DEBUT_INSCRIPTIONS_2025)).isTrue();
    }

    @Test
    void l_age_n_augmente_qu_au_jour_de_l_anniversaire() {
        DateNaissance emma = DateNaissance.le(2010, 6, 20);

        assertThat(emma.ageAu(LocalDate.of(2025, 6, 19))).isEqualTo(14);
        assertThat(emma.ageAu(LocalDate.of(2025, 6, 20))).isEqualTo(15);
    }

    @Test
    void un_adulte_de_18_ans_n_est_plus_mineur() {
        DateNaissance adulte = DateNaissance.le(2007, 10, 1);

        assertThat(adulte.estMineurAu(DEBUT_INSCRIPTIONS_2025)).isFalse();
    }

    @Test
    void une_date_de_naissance_dans_le_futur_est_refusee() {
        assertThatThrownBy(() -> new DateNaissance(LocalDate.now().plusDays(1)))
                .isInstanceOf(InvariantMetierException.class)
                .hasMessageContaining("dans le passé");
    }

    @Test
    void une_date_de_naissance_aujourd_hui_est_refusee() {
        assertThatThrownBy(() -> new DateNaissance(LocalDate.now()))
                .isInstanceOf(InvariantMetierException.class);
    }

    @Test
    void une_date_de_naissance_absente_est_refusee() {
        assertThatThrownBy(() -> new DateNaissance(null))
                .isInstanceOf(InvariantMetierException.class)
                .hasMessageContaining("obligatoire");
    }

    @Test
    void on_ne_peut_pas_calculer_un_age_avant_la_naissance() {
        DateNaissance paul = DateNaissance.le(2016, 2, 3);

        assertThatThrownBy(() -> paul.ageAu(LocalDate.of(2015, 1, 1)))
                .isInstanceOf(InvariantMetierException.class);
    }
}
