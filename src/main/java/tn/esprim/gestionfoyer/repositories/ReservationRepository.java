package tn.esprim.gestionfoyer.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprim.gestionfoyer.entities.Reservation;

import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation,String> {
    @Query("select r from Reservation r join r.etudiants e where e.cin = :cin and r.estValide = true")
    List<Reservation> findValidesByCinEtudiant(@Param("cin") long cin);
    @Query("SELECT DISTINCT r FROM Reservation r " +
            "JOIN r.etudiants e " +
            "WHERE r.anneeUniversitaire = :annee " +
            "AND e.ecole = :nomUniversite")
    List<Reservation> findReservationsByAnneeAndUniversite(
            @Param("annee") String annee,
            @Param("nomUniversite") String nomUniversite);

}
