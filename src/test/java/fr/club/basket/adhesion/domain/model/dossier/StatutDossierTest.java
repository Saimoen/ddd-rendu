package fr.club.basket.adhesion.domain.model.dossier;

import org.junit.jupiter.api.Test;

import static fr.club.basket.adhesion.domain.model.dossier.StatutDossier.COMPLET;
import static fr.club.basket.adhesion.domain.model.dossier.StatutDossier.EN_COURS;
import static fr.club.basket.adhesion.domain.model.dossier.StatutDossier.VALIDE;
import static org.assertj.core.api.Assertions.assertThat;

class StatutDossierTest {

    @Test
    void un_dossier_en_cours_ne_peut_que_devenir_complet() {
        assertThat(EN_COURS.peutPasserA(COMPLET)).isTrue();
        assertThat(EN_COURS.peutPasserA(VALIDE)).isFalse();
        assertThat(EN_COURS.peutPasserA(EN_COURS)).isFalse();
    }

    @Test
    void un_dossier_complet_ne_peut_que_devenir_valide() {
        assertThat(COMPLET.peutPasserA(VALIDE)).isTrue();
        assertThat(COMPLET.peutPasserA(EN_COURS)).isFalse();
        assertThat(COMPLET.peutPasserA(COMPLET)).isFalse();
    }

    @Test
    void un_dossier_valide_ne_change_plus_de_statut() {
        assertThat(VALIDE.peutPasserA(EN_COURS)).isFalse();
        assertThat(VALIDE.peutPasserA(COMPLET)).isFalse();
        assertThat(VALIDE.peutPasserA(VALIDE)).isFalse();
    }
}
