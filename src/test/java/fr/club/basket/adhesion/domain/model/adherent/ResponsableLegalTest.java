package fr.club.basket.adhesion.domain.model.adherent;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import fr.club.basket.adhesion.domain.model.commun.Email;
import fr.club.basket.adhesion.domain.model.commun.NomComplet;
import fr.club.basket.adhesion.domain.model.commun.Telephone;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ResponsableLegalTest {

    private static final NomComplet MERE_DE_DAMIEN = new NomComplet("Claire", "Durand");

    @Test
    void la_mere_de_damien_est_enregistree_avec_ses_coordonnees() {
        ResponsableLegal mere = ResponsableLegal.enregistrer(ResponsableLegalId.nouveau(), MERE_DE_DAMIEN,
                new Email("Claire.Durand@Exemple.fr"), new Telephone("06 12 34 56 78"));

        assertThat(mere.email()).isEqualTo(new Email("claire.durand@exemple.fr"));
        assertThat(mere.telephone().affichage()).isEqualTo("06 12 34 56 78");
    }

    @Test
    void un_responsable_legal_sans_email_est_refuse() {
        assertThatThrownBy(() -> ResponsableLegal.enregistrer(ResponsableLegalId.nouveau(), MERE_DE_DAMIEN,
                null, new Telephone("0612345678")))
                .isInstanceOf(InvariantMetierException.class)
                .hasMessageContaining("e-mail");
    }

    @Test
    void un_responsable_legal_sans_telephone_est_refuse() {
        assertThatThrownBy(() -> ResponsableLegal.enregistrer(ResponsableLegalId.nouveau(), MERE_DE_DAMIEN,
                new Email("claire@exemple.fr"), null))
                .isInstanceOf(InvariantMetierException.class)
                .hasMessageContaining("téléphone");
    }

    @Test
    void le_responsable_legal_peut_changer_de_coordonnees() {
        ResponsableLegal mere = ResponsableLegal.enregistrer(ResponsableLegalId.nouveau(), MERE_DE_DAMIEN,
                new Email("claire@exemple.fr"), new Telephone("0612345678"));

        mere.changerCoordonnees(new Email("claire.durand@nouveau.fr"), new Telephone("07 98 76 54 32"));

        assertThat(mere.email().valeur()).isEqualTo("claire.durand@nouveau.fr");
        assertThat(mere.telephone().valeur()).isEqualTo("0798765432");
    }

    @Test
    void un_changement_de_coordonnees_incomplet_est_refuse_et_ne_modifie_rien() {
        ResponsableLegal mere = ResponsableLegal.enregistrer(ResponsableLegalId.nouveau(), MERE_DE_DAMIEN,
                new Email("claire@exemple.fr"), new Telephone("0612345678"));

        assertThatThrownBy(() -> mere.changerCoordonnees(new Email("nouveau@exemple.fr"), null))
                .isInstanceOf(InvariantMetierException.class);
        assertThat(mere.email().valeur()).isEqualTo("claire@exemple.fr");
    }
}
