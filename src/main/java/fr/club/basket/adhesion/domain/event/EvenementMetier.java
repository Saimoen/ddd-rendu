package fr.club.basket.adhesion.domain.event;

import java.time.LocalDate;

/**
 * Fait métier passé, significatif pour le club, émis par un aggregate.
 */
// 💡 Junior tip : un domain event se nomme au PASSÉ (PieceDeposee, DossierComplet) car il
// décrit quelque chose qui s'est déjà produit et qu'on ne peut plus refuser. Il est immuable
// (record) : on ne réécrit pas l'histoire. D'autres parties du système (envoi d'un e-mail,
// bounded context Licence…) peuvent y réagir sans que le dossier les connaisse.
public interface EvenementMetier {

    LocalDate dateEvenement();
}
