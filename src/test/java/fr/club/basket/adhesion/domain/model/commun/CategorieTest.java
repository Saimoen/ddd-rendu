package fr.club.basket.adhesion.domain.model.commun;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CategorieTest {

    private static final Saison SAISON_2025_2026 = new Saison(2025, 2026);

    @Test
    void damien_12_ans_joue_en_u13() {
        DateNaissance damien = DateNaissance.le(2013, 4, 12);

        assertThat(Categorie.calculer(damien, SAISON_2025_2026)).isEqualTo(Categorie.U13);
    }

    @Test
    void emma_15_ans_joue_en_u17() {
        DateNaissance emma = DateNaissance.le(2010, 6, 20);

        assertThat(Categorie.calculer(emma, SAISON_2025_2026)).isEqualTo(Categorie.U17);
    }

    @Test
    void paul_9_ans_joue_en_u11() {
        DateNaissance paul = DateNaissance.le(2016, 2, 3);

        assertThat(Categorie.calculer(paul, SAISON_2025_2026)).isEqualTo(Categorie.U11);
    }

    @Test
    void la_categorie_change_d_une_saison_a_l_autre() {
        DateNaissance damien = DateNaissance.le(2013, 4, 12);

        assertThat(Categorie.calculer(damien, SAISON_2025_2026.suivante())).isEqualTo(Categorie.U15);
    }

    @Test
    void la_categorie_depend_de_l_annee_de_naissance_et_non_du_jour() {
        DateNaissance neEnJanvier = DateNaissance.le(2014, 1, 1);
        DateNaissance neEnDecembre = DateNaissance.le(2014, 12, 31);

        assertThat(Categorie.calculer(neEnJanvier, SAISON_2025_2026))
                .isEqualTo(Categorie.calculer(neEnDecembre, SAISON_2025_2026))
                .isEqualTo(Categorie.U13);
    }

    @ParameterizedTest(name = "né(e) en {0} → {1} en 2025-2026")
    @CsvSource({
            "2020, U7",
            "2019, U7",
            "2018, U9",
            "2017, U9",
            "2016, U11",
            "2015, U11",
            "2014, U13",
            "2013, U13",
            "2012, U15",
            "2011, U15",
            "2010, U17",
            "2009, U17",
            "2008, U20",
            "2007, U20",
            "2006, U20",
            "2005, SENIOR",
            "1980, SENIOR"
    })
    void chaque_annee_de_naissance_correspond_a_une_seule_categorie(int anneeNaissance, Categorie attendue) {
        DateNaissance dateNaissance = DateNaissance.le(anneeNaissance, 6, 15);

        assertThat(Categorie.calculer(dateNaissance, SAISON_2025_2026)).isEqualTo(attendue);
    }

    @Test
    void un_enfant_trop_jeune_ne_peut_pas_etre_licencie() {
        DateNaissance neEn2021 = DateNaissance.le(2021, 3, 1);

        assertThatThrownBy(() -> Categorie.calculer(neEn2021, SAISON_2025_2026))
                .isInstanceOf(InvariantMetierException.class)
                .hasMessageContaining("trop jeune");
    }

    @Test
    void seuls_les_seniors_ne_sont_pas_des_jeunes() {
        assertThat(Categorie.U20.estJeune()).isTrue();
        assertThat(Categorie.SENIOR.estJeune()).isFalse();
    }

    @Test
    void la_categorie_ne_peut_pas_etre_calculee_sans_saison() {
        DateNaissance paul = DateNaissance.le(2016, 2, 3);

        assertThatThrownBy(() -> Categorie.calculer(paul, null))
                .isInstanceOf(InvariantMetierException.class);
    }
}
