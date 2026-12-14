package fr.club.basket.adhesion.domain.model.dossier;

/**
 * Types de pièces justificatives qu'un dossier d'inscription peut exiger.
 */
public enum TypePiece {

    PHOTO("Photo d'identité"),
    CERTIFICAT_MEDICAL("Certificat médical de non contre-indication"),
    QUESTIONNAIRE_SANTE("Questionnaire de santé (mineur)"),
    AUTORISATION_PARENTALE("Autorisation parentale");

    private final String libelle;

    TypePiece(String libelle) {
        this.libelle = libelle;
    }

    public String libelle() {
        return libelle;
    }
}
