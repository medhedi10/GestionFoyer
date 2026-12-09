package tn.esprim.gestionfoyer.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.entities.TypeChambre;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChambreRepository extends JpaRepository<Chambre,Long> {
    List<Chambre> findAllByNumeroChambreIn(List<Long> numChambres);
    Optional<Chambre> findByReservations_IdReservation(String idReservation);
    @Query("select c from Chambre c " +
            "where c.bloc.foyer.universite.nomUniversite = :nomUniversite")
    List<Chambre> findChambresByNomUniversite(@Param("nomUniversite") String nomUniversite);
    @Query("SELECT c FROM Chambre c WHERE c.bloc.idBloc = :nomBloc AND c.typeC = :nomTypeC")
    List<Chambre> findByBlocIdBlocAndTypeC(
            @Param("nomBloc") Long idBloc,
            @Param("nomTypeC") TypeChambre typeC);

    List<Chambre> findALLByBlocIdBlocAndTypeC(Long idBloc, TypeChambre typeC);
    Long countByTypeC(TypeChambre typeC);





    /*@Query("SELECT c FROM Chambre c WHERE c.bloc.idBloc = :idBloc AND c.typeC = :typeC")
    List<Chambre> findChambresByBlocAndTypeJPQL(
            @Param("idBloc") Long idBloc,
            @Param("typeC") TypeChambre typeC
    );
    @Query("SELECT c FROM Chambre c " +
            "WHERE NOT EXISTS (" +
            "SELECT r FROM Reservation r " +
            "WHERE r MEMBER OF c.reservations " +
            "AND r.estValide = true " +
            "AND r.anneeUniversitaire = :annee)")
    List<Chambre> findChambresNonReserveesToutesUniversites(
            @Param("annee") String annee);*/
}
