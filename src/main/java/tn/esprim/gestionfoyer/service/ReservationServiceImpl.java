
package tn.esprim.gestionfoyer.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tn.esprim.gestionfoyer.entities.Bloc;
import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.entities.Etudiant;
import tn.esprim.gestionfoyer.entities.Reservation;
import tn.esprim.gestionfoyer.repositories.BlocRepository;
import tn.esprim.gestionfoyer.repositories.ChambreRepository;
import tn.esprim.gestionfoyer.repositories.EtudiantRepository;
import tn.esprim.gestionfoyer.repositories.ReservationRepository;
import tn.esprim.gestionfoyer.entities.TypeChambre;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@AllArgsConstructor
public class ReservationServiceImpl implements IReservationService {
    @Autowired
    private ReservationRepository reservationRepository;
    private final BlocRepository blocRepository;
    private final ChambreRepository chambreRepository;
    private final EtudiantRepository etudiantRepository;

    @Override
    public List<Reservation> retrieveAllReservations() {
        return reservationRepository.findAll();
    }


    @Override
    public Reservation addReservation(Reservation r) {
        return reservationRepository.save(r);
    }

    @Override
    public void removeReservation(String  reservationId) {
        reservationRepository.deleteById(reservationId);
    }

    @Override
    public Reservation retrieveReservation(String idReservation) {
        return reservationRepository.findById(idReservation)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Réservation introuvable : " + idReservation));
    }

    @Override
    public Reservation modifyReservation(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation ajouterReservation(Long idBloc, Long cinEtudiant) {
        Bloc bloc = blocRepository.findById(idBloc)
                .orElseThrow(() -> new EntityNotFoundException("Bloc introuvable : " + idBloc));
        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant)
                .orElseThrow(() -> new EntityNotFoundException("Étudiant introuvable, cin : " + cinEtudiant));

        // année universitaire courante : du 1er septembre au 31 août
        LocalDate today = LocalDate.now();
        int anneeDebut = today.getMonthValue() >= 9 ? today.getYear() : today.getYear() - 1;
        String annee = anneeDebut + "-" + (anneeDebut + 1);

        Chambre chambre = bloc.getChambres().stream()
                .filter(c -> placesOccupees(c, annee) < capacite(c.getTypeC()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Aucune chambre disponible dans le bloc " + bloc.getNomBloc()));

        String idReservation = chambre.getNumeroChambre() + "-" + bloc.getNomBloc() + "-" + anneeDebut;

        Reservation reservation = chambre.getReservations().stream()
                .filter(r -> r.getIdReservation().equals(idReservation))
                .findFirst()
                .orElse(null);

        if (reservation == null) {
            reservation = new Reservation();
            reservation.setIdReservation(idReservation);
            reservation.setAnneeUniversitaire(annee);
            reservation.setEstValide(true);
            reservation.setEtudiants(new ArrayList<>());
            reservation = reservationRepository.save(reservation);
            chambre.getReservations().add(reservation);
            chambreRepository.save(chambre);
        }

        reservation.getEtudiants().add(etudiant);
        return reservationRepository.save(reservation);
    }

    @Override
    @Transactional
    public Reservation annulerReservation(Long cinEtudiant) {
        Reservation reservation = reservationRepository.findValidesByCinEtudiant(cinEtudiant)
                .stream().findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucune réservation valide pour le cin : " + cinEtudiant));

        // 1. désaffecter l'étudiant
        reservation.getEtudiants().removeIf(e -> e.getCin() == cinEtudiant);

        // 2. si la réservation n'a plus d'étudiant : invalide + désaffectation de la chambre
        if (reservation.getEtudiants().isEmpty()) {
            reservation.setEstValide(false);
            chambreRepository.findByReservations_IdReservation(reservation.getIdReservation())
                    .ifPresent(chambre -> {
                        chambre.getReservations().remove(reservation);
                        chambreRepository.save(chambre);
                    });
        }

        return reservationRepository.save(reservation);
    }

    @Override
    public List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(Date anneeUniversite, String nomUniversite) {
        LocalDate date = anneeUniversite.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        int anneeDebut = date.getMonthValue() >= 9
                ? date.getYear()
                : date.getYear() - 1;

        String annee = anneeDebut + "-" + (anneeDebut + 1);

        return reservationRepository.findReservationsByAnneeAndUniversite(
                 annee, nomUniversite);
    }

    private int placesOccupees(Chambre c, String annee) {
        return c.getReservations().stream()
                .filter(r -> r.isEstValide() && annee.equals(r.getAnneeUniversitaire()))
                .mapToInt(r -> r.getEtudiants().size())
                .sum();    }
    private int capacite(TypeChambre type) {
        return switch (type) {
            case SIMPLE -> 1;
            case DOUBLE -> 2;
            case TRIPLE -> 3;
        };
    }
}
