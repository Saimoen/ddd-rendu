package fr.club.basket.adhesion.domain.factory;

import fr.club.basket.adhesion.domain.event.DossierComplet;
import fr.club.basket.adhesion.domain.event.JoueurInscrit;
import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import fr.club.basket.adhesion.domain.model.adherent.Adherent;
import fr.club.basket.adhesion.domain.model.adherent.AdherentId;
import fr.club.basket.adhesion.domain.model.adherent.ResponsableLegalId;
import fr.club.basket.adhesion.domain.model.commun.DateNaissance;
import fr.club.basket.adhesion.domain.model.commun.NomComplet;
import fr.club.basket.adhesion.domain.model.commun.Saison;
import fr.club.basket.adhesion.domain.model.dossier.DossierInscription;
import fr.club.basket.adhesion.domain.model.dossier.StatutDossier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static fr.club.basket.adhesion.domain.model.dossier.TypePiece.AUTORISATION_PARENTALE;
import static fr.club.basket.adhesion.domain.model.dossier.TypePiece.CERTIFICAT_MEDICAL;
import static fr.club.basket.adhesion.domain.model.dossier.TypePiece.PHOTO;
import static fr.club.basket.adhesion.domain.model.dossier.TypePiece.QUESTIONNAIRE_SANTE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DossierInscriptionFactoryTest {

    private static final Saison SAISON_2025_2026 = new Saison(2025, 2026);
    private static final LocalDate LE_5_SEPTEMBRE = LocalDate.of(2025, 9, 5);
    private static final LocalDate LE_20_SEPTEMBRE = LocalDate.of(2025, 9, 20);

    private DossierInscriptionRepositoryEnMemoire dossiers;
    private DossierInscriptionFactory factory;

    private final Adherent damien = Adherent.enregistrerMineur(AdherentId.nouveau(), new NomComplet("Damien", "Durand"),
            DateNaissance.le(2013, 4, 12), ResponsableLegalId.nouveau(), LE_5_SEPTEMBRE);
    private final Adherent emma = Adherent.enregistrerMineur(AdherentId.nouveau(), new NomComplet("Emma", "Martin"),
            DateNaissance.le(2010, 6, 20), ResponsableLegalId.nouveau(), LE_5_SEPTEMBRE);
    private final Adherent paul = Adherent.enregistrerMineur(AdherentId.nouveau(), new NomComplet("Paul", "Bernard"),
            DateNaissance.le(2016, 2, 3), ResponsableLegalId.nouveau(), LE_5_SEPTEMBRE);
    private final Adherent joueurSenior = Adherent.enregistrerMajeur(AdherentId.nouveau(), new NomComplet("Lucas", "Petit"),
            DateNaissance.le(1998, 11, 2), LE_5_SEPTEMBRE);

    @BeforeEach
    void preparer() {
        dossiers = new DossierInscriptionRepositoryEnMemoire();
        factory = new DossierInscriptionFactory(dossiers);
    }

    @Test
    void damien_12_ans_doit_fournir_photo_autorisation_parentale_et_questionnaire_sante() {
        DossierInscription dossierDamien = factory.ouvrirDossier(damien, SAISON_2025_2026);

        assertThat(dossierDamien.piecesObligatoires())
                .containsExactlyInAnyOrder(PHOTO, AUTORISATION_PARENTALE, QUESTIONNAIRE_SANTE);
        assertThat(dossierDamien.adherentId()).isEqualTo(damien.id());
        assertThat(dossierDamien.statut()).isEqualTo(StatutDossier.EN_COURS);
    }

    @Test
    void emma_15_ans_doit_fournir_les_pieces_d_une_mineure_et_aucun_certificat() {
        DossierInscription dossierEmma = factory.ouvrirDossier(emma, SAISON_2025_2026);

        assertThat(dossierEmma.piecesObligatoires())
                .containsExactlyInAnyOrder(PHOTO, AUTORISATION_PARENTALE, QUESTIONNAIRE_SANTE)
                .doesNotContain(CERTIFICAT_MEDICAL);
    }

    @Test
    void paul_9_ans_doit_fournir_les_pieces_d_un_mineur() {
        assertThat(factory.piecesObligatoiresPour(paul, SAISON_2025_2026))
                .containsExactlyInAnyOrder(PHOTO, AUTORISATION_PARENTALE, QUESTIONNAIRE_SANTE);
    }

    @Test
    void un_joueur_majeur_doit_fournir_photo_et_certificat_medical() {
        DossierInscription dossierSenior = factory.ouvrirDossier(joueurSenior, SAISON_2025_2026);

        assertThat(dossierSenior.piecesObligatoires()).containsExactlyInAnyOrder(PHOTO, CERTIFICAT_MEDICAL);
    }

    @Test
    void un_joueur_qui_aura_18_ans_en_cours_de_saison_fournit_les_pieces_d_un_mineur() {
        Adherent bientotMajeur = Adherent.enregistrerMineur(AdherentId.nouveau(), new NomComplet("Léa", "Roux"),
                DateNaissance.le(2007, 10, 1), ResponsableLegalId.nouveau(), LocalDate.of(2025, 8, 20));

        assertThat(factory.piecesObligatoiresPour(bientotMajeur, SAISON_2025_2026))
                .containsExactlyInAnyOrder(PHOTO, AUTORISATION_PARENTALE, QUESTIONNAIRE_SANTE);
    }

    @Test
    void un_adherent_ne_peut_avoir_qu_un_seul_dossier_par_saison() {
        dossiers.enregistrer(factory.ouvrirDossier(damien, SAISON_2025_2026));

        assertThatThrownBy(() -> factory.ouvrirDossier(damien, SAISON_2025_2026))
                .isInstanceOf(InvariantMetierException.class)
                .hasMessageContaining("déjà un dossier")
                .hasMessageContaining("2025-2026");
    }

    @Test
    void un_adherent_peut_ouvrir_un_nouveau_dossier_la_saison_suivante() {
        dossiers.enregistrer(factory.ouvrirDossier(damien, SAISON_2025_2026));

        DossierInscription dossierSaisonSuivante = factory.ouvrirDossier(damien, SAISON_2025_2026.suivante());

        assertThat(dossierSaisonSuivante.saison()).isEqualTo(new Saison(2026, 2027));
    }

    @Test
    void deux_freres_peuvent_chacun_avoir_leur_dossier_la_meme_saison() {
        dossiers.enregistrer(factory.ouvrirDossier(damien, SAISON_2025_2026));

        DossierInscription dossierPaul = factory.ouvrirDossier(paul, SAISON_2025_2026);

        assertThat(dossierPaul.adherentId()).isEqualTo(paul.id());
    }

    @Test
    void un_mineur_au_debut_de_saison_sans_responsable_legal_ne_peut_pas_ouvrir_de_dossier() {
        Adherent devenuMajeurEnOctobre = Adherent.enregistrerMajeur(AdherentId.nouveau(), new NomComplet("Hugo", "Blanc"),
                DateNaissance.le(2007, 10, 1), LocalDate.of(2025, 10, 15));

        assertThatThrownBy(() -> factory.ouvrirDossier(devenuMajeurEnOctobre, SAISON_2025_2026))
                .isInstanceOf(InvariantMetierException.class)
                .hasMessageContaining("responsable légal");
    }

    @Test
    void parcours_complet_de_damien_de_l_ouverture_du_dossier_a_l_inscription() {
        DossierInscription dossierDamien = factory.ouvrirDossier(damien, SAISON_2025_2026);

        dossierDamien.piecesObligatoires()
                .forEach(type -> dossierDamien.deposerPiece(type, "damien-" + type.name().toLowerCase() + ".pdf", LE_5_SEPTEMBRE));
        dossierDamien.pieces().forEach(piece -> dossierDamien.validerPiece(piece.id()));
        dossierDamien.valider(LE_20_SEPTEMBRE);
        dossiers.enregistrer(dossierDamien);

        assertThat(dossierDamien.statut()).isEqualTo(StatutDossier.VALIDE);
        assertThat(dossierDamien.pullEvenements())
                .hasSize(5)
                .anySatisfy(evenement -> assertThat(evenement).isInstanceOf(DossierComplet.class))
                .last()
                .isEqualTo(new JoueurInscrit(dossierDamien.id(), damien.id(), SAISON_2025_2026, LE_20_SEPTEMBRE));
        assertThat(dossiers.trouverParAdherentEtSaison(damien.id(), SAISON_2025_2026)).contains(dossierDamien);
    }
}
