package fr.club.basket.adhesion.domain.model.adherent;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import fr.club.basket.adhesion.domain.model.commun.DateNaissance;
import fr.club.basket.adhesion.domain.model.commun.NomComplet;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AdherentTest {

    private static final LocalDate LE_5_SEPTEMBRE = LocalDate.of(2025, 9, 5);
    private static final NomComplet DAMIEN = new NomComplet("Damien", "Durand");
    private static final DateNaissance NE_LE_12_AVRIL_2013 = DateNaissance.le(2013, 4, 12);

    @Test
    void damien_12_ans_est_enregistre_avec_son_responsable_legal() {
        ResponsableLegalId mereDeDamien = ResponsableLegalId.nouveau();

        Adherent damien = Adherent.enregistrerMineur(AdherentId.nouveau(), DAMIEN, NE_LE_12_AVRIL_2013, mereDeDamien, LE_5_SEPTEMBRE);

        assertThat(damien.responsableLegalId()).contains(mereDeDamien);
        assertThat(damien.ageAu(LE_5_SEPTEMBRE)).isEqualTo(12);
        assertThat(damien.estMineurAu(LE_5_SEPTEMBRE)).isTrue();
    }

    @Test
    void un_adherent_mineur_sans_responsable_legal_est_refuse() {
        assertThatThrownBy(() -> Adherent.enregistrerMineur(AdherentId.nouveau(), DAMIEN, NE_LE_12_AVRIL_2013, null, LE_5_SEPTEMBRE))
                .isInstanceOf(InvariantMetierException.class)
                .hasMessageContaining("responsable légal est obligatoire");
    }

    @Test
    void un_mineur_ne_peut_pas_etre_enregistre_comme_majeur() {
        assertThatThrownBy(() -> Adherent.enregistrerMajeur(AdherentId.nouveau(), DAMIEN, NE_LE_12_AVRIL_2013, LE_5_SEPTEMBRE))
                .isInstanceOf(InvariantMetierException.class)
                .hasMessageContaining("mineur");
    }

    @Test
    void un_majeur_s_inscrit_sans_responsable_legal() {
        Adherent senior = Adherent.enregistrerMajeur(AdherentId.nouveau(), new NomComplet("Lucas", "Petit"),
                DateNaissance.le(1998, 11, 2), LE_5_SEPTEMBRE);

        assertThat(senior.responsableLegalId()).isEmpty();
        assertThat(senior.estMineurAu(LE_5_SEPTEMBRE)).isFalse();
    }

    @Test
    void un_majeur_ne_peut_pas_etre_enregistre_comme_mineur() {
        assertThatThrownBy(() -> Adherent.enregistrerMineur(AdherentId.nouveau(), new NomComplet("Lucas", "Petit"),
                DateNaissance.le(1998, 11, 2), ResponsableLegalId.nouveau(), LE_5_SEPTEMBRE))
                .isInstanceOf(InvariantMetierException.class)
                .hasMessageContaining("majeur");
    }

    @Test
    void le_club_peut_rattacher_l_adherent_a_un_autre_responsable_legal() {
        Adherent damien = Adherent.enregistrerMineur(AdherentId.nouveau(), DAMIEN, NE_LE_12_AVRIL_2013,
                ResponsableLegalId.nouveau(), LE_5_SEPTEMBRE);
        ResponsableLegalId pereDeDamien = ResponsableLegalId.nouveau();

        damien.changerResponsableLegal(pereDeDamien);

        assertThat(damien.responsableLegalId()).contains(pereDeDamien);
    }

    @Test
    void on_ne_peut_pas_retirer_le_responsable_legal_d_un_mineur() {
        Adherent damien = Adherent.enregistrerMineur(AdherentId.nouveau(), DAMIEN, NE_LE_12_AVRIL_2013,
                ResponsableLegalId.nouveau(), LE_5_SEPTEMBRE);

        assertThatThrownBy(() -> damien.changerResponsableLegal(null))
                .isInstanceOf(InvariantMetierException.class);
    }

    @Test
    void l_adherent_reference_son_responsable_legal_par_identifiant_et_jamais_par_objet() {
        Field[] champs = Adherent.class.getDeclaredFields();

        assertThat(Arrays.stream(champs).map(Field::getType))
                .contains(ResponsableLegalId.class)
                .doesNotContain(ResponsableLegal.class);
    }

    @Test
    void deux_adherents_sont_identiques_s_ils_ont_le_meme_identifiant() {
        AdherentId memeId = AdherentId.nouveau();
        Adherent version1 = Adherent.enregistrerMineur(memeId, DAMIEN, NE_LE_12_AVRIL_2013, ResponsableLegalId.nouveau(), LE_5_SEPTEMBRE);
        Adherent version2 = Adherent.enregistrerMineur(memeId, DAMIEN, NE_LE_12_AVRIL_2013, ResponsableLegalId.nouveau(), LE_5_SEPTEMBRE);

        assertThat(version1).isEqualTo(version2);
    }
}
