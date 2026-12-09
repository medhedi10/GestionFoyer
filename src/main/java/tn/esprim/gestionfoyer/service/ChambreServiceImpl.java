package tn.esprim.gestionfoyer.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprim.gestionfoyer.entities.Bloc;
import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.entities.Reservation;
import tn.esprim.gestionfoyer.entities.TypeChambre;
import tn.esprim.gestionfoyer.repositories.BlocRepository;
import tn.esprim.gestionfoyer.repositories.ChambreRepository;

import java.time.LocalDate;
import java.util.List;


@Slf4j
@Service
@AllArgsConstructor
public class ChambreServiceImpl implements IChambreService{
    @Autowired
    private ChambreRepository chambreRepository;
    private final BlocRepository blocRepository;
    @Override
    public List<Chambre> retrieveAllChambres() {
        return chambreRepository.findAll();
    }


    @Override
    public Chambre retrieveChambre(Long chambreId) {
        return chambreRepository.findById(chambreId).get();
    }

    @Override
    public Chambre addChambre(Chambre c) {
        return chambreRepository.save(c);
    }

    @Override
    public void removeChambre(Long chambreId) {
        chambreRepository.deleteById(chambreId);
    }

    @Override
    public Chambre modifyChambre(Chambre chambre) {
        return chambreRepository.save(chambre);
    }

    @Override
    public List<Chambre> getChambresParNomUniversite(String nomUniversite) {
        return chambreRepository.findChambresByNomUniversite(nomUniversite);

    }



    @Override
    public List<Chambre> findByBlocIdBlocAndTypeC(Long idBloc, TypeChambre typeC) {
        return chambreRepository.findByBlocIdBlocAndTypeC(idBloc, typeC);
    }
    @Override
    public List<Chambre> getChambresParBlocEtType(Long idBloc, TypeChambre typeC) {
        return chambreRepository.findALLByBlocIdBlocAndTypeC(idBloc, typeC);
    }

    @Override
    @Scheduled(cron = "*/15 * * * * *")
    @Transactional(readOnly = true)
    public void listeChambresParBloc() {
        List<Bloc> blocs = blocRepository.findAll();
        if (!blocs.isEmpty()) {
            for (Bloc bloc : blocs) {
                log.info("Bloc => {} ayant une capacité {}",
                        bloc.getNomBloc(), bloc.getCapaciteBloc());

                List<Chambre> chambres = bloc.getChambres();

                if (chambres == null || chambres.isEmpty()) {
                    log.info("Pas de chambre disponible dans ce bloc");
                } else {
                    log.info("La liste des chambres pour ce bloc:");
                    for (Chambre c : chambres) {
                        log.info("NumChambre: {} type: {}",
                                c.getNumeroChambre(), c.getTypeC());
                    }
                }
                log.info("**");
            }
        }
        else{
            log.info("Aucun bloc enregistré dans la base de données");
        }
    }

    public String getAnneeUniversitaireActuelle() {
        LocalDate today = LocalDate.now();

        int anneeDebut = today.getMonthValue() >= 9
                ? today.getYear()
                : today.getYear() - 1;

        return anneeDebut + "-" + (anneeDebut + 1);
    }

    @Scheduled(fixedRate = 300000)
    @Override
    public void pourcentageChambreParTypeChambre() {
        Long total = chambreRepository.count();
        log.info("Nombre total des chambre: {}", total);

        for (TypeChambre type : TypeChambre.values()) {
            long nb = chambreRepository.countByTypeC(type);
            double pourcentage = total == 0 ? 0.0 : (nb * 100.0) / total;
            log.info("Le pourcentage des chambres pour le type {} est égale à {}", type, pourcentage);
        }
    }
    @Scheduled(fixedRate = 300000)
    @Transactional(readOnly = true)
    @Override
    public void nbPlacesDisponibleParChambreAnneeEnCours() {
        String anneeUniv = getAnneeUniversitaireActuelle();

        for (Chambre chambre : chambreRepository.findAll()) {
            int capacite = switch (chambre.getTypeC()) {
                case SIMPLE -> 1;
                case DOUBLE -> 2;
                case TRIPLE -> 3;
            };

            long nbReservations = chambre.getReservations().stream()
                    .filter(Reservation::isEstValide)
                    .filter(r -> anneeUniv.equals(r.getAnneeUniversitaire()))
                    .count();

            long placesDispo = capacite - nbReservations;

            if (placesDispo <= 0) {
                log.info("La chambre {} {} est complete", chambre.getTypeC(), chambre.getNumeroChambre());
            } else {
                log.info("Le nombre de place disponible pour la chambre {} {} est {}",
                        chambre.getTypeC(), chambre.getNumeroChambre(), placesDispo);
            }
        }
    }
}
