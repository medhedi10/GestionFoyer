
package tn.esprim.gestionfoyer.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import tn.esprim.gestionfoyer.entities.Reservation;
import tn.esprim.gestionfoyer.service.ReservationServiceImpl;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/reservation")
public class ReservationRestController {

    @Autowired
    private ReservationServiceImpl reservationService;

    @GetMapping("/retrieve-all-reservations")
    public List<Reservation> getReservations() {
        return reservationService.retrieveAllReservations();
    }

    @PostMapping("/add-reservation")
    public Reservation addReservation(@RequestBody Reservation r) {
        return reservationService.addReservation(r);
    }

    @DeleteMapping("/remove-reservation/{reservationId}")
    public void removeReservation(@PathVariable("reservationId") String reservationId) {
        reservationService.removeReservation(reservationId);
    }
    @GetMapping("/retrieve-reservation/{reservationId}")
    public Reservation retrieveReservation(@PathVariable("reservationId") String reservationId) {
        return reservationService.retrieveReservation(reservationId);
    }

    @PutMapping("/modify-reservation")
    public Reservation modifyReservation(@RequestBody Reservation reservation) {
        return reservationService.modifyReservation(reservation);
    }
    @Operation(summary = "Ajouter une réservation")
    @PostMapping("/ajouter/{idBloc}/{cinEtudiant}")
    public Reservation ajouterReservation(@PathVariable long idBloc, @PathVariable long cinEtudiant) {
        return reservationService.ajouterReservation(idBloc, cinEtudiant);
    }
    @Operation(summary = "Annuler la réservation d'un étudiant")
    @PutMapping("/annuler/{cinEtudiant}")
    public Reservation annulerReservation(@PathVariable long cinEtudiant) {
        return reservationService.annulerReservation(cinEtudiant);
    }

    @GetMapping("/parAnneeUniversitaireEtNomUniversite")
    public List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            Date anneeUniversite,
            @RequestParam String nomUniversite) {

        return reservationService.getReservationParAnneeUniversitaireEtNomUniversite(
                anneeUniversite, nomUniversite);
    }
}
