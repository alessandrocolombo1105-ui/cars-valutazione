package persistance.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import persistance.entity.Veicolo;

import java.util.List;
import java.util.Map;
import java.util.Optional;


@ApplicationScoped
public class VeicoloRepository implements PanacheRepositoryBase<Veicolo,Long> {

    public Optional<Veicolo> findByTarga(String targa) {
        String query = "SELECT v FROM Veicolo v WHERE v.targa = :targa";
        return find(query, Map.of(
                "targa", targa
        )).singleResultOptional();
    }

    public Veicolo getByTarga(String targa) {
        String query = "SELECT v FROM Veicolo v WHERE v.targa = :targa";
        return find(query, Map.of(
                "targa", targa
        )).singleResult();
    }

    public Optional<Veicolo> findByNumeroTelaio(String numeroTelaio) {
        String query = "SELECT v FROM Veicolo v WHERE v.numeroTelaio = :numeroTelaio";
        return find(query, Map.of(
                "numeroTelaio", numeroTelaio
        )).singleResultOptional();
    }

    public List<Veicolo> findByCodiceFiscaleProprietario(String codiceFiscale) {
        String query = "SELECT v FROM Veicolo v WHERE v.proprietario.codiceFiscale = :codiceFiscale";
        return find(query, Map.of(
                "codiceFiscale", codiceFiscale
        )).list();
    }

    public List<Veicolo> findByMarca(String marca) {
        String query = "SELECT v FROM Veicolo v WHERE v.marca = :marca";
        return find(query, Map.of(
                "marca", marca
        )).list();
    }

    public List<Veicolo> findByMarcaAndModello(String marca, String modello) {
        String query = "SELECT v FROM Veicolo v WHERE v.marca = :marca AND v.modello = :modello";
        return find(query, Map.of(
                "marca", marca,
                "modello", modello
        )).list();
    }

    public boolean existByTarga(String targa) {return this.findByTarga(targa).isPresent();}
    public boolean existByNumeroTelaio(String numeroTelaio) {return this.findByNumeroTelaio(numeroTelaio).isPresent();}
}