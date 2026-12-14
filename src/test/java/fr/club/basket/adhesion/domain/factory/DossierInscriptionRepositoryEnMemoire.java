package fr.club.basket.adhesion.domain.factory;

import fr.club.basket.adhesion.domain.model.adherent.AdherentId;
import fr.club.basket.adhesion.domain.model.commun.Saison;
import fr.club.basket.adhesion.domain.model.dossier.DossierId;
import fr.club.basket.adhesion.domain.model.dossier.DossierInscription;
import fr.club.basket.adhesion.domain.repository.DossierInscriptionRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Faux repository pour les tests : le domaine se teste sans base de données ni Spring.
 */
class DossierInscriptionRepositoryEnMemoire implements DossierInscriptionRepository {

    private final Map<DossierId, DossierInscription> dossiers = new LinkedHashMap<>();

    @Override
    public void enregistrer(DossierInscription dossier) {
        dossiers.put(dossier.id(), dossier);
    }

    @Override
    public Optional<DossierInscription> trouverParId(DossierId id) {
        return Optional.ofNullable(dossiers.get(id));
    }

    @Override
    public Optional<DossierInscription> trouverParAdherentEtSaison(AdherentId adherentId, Saison saison) {
        return dossiers.values().stream()
                .filter(dossier -> dossier.adherentId().equals(adherentId) && dossier.saison().equals(saison))
                .findFirst();
    }

    @Override
    public boolean existePourAdherentEtSaison(AdherentId adherentId, Saison saison) {
        return trouverParAdherentEtSaison(adherentId, saison).isPresent();
    }

    @Override
    public List<DossierInscription> trouverParSaison(Saison saison) {
        return dossiers.values().stream().filter(dossier -> dossier.saison().equals(saison)).toList();
    }
}
