package tn.esprim.gestionfoyer.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;
import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.entities.TypeChambre;

import java.util.List;

public interface IChambreService {
    public List<Chambre> retrieveAllChambres();
    public Chambre retrieveChambre(Long chambreId);
    public Chambre addChambre(Chambre c);
    public void removeChambre(Long chambreId);
    public Chambre modifyChambre(Chambre chambre);
    List<Chambre> getChambresParNomUniversite(String nomUniversite);
     List<Chambre> getChambresParBlocEtType(Long idBloc, TypeChambre typeC);
    void listeChambresParBloc();
    List<Chambre> findByBlocIdBlocAndTypeC(Long idBloc, TypeChambre typeC);

    @Scheduled(fixedRate = 300000) // 5 minutes
    void pourcentageChambreParTypeChambre();

    @Scheduled(fixedRate = 300000) // 5 minutes
    @Transactional(readOnly = true)
    void nbPlacesDisponibleParChambreAnneeEnCours();
}
