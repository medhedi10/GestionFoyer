package tn.esprim.gestionfoyer.service;

import tn.esprim.gestionfoyer.entities.Reservation;

import java.util.Date;
import java.util.List;

public interface IReservationService {
    List<Reservation> retrieveAllReservations();

    Reservation addReservation(Reservation r);

    void removeReservation(String  reservationId);
    Reservation retrieveReservation(String idReservation);
    Reservation modifyReservation(Reservation reservation);
    Reservation ajouterReservation(Long idBloc, Long cinEtudiant);
    Reservation annulerReservation(Long cinEtudiant);
    List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(
            Date anneeUniversite, String nomUniversite);
}
