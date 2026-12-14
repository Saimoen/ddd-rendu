# Adhésion — club de basket (core domain)

Modélisation DDD du bounded context **Adhésion** : value objects, entities et aggregates du core domain.
Java 21, Spring Boot 3, Maven. Le package `domain` est pur : aucune annotation Spring ni JPA
(vérifié par `DomainePurTest`).

```bash
./mvnw test        # Windows : .\mvnw.cmd test
```

## Ubiquitous language → code

| Terme métier | Classe Java | Nature DDD | Package |
|---|---|---|---|
| Dossier d'inscription | `DossierInscription` | Aggregate root | `model/dossier` |
| Pièce justificative | `PieceJustificative` | Entity (interne au dossier) | `model/dossier` |
| Type de pièce (photo, certificat médical, questionnaire de santé, autorisation parentale) | `TypePiece` | Value object (enum) | `model/dossier` |
| Statut du dossier (en cours, complet, validé) | `StatutDossier` | Value object (enum, machine à états) | `model/dossier` |
| Statut d'une pièce (déposée, validée, refusée) | `StatutPiece` | Value object (enum) | `model/dossier` |
| Adhérent | `Adherent` | Aggregate root | `model/adherent` |
| Responsable légal | `ResponsableLegal` | Aggregate root | `model/adherent` |
| Saison sportive | `Saison` | Value object | `model/commun` |
| Catégorie (U7 … U20, Senior) | `Categorie` | Value object (enum, calculée) | `model/commun` |
| Date de naissance / âge | `DateNaissance` | Value object | `model/commun` |
| Prénom et nom | `NomComplet` | Value object | `model/commun` |
| E-mail, téléphone | `Email`, `Telephone` | Value objects | `model/commun` |
| Déposer une pièce | `DossierInscription.deposerPiece()` | Comportement de l'aggregate | |
| Valider / refuser une pièce | `validerPiece()`, `refuserPiece()` | Comportement de l'aggregate | |
| Valider le dossier | `DossierInscription.valider()` | Comportement de l'aggregate | |
| Pièce déposée | `PieceDeposee` | Domain event | `event` |
| Dossier complet | `DossierComplet` | Domain event | `event` |
| Joueur inscrit | `JoueurInscrit` | Domain event | `event` |
| Ouvrir un dossier, pièces obligatoires | `DossierInscriptionFactory` | Factory | `factory` |
| Calcul de la catégorie | `CalculCategorieService` | Domain service | `service` |
| Registre des dossiers, des adhérents, des responsables légaux | `DossierInscriptionRepository`, `AdherentRepository`, `ResponsableLegalRepository` | Repositories (interfaces) | `repository` |
| Règle métier non respectée | `InvariantMetierException` | Exception du domaine | `exception` |

Les identifiants (`DossierId`, `PieceId`, `AdherentId`, `ResponsableLegalId`) sont des value objects typés.

## Correspondance avec le diagramme UML

```mermaid
classDiagram
    class DossierInscription {
        <<aggregate root>>
        StatutDossier statut
        Set~TypePiece~ piecesObligatoires
        deposerPiece()
        validerPiece()
        refuserPiece()
        valider()
        pullEvenements()
    }
    class PieceJustificative {
        <<entity>>
        TypePiece type
        StatutPiece statut
    }
    class Adherent {
        <<aggregate root>>
        NomComplet nomComplet
        DateNaissance dateNaissance
    }
    class ResponsableLegal {
        <<aggregate root>>
        NomComplet nomComplet
        Email email
        Telephone telephone
    }
    DossierInscription "1" *-- "0..*" PieceJustificative : composition
    DossierInscription --> Adherent : AdherentId
    DossierInscription --> Saison : value object
    Adherent --> ResponsableLegal : ResponsableLegalId (0..1)
```

- **Composition** (losange plein) : les pièces n'existent que dans leur dossier et ne se modifient qu'à travers lui.
- **Association entre aggregates** : elle est réalisée par **identifiant** (`AdherentId`, `ResponsableLegalId`) et jamais par référence d'objet.

## Invariants et tests associés

| # | Invariant | Où | Test |
|---|---|---|---|
| 1 | Saison = deux années consécutives ; saison courante de septembre à juin | `Saison` | `SaisonTest` |
| 2 | Catégorie calculée (date de naissance + saison), jamais saisie | `Categorie`, `CalculCategorieService` | `CategorieTest`, `CalculCategorieServiceTest` |
| 3 | Date de naissance dans le passé, `ageAu()` | `DateNaissance` | `DateNaissanceTest` |
| 4 | E-mail valide et en minuscules, téléphone français, nom et prénom non vides | `Email`, `Telephone`, `NomComplet` | `EmailTest`, `TelephoneTest`, `NomCompletTest` |
| 5 | Un dossier par adhérent et par saison | `DossierInscriptionFactory` | `un_adherent_ne_peut_avoir_qu_un_seul_dossier_par_saison` |
| 5 | Pas de dépôt dans un dossier validé | `DossierInscription` | `on_ne_peut_pas_deposer_de_piece_dans_un_dossier_valide` |
| 5 | Pas de validation sans toutes les pièces obligatoires validées | `DossierInscription` | `un_dossier_ne_peut_pas_etre_valide_sans_certificat` |
| 5 | Transitions EN_COURS → COMPLET → VALIDE uniquement | `StatutDossier` | `StatutDossierTest` |
| 5 | Pièces modifiables uniquement via le dossier | `DossierInscription`, `PieceJustificative` | `les_pieces_ne_peuvent_pas_etre_modifiees_sans_passer_par_le_dossier` |
| 5 | Domain events récupérables via `pullEvenements()` | `DossierInscription` | `DossierInscriptionTest.Evenements_metier` |
| 6 | Pièces obligatoires selon l'âge (mineur ou majeur) | `DossierInscriptionFactory` | `DossierInscriptionFactoryTest` |
| 7 | Adhérent → responsable légal par identifiant | `Adherent` | `l_adherent_reference_son_responsable_legal_par_identifiant_et_jamais_par_objet` |

## Exemples de l'Example Mapping (saison 2025-2026)

| Exemple | Résultat | Test |
|---|---|---|
| Damien, 12 ans | U13 ; pièces déposées puis validées → dossier **VALIDE** | `damien_12_ans_a_depose_et_fait_valider_toutes_ses_pieces_son_dossier_est_valide` |
| Emma, 15 ans | U17 ; aucun document → dossier **EN_COURS** (en attente) | `emma_15_ans_n_a_depose_aucun_document_son_dossier_reste_en_attente` |
| Paul, 9 ans | U11 ; toutes les pièces déposées → dossier **COMPLET**, en attente du contrôle du club | `paul_9_ans_a_depose_toutes_ses_pieces_son_dossier_est_complet_et_attend_le_controle_du_club` |

## Règles métier précisées pendant la modélisation

- **Catégorie** : on prend l'âge au 31 décembre de l'année de début de saison, puis « U*N* » si cet âge est inférieur à *N*. En dessous de 5 ans, pas de licence.
- **Intersaison** : en juillet et août, une date est rattachée à la saison qui va commencer (période des inscriptions).
- **Mineur ou majeur** : l'âge est apprécié au 1er septembre de la saison pour déterminer les pièces obligatoires.
- **Ordre des statuts** : un dossier COMPLET dont une pièce est refusée reste COMPLET, car le statut ne recule jamais. Il ne peut pas être validé avant le dépôt et la validation d'une nouvelle pièce.
