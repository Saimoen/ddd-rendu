package fr.club.basket.adhesion.domain.model.commun;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NomCompletTest {

    @Test
    void emma_martin_a_un_nom_complet_valide() {
        NomComplet emma = new NomComplet("  Emma ", " Martin  ");

        assertThat(emma.prenom()).isEqualTo("Emma");
        assertThat(emma.nom()).isEqualTo("Martin");
        assertThat(emma.affichage()).isEqualTo("Emma MARTIN");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void un_prenom_vide_est_refuse(String prenom) {
        assertThatThrownBy(() -> new NomComplet(prenom, "Martin"))
                .isInstanceOf(InvariantMetierException.class)
                .hasMessageContaining("prénom");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void un_nom_vide_est_refuse(String nom) {
        assertThatThrownBy(() -> new NomComplet("Paul", nom))
                .isInstanceOf(InvariantMetierException.class)
                .hasMessageContaining("nom");
    }

    @Test
    void deux_noms_identiques_aux_espaces_pres_sont_egaux() {
        assertThat(new NomComplet("Damien", "Durand")).isEqualTo(new NomComplet(" Damien", "Durand "));
    }
}
