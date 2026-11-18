package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import persistance.entity.Proprietario;
import persistance.repository.ProprietarioRepository;
import web.model.Risultato;

import java.util.List;

@ApplicationScoped
public class ProprietarioService {
    private final ProprietarioRepository proprietarioRepository;

    public ProprietarioService(ProprietarioRepository proprietarioRepository) {
        this.proprietarioRepository = proprietarioRepository;
    }

    @Transactional
    public Risultato create(
            String nome,
            String cognome,
            String codiceFiscale,
            String telefono,
            String email,
            String indirizzo) {

        if(nome == null || nome.isBlank()) {
            return Risultato.falso("Nome non valido");
        }
        if(cognome == null || cognome.isBlank()) {
            return Risultato.falso("Cognome non valido");
        }
        if(codiceFiscale == null || codiceFiscale.isBlank() || codiceFiscale.length() != 16) {
            return Risultato.falso("Codice fiscale non valido");
        }
        if(proprietarioRepository.existByCodiceFiscale(codiceFiscale)) {
            return Risultato.falso("Codice fiscale gia in uso");
        }
        if(telefono == null || telefono.isBlank()) {
            return Risultato.falso("Numero di telefono non valido");
        }
        if(proprietarioRepository.existByNumeroCellulare(telefono)) {
            return Risultato.falso("Numero di telefono gia in uso");
        }
        if(email == null || email.isBlank()) {
            return Risultato.falso("Email non valida");
        }
        if(proprietarioRepository.existByMail(email)) {
            return Risultato.falso("Email gia in uso");
        }
        if(indirizzo == null || indirizzo.isBlank()) {
            return Risultato.falso("Indirizzo non valido");
        }

        Proprietario proprietario = new Proprietario();
        proprietario.setNome(nome);
        proprietario.setCognome(cognome);
        proprietario.setCodiceFiscale(codiceFiscale);
        proprietario.setTelefono(telefono);
        proprietario.setEmail(email);
        proprietario.setIndirizzo(indirizzo);

        proprietarioRepository.persist(proprietario);

        return Risultato.successo();
    }

    public List<Proprietario> findAll() {return proprietarioRepository.listAll();}

    public Proprietario findProprietarioByCodiceFiscale(String codiceFiscale) {
        return proprietarioRepository.getByCodiceFiscale(codiceFiscale);
    }

    @Transactional
    public Risultato update(Long id, String nome, String cognome, String codiceFiscale, String telefono, String email, String indirizzo) {
        Proprietario proprietario = proprietarioRepository.findById(id);
        if (proprietario == null) {
            return Risultato.falso("Proprietario non trovato con id:" + id);
        }

        proprietario.setNome(nome);
        proprietario.setCognome(cognome);
        proprietario.setCodiceFiscale(codiceFiscale);
        proprietario.setTelefono(telefono);
        proprietario.setEmail(email);
        proprietario.setIndirizzo(indirizzo);

        return Risultato.successo();
    }

    public boolean existProprietario(String codiceFiscale) {return proprietarioRepository.existByCodiceFiscale(codiceFiscale);}
}
