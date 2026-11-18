package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import persistance.entity.Proprietario;
import persistance.entity.Veicolo;
import persistance.repository.ProprietarioRepository;
import persistance.repository.VeicoloRepository;
import web.model.Risultato;

import java.time.Year;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class VeicoloService {
    private final VeicoloRepository veicoloRepository;
    private final ProprietarioRepository proprietarioRepository;

    public VeicoloService(VeicoloRepository veicoloRepository, ProprietarioRepository proprietarioRepository) {
        this.veicoloRepository = veicoloRepository;
        this.proprietarioRepository = proprietarioRepository;
    }

    @Transactional
    public Risultato create(
            String targa,
            String marca,
            String modello,
            Integer annoImmatricolazione,
            String alimentazione,
            String numeroTelaio,
            Integer chilometraggio,
            String codiceFiscaleProprietario) {

        if(targa == null || targa.isBlank() || targa.length() > 10) {
            return Risultato.falso("Targa non valida");
        }
        targa = targa.replace(" ", "").toUpperCase();
        if(veicoloRepository.existByTarga(targa)) {
            return Risultato.falso("Targa gia registrata");
        }
        if(marca == null || marca.isBlank()) {
            return Risultato.falso("Marca non valida");
        }
        if(modello == null || modello.isBlank()) {
            return Risultato.falso("Modello non valido");
        }
        if(annoImmatricolazione != null && (annoImmatricolazione < 1900 || annoImmatricolazione > Year.now().getValue())) {
            return Risultato.falso("Anno di immatricolazione non valido");
        }
        if(numeroTelaio != null && !numeroTelaio.isBlank()) {
            numeroTelaio = numeroTelaio.replace(" ", "").toUpperCase();
            if(numeroTelaio.length() != 17) {
                return Risultato.falso("Numero di telaio non valido");
            }
            if(veicoloRepository.existByNumeroTelaio(numeroTelaio)) {
                return Risultato.falso("Numero di telaio gia registrato");
            }
        } else {
            numeroTelaio = null;
        }
        if(chilometraggio != null && chilometraggio < 0) {
            return Risultato.falso("Chilometraggio non valido");
        }
        if(codiceFiscaleProprietario == null || codiceFiscaleProprietario.isBlank()) {
            return Risultato.falso("Codice fiscale proprietario non valido");
        }
        Optional<Proprietario> proprietario = proprietarioRepository.findByCodiceFiscale(codiceFiscaleProprietario.toUpperCase());
        if(proprietario.isEmpty()) {
            return Risultato.falso("Proprietario non trovato");
        }

        Veicolo veicolo = new Veicolo();
        veicolo.setTarga(targa);
        veicolo.setMarca(marca);
        veicolo.setModello(modello);
        veicolo.setAnnoImmatricolazione(annoImmatricolazione);
        veicolo.setAlimentazione(alimentazione);
        veicolo.setNumeroTelaio(numeroTelaio);
        veicolo.setChilometraggio(chilometraggio);
        veicolo.setProprietario(proprietario.get());

        veicoloRepository.persist(veicolo);

        return Risultato.successo();
    }

    @Transactional
    public Risultato aggiornaChilometraggio(String targa, Integer chilometraggio) {
        Optional<Veicolo> veicolo = veicoloRepository.findByTarga(targa.toUpperCase());
        if(veicolo.isEmpty()) {
            return Risultato.falso("Veicolo non trovato");
        }
        if(chilometraggio == null || chilometraggio < 0) {
            return Risultato.falso("Chilometraggio non valido");
        }
        Integer chilometraggioAttuale = veicolo.get().getChilometraggio();
        if(chilometraggioAttuale != null && chilometraggio < chilometraggioAttuale) {
            return Risultato.falso("Il chilometraggio non puo diminuire");
        }

        veicolo.get().setChilometraggio(chilometraggio);

        return Risultato.successo();
    }

    public List<Veicolo> findAll() {return veicoloRepository.listAll();}

    public Veicolo findVeicoloByTarga(String targa) {
        return veicoloRepository.getByTarga(targa.toUpperCase());
    }

    public List<Veicolo> findVeicoliByProprietario(String codiceFiscale) {
        return veicoloRepository.findByCodiceFiscaleProprietario(codiceFiscale.toUpperCase());
    }

    public List<Veicolo> findVeicoliByMarca(String marca) {return veicoloRepository.findByMarca(marca);}

    public List<Veicolo> findVeicoliByMarcaAndModello(String marca, String modello) {
        return veicoloRepository.findByMarcaAndModello(marca, modello);
    }

    @Transactional
    public Risultato update(Long id, String targa, String marca, String modello, Integer annoImmatricolazione, String alimentazione, String numeroTelaio, Integer chilometraggio) {
        Veicolo veicolo = veicoloRepository.findById(id);
        if (veicolo == null) {
            return Risultato.falso("Veicolo non trovato con id:" + id);
        }

        veicolo.setTarga(targa);
        veicolo.setMarca(marca);
        veicolo.setModello(modello);
        veicolo.setAnnoImmatricolazione(annoImmatricolazione);
        veicolo.setAlimentazione(alimentazione);
        veicolo.setNumeroTelaio(numeroTelaio);
        veicolo.setChilometraggio(chilometraggio);

        return Risultato.successo();
    }

    public boolean existVeicolo(String targa) {return veicoloRepository.existByTarga(targa);}
}