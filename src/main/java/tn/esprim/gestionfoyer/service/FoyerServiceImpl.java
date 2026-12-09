package tn.esprim.gestionfoyer.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tn.esprim.gestionfoyer.entities.Bloc;
import tn.esprim.gestionfoyer.entities.Foyer;
import tn.esprim.gestionfoyer.entities.Universite;
import tn.esprim.gestionfoyer.repositories.BlocRepository;
import tn.esprim.gestionfoyer.repositories.FoyerRepository;
import tn.esprim.gestionfoyer.repositories.UniversiteRepository;

import java.util.List;

@Service
public class FoyerServiceImpl implements IFoyerService{
    @Autowired
    private final FoyerRepository foyerRepository;
    private  final UniversiteRepository universiteRepository;
    private final BlocRepository blocRepository;

    public FoyerServiceImpl(FoyerRepository foyerRepository, UniversiteRepository universiteRepository, BlocRepository blocRepository) {
        this.foyerRepository = foyerRepository;
        this.universiteRepository = universiteRepository;
        this.blocRepository = blocRepository;
    }


    @Override
    public List<Foyer> retrieveAllFoyers() {
        return foyerRepository.findAll();
    }

    @Override
    public Foyer retrieveFoyer(Long foyerId) {
        return foyerRepository.findById(foyerId).get();
    }

    @Override
    public Foyer addFoyer(Foyer f) {
        return foyerRepository.save(f);
    }

    @Override
    public void removeFoyer(Long foyerId) {
        foyerRepository.deleteById(foyerId);
    }

    @Override
    public Foyer modifyFoyer(Foyer foyer) {
        return foyerRepository.save(foyer);
    }

    @Override
    @Transactional
    public Foyer ajouterFoyerEtAffecterAUniversite(Foyer foyer, Long idUniversite) {
        Universite universite= universiteRepository.findById(idUniversite)
                .orElseThrow(()->new EntityNotFoundException(
                        "Université introuvable : " + idUniversite));
        if (universite.getFoyer()!=null){
            throw new IllegalStateException(
                    "Cette université a déjà un foyer affecté.");
        }
        List<Bloc> blocs=foyer.getBlocs();
        foyer.setBlocs(null);
        Foyer foyerSauvegarde = foyerRepository.save(foyer);

        // 3. on affecte chaque bloc au foyer (Bloc est le côté propriétaire)
        for (Bloc bloc : blocs) {
            bloc.setFoyer(foyerSauvegarde);
        }
        List<Bloc> blocsSauvegardes = blocRepository.saveAll(blocs);
        foyerSauvegarde.setBlocs(blocsSauvegardes);

        // 4. on affecte le foyer à l'université (Universite est le côté propriétaire)
        universite.setFoyer(foyerSauvegarde);
        universiteRepository.save(universite);

        return foyerSauvegarde;
    }
}
