package fr.club.basket.adhesion.domain.exception;

/**
 * Levée lorsqu'une règle métier (invariant) du domaine Adhésion serait violée.
 */
// 💡 Junior tip : une seule exception métier, explicite, plutôt que des IllegalArgumentException
// génériques. Les couches supérieures (API, UI) savent ainsi qu'il s'agit d'une règle du métier
// refusée (→ message à afficher à l'utilisateur) et non d'un bug technique.
// Elle hérite de RuntimeException pour ne pas polluer les signatures du domaine avec des "throws".
public class InvariantMetierException extends RuntimeException {

    public InvariantMetierException(String message) {
        super(message);
    }
}
