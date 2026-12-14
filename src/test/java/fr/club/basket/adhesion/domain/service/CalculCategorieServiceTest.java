package fr.club.basket.adhesion.domain.service;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import fr.club.basket.adhesion.domain.model.adherent.Adherent;
import fr.club.basket.adhesion.domain.model.adherent.AdherentId;
import fr.club.basket.adhesion.domain.model.adherent.ResponsableLegalId;
import fr.club.basket.adhesion.domain.model.commun.Categorie;
import fr.club.basket.adhesion.domain.model.commun.DateNaissance;
import fr.club.basket.adhesion.domain.model.commun.NomComplet;
import fr.club.basket.adhesion.domain.model.commun.Saison;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CalculCategorieServiceTest {

    private static final Saison SAISON_2025_2026 = new Saison(2025, 2026);
    private static final LocalDate LE_5_SEPTEMBRE = LocalDate.of(2025, 9, 5);

    private final CalculCategorieService calculCategorie = new CalculCategorieService();

    private static Adherent mineur(String prenom, DateNaissance dateNaissance) {
        return Adherent.enregistrerMineur(AdherentId.nouveau(), new NomComplet(prenom, "Test"), dateNaissance,
                ResponsableLegalId.nouveau(), LE_5_SEPTEMBRE);
    }

    @Test
    void damien_12_ans_joue_en_u13_cette_saison() {
        Adherent damien = mineur("Damien", DateNaissance.le(2013, 4, 12));

        assertThat(calculCategorie.categoriePour(damien, SAISON_2025_2026)).isEqualTo(Categorie.U13);
    }

    @Test
    void emma_15_ans_joue_en_u17_cette_saison() {
        Adherent emma = mineur("Emma", DateNaissance.le(2010, 6, 20));

        assertThat(calculCategorie.categoriePour(emma, SAISON_2025_2026)).isEqualTo(Categorie.U17);
    }

    @Test
    void paul_9_ans_joue_en_u11_cette_saison() {
        Adherent paul = mineur("Paul", DateNaissance.le(2016, 2, 3));

        assertThat(calculCategorie.categoriePour(paul, SAISON_2025_2026)).isEqualTo(Categorie.U11);
    }

    @Test
    void la_categorie_courante_se_deduit_de_la_date_du_jour() {
        Adherent paul = mineur("Paul", DateNaissance.le(2016, 2, 3));

        assertThat(calculCategorie.categorieAu(paul, LocalDate.of(2026, 3, 1))).isEqualTo(Categorie.U11);
        assertThat(calculCategorie.categorieAu(paul, LocalDate.of(2027, 9, 1))).isEqualTo(Categorie.U13);
    }

    @Test
    void un_joueur_majeur_de_27_ans_joue_en_senior() {
        Adherent senior = Adherent.enregistrerMajeur(AdherentId.nouveau(), new NomComplet("Lucas", "Petit"),
                DateNaissance.le(1998, 11, 2), LE_5_SEPTEMBRE);

        assertThat(calculCategorie.categoriePour(senior, SAISON_2025_2026)).isEqualTo(Categorie.SENIOR);
    }

    @Test
    void la_categorie_ne_peut_pas_etre_calculee_sans_adherent() {
        assertThatThrownBy(() -> calculCategorie.categoriePour(null, SAISON_2025_2026))
                .isInstanceOf(InvariantMetierException.class);
    }
}
