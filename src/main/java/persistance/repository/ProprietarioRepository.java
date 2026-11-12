package persistance.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import persistance.entity.Proprietario;

import java.util.List;
import java.util.Map;
import java.util.Optional;


@ApplicationScoped
public class ProprietarioRepository implements PanacheRepositoryBase<Proprietario,Long> {

    public List<Proprietario> findByNome(String nome) {
        String query = "SELECT p FROM Proprietario p WHERE p.nome = :nome";
        return find(query, Map.of(
                "nome", nome
        )).list();
    }

    public List<Proprietario> findByCognome(String cognome) {
        String query = "SELECT p FROM Proprietario p WHERE p.cognome = :cognome";
        return find(query, Map.of(
                "cognome", cognome
        )).list();
    }

    //quando non sono sicuro che ci sia
    public Optional<Proprietario> findByCodiceFiscale(String codiceFiscale) {
        String query = "SELECT p FROM Proprietario p WHERE p.codiceFiscale = :codiceFiscale";
        return find(query, Map.of(
                "codiceFiscale", codiceFiscale
        )).singleResultOptional();
    }

    //quando sono sicuro che esiste
    public Proprietario getByCodiceFiscale(String codiceFiscale) {
        String query = "SELECT p FROM Proprietario p WHERE p.codiceFiscale = :codiceFiscale";
        return find(query, Map.of(
                "codiceFiscale", codiceFiscale
        )).singleResult();
    }

    public Optional<Proprietario> findByNumeroCellulare(String telefono){
        String query = "SELECT p FROM Proprietario p WHERE p.telefono = :telefono";
        return find(query, Map.of(
                "telefono", telefono
        )).singleResultOptional();
    }

    public Proprietario getByNumeroCellulare(String telefono) {
        String query = "SELECT p FROM Proprietario p WHERE p.telefono = :telefono";
        return find(query, Map.of(
                "telefono", telefono
        )).singleResult();
    }

    public Optional<Proprietario> findByMail(String email) {
        String query = "SELECT p FROM Proprietario p WHERE p.email = :email";
        return find(query, Map.of(
                "email", email
        )).singleResultOptional();
    }



    public boolean existByCodiceFiscale(String codiceFiscale) {return this.findByCodiceFiscale(codiceFiscale).isPresent();}
    public boolean existByNumeroCellulare(String telefono) {return this.findByNumeroCellulare(telefono).isPresent();}
    public boolean existByMail(String mail) {return this.findByMail(mail).isPresent();}
}
