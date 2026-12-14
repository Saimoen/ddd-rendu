package fr.club.basket.adhesion.domain.model.commun;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmailTest {

    @Test
    void l_email_du_parent_est_normalise_en_minuscules() {
        Email email = new Email("  Parent.Martin@Exemple.FR ");

        assertThat(email.valeur()).isEqualTo("parent.martin@exemple.fr");
    }

    @Test
    void deux_emails_qui_ne_different_que_par_la_casse_sont_egaux() {
        assertThat(new Email("Damien@Club.fr")).isEqualTo(new Email("damien@club.fr"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"emma.martin@exemple.fr", "paul+basket@club-sportif.com", "r.durand@mail.co.uk"})
    void un_email_bien_forme_est_accepte(String saisie) {
        assertThat(new Email(saisie).valeur()).isEqualTo(saisie);
    }

    @ParameterizedTest
    @ValueSource(strings = {"emma.martin", "emma@", "@exemple.fr", "emma@exemple", "emma martin@exemple.fr", "emma@@exemple.fr"})
    void un_email_mal_forme_est_refuse(String saisie) {
        assertThatThrownBy(() -> new Email(saisie))
                .isInstanceOf(InvariantMetierException.class)
                .hasMessageContaining("n'est pas valide");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void un_email_absent_est_refuse(String saisie) {
        assertThatThrownBy(() -> new Email(saisie))
                .isInstanceOf(InvariantMetierException.class)
                .hasMessageContaining("obligatoire");
    }
}
