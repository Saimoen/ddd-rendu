package fr.club.basket.adhesion.domain.service;

import fr.club.basket.adhesion.domain.exception.InvariantMetierException;
import fr.club.basket.adhesion.domain.model.adherent.Adherent;
import fr.club.basket.adhesion.domain.model.commun.Categorie;
import fr.club.basket.adhesion.domain.model.commun.Saison;

import java.time.LocalDate;

/**
 * Détermine la catégorie dans laquelle un adhérent joue pour une saison.
 * <p>
 * La règle de calcul elle-même (âge au 31 décembre de l'année de début de saison) est
 * portée par {@link Categorie#calculer}.
 */
// 💡 Junior tip : un domain service accueille une règle métier qui n'appartient naturellement
// à aucun objet en particulier. La catégorie dépend à la fois de l'Adherent ET de la Saison :
// la mettre dans Adherent le rendrait dépendant du calendrier sportif, la mettre dans Saison
// lui ferait connaître les adhérents. Le service est sans état et ne dépend d'aucun framework
// (pas d'@Service ici : c'est la couche infrastructure qui le déclarera comme bean Spring).
public class CalculCategorieService {

    public Categorie categoriePour(Adherent adherent, Saison saison) {
        if (adherent == null) {
            throw new InvariantMetierException("L'adhérent est obligatoire pour calculer sa catégorie.");
        }
        return Categorie.calculer(adherent.dateNaissance(), saison);
    }

    /**
     * Catégorie de l'adhérent pour la saison à laquelle se rattache la date donnée.
     */
    public Categorie categorieAu(Adherent adherent, LocalDate date) {
        return categoriePour(adherent, Saison.courante(date));
    }
}
