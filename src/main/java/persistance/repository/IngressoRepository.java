package persistance.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import persistance.entity.Ingresso;
import persistance.entity.StatoLavorazione;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@ApplicationScoped
public class IngressoRepository implements PanacheRepositoryBase<Ingresso,Long> {

    //tutti gli ingressi di un veicolo
    public List<Ingresso> findStoricoByTarga(String targa) {
        String query = "SELECT i FROM Ingresso i " +
                "JOIN FETCH i.veicolo v " +
                "JOIN FETCH v.proprietario " +
                "WHERE v.targa = :targa " +
                "ORDER BY i.dataIngresso DESC";
        return find(query, Map.of(
                "targa", targa
        )).list();
    }


    public Optional<Ingresso> findApertoByTarga(String targa) {
        String query = "SELECT i FROM Ingresso i WHERE i.veicolo.targa = :targa AND i.stato <> :ritirato";
        return find(query, Map.of(
                "targa", targa,
                "ritirato", StatoLavorazione.RITIRATO
        )).singleResultOptional();
    }


    public Ingresso getApertoByTarga(String targa) {
        String query = "SELECT i FROM Ingresso i WHERE i.veicolo.targa = :targa AND i.stato <> :ritirato";
        return find(query, Map.of(
                "targa", targa,
                "ritirato", StatoLavorazione.RITIRATO
        )).singleResult();
    }

    //veicoli presenti il giorno x
    public List<Ingresso> findPresentiInData(LocalDate giorno) {
        String query = "SELECT i FROM Ingresso i " +
                "JOIN FETCH i.veicolo v " +
                "JOIN FETCH v.proprietario " +
                "WHERE i.dataIngresso < :fineGiorno " +
                "AND (i.dataRitiro IS NULL OR i.dataRitiro >= :inizioGiorno) " +
                "ORDER BY i.dataIngresso";
        return find(query, Map.of(
                "inizioGiorno", giorno.atStartOfDay(),
                "fineGiorno", giorno.plusDays(1).atStartOfDay()
        )).list();
    }

    //per l'export excel
    public List<Ingresso> findPresentiOggi() {return this.findPresentiInData(LocalDate.now());}

    public List<Ingresso> findByStato(StatoLavorazione stato) {
        String query = "SELECT i FROM Ingresso i " +
                "JOIN FETCH i.veicolo v " +
                "JOIN FETCH v.proprietario " +
                "WHERE i.stato = :stato " +
                "ORDER BY i.dataIngresso";
        return find(query, Map.of(
                "stato", stato
        )).list();
    }

    public List<Ingresso> findByPeriodo(LocalDateTime da, LocalDateTime a) {
        String query = "SELECT i FROM Ingresso i " +
                "JOIN FETCH i.veicolo v " +
                "JOIN FETCH v.proprietario " +
                "WHERE i.dataIngresso >= :da AND i.dataIngresso < :a " +
                "ORDER BY i.dataIngresso";
        return find(query, Map.of(
                "da", da,
                "a", a
        )).list();
    }



    public boolean existApertoByTarga(String targa) {return this.findApertoByTarga(targa).isPresent();}
}