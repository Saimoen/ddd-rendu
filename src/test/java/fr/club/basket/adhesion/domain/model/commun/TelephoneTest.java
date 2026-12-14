package fr.club.basket.adhesion.domain.model.commun;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TelephoneTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "0612345678",
            "06 12 34 56 78",
            "06.12.34.56.78",
            "06-12-34-56-78",
            "+33 6 12 34 56 78",
            "+33612345678",
            "0033612345678"
    })
    void toutes_les_saisies_courantes_d_un_mobile_francais_sont_acceptees(String saisie) {
        assertThat(new Telephone(saisie).valeur()).isEqualTo("0612345678");
    }

    @Test
    void un_numero_fixe_francais_est_accepte() {
        assertThat(new Telephone("01 23 45 67 89").valeur()).isEqualTo("0123456789");
    }

    @Test
    void le_numero_s_affiche_par_paires_de_chiffres() {
        assertThat(new Telephone("+33612345678").affichage()).isEqualTo("06 12 34 56 78");
    }

    @Test
    void deux_saisies_du_meme_numero_sont_egales() {
        assertThat(new Telephone("+33 6 12 34 56 78")).isEqualTo(new Telephone("06.12.34.56.78"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "061234567",       // 9 chiffres
            "06123456789",     // 11 chiffres
            "0012345678",      // indicatif 00 invalide
            "+44 7911 123456", // numéro britannique
            "06 12 AB 56 78"   // lettres
    })
    void un_numero_qui_n_est_pas_francais_est_refuse(String saisie) {
        assertThatThrownBy(() -> new Telephone(saisie))
                .isInstanceOf(InvariantMetierException.class)
                .hasMessageContaining("n'est pas un numéro de téléphone français valide");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void un_numero_absent_est_refuse(String saisie) {
        assertThatThrownBy(() -> new Telephone(saisie))
                .isInstanceOf(InvariantMetierException.class)
                .hasMessageContaining("obligatoire");
    }
}
