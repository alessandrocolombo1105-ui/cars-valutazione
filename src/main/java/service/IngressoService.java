package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import persistance.entity.Ingresso;
import persistance.entity.StatoLavorazione;
import persistance.entity.Veicolo;
import persistance.repository.IngressoRepository;
import persistance.repository.VeicoloRepository;
import web.model.Risultato;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class IngressoService {
    private final IngressoRepository ingressoRepository;
    private final VeicoloRepository veicoloRepository;
    private final VeicoloService veicoloService;

    public IngressoService(IngressoRepository ingressoRepository, VeicoloRepository veicoloRepository, VeicoloService veicoloService) {
        this.ingressoRepository = ingressoRepository;
        this.veicoloRepository = veicoloRepository;
        this.veicoloService = veicoloService;
    }

    @Transactional
    public Risultato create(
            String targa,
            String descrizioneProblema,
            String note,
            Integer chilometraggio) {

        if(targa == null || targa.isBlank()) {
            return Risultato.falso("Targa non valida");
        }
        targa = targa.replace(" ", "").toUpperCase();
        Optional<Veicolo> veicolo = veicoloRepository.findByTarga(targa);
        if(veicolo.isEmpty()) {
            return Risultato.falso("Veicolo non trovato, registrarlo prima dell'ingresso");
        }
        if(ingressoRepository.existApertoByTarga(targa)) {
            return Risultato.falso("Il veicolo e gia in officina");
        }
        if(descrizioneProblema == null || descrizioneProblema.isBlank()) {
            return Risultato.falso("Descrizione del problema non valida");
        }
        if(descrizioneProblema.length() > 1000) {
            return Risultato.falso("Descrizione del problema troppo lunga");
        }
        if(note != null && note.length() > 1000) {
            return Risultato.falso("Note troppo lunghe");
        }
        if(chilometraggio != null) {
            Risultato risultatoChilometraggio = veicoloService.aggiornaChilometraggio(targa, chilometraggio);
            if(!risultatoChilometraggio.isOk()) {
                return risultatoChilometraggio;
            }
        }

        Ingresso ingresso = new Ingresso();
        ingresso.setVeicolo(veicolo.get());
        ingresso.setDataIngresso(LocalDateTime.now());
        ingresso.setStato(StatoLavorazione.ARRIVATO);
        ingresso.setDescrizioneProblema(descrizioneProblema);
        ingresso.setNote(note);

        ingressoRepository.persist(ingresso);

        return Risultato.successo();
    }

    @Transactional
    public Risultato avanzaStato(String targa) {
        if(targa == null || targa.isBlank()) {
            return Risultato.falso("Targa non valida");
        }
        Optional<Ingresso> ingressoAperto = ingressoRepository.findApertoByTarga(targa.replace(" ", "").toUpperCase());
        if(ingressoAperto.isEmpty()) {
            return Risultato.falso("Il veicolo non e in officina");
        }

        Ingresso ingresso = ingressoAperto.get();
        LocalDateTime adesso = LocalDateTime.now();

        switch (ingresso.getStato()) {
            case ARRIVATO -> {
                ingresso.setStato(StatoLavorazione.ACCETTATO);
                ingresso.setDataAccettazione(adesso);
            }
            case ACCETTATO -> {
                ingresso.setStato(StatoLavorazione.IN_LAVORAZIONE);
                ingresso.setDataInizioLavorazione(adesso);
            }
            case IN_LAVORAZIONE -> {
                ingresso.setStato(StatoLavorazione.PRONTO);
                ingresso.setDataFineLavorazione(adesso);
            }
            case PRONTO -> {
                ingresso.setStato(StatoLavorazione.RITIRATO);
                ingresso.setDataRitiro(adesso);
            }
            case RITIRATO -> {
                return Risultato.falso("Il veicolo e gia stato ritirato");
            }
        }

        return Risultato.successo();
    }

    @Transactional
    public Risultato aggiornaNote(String targa, String note) {
        if(targa == null || targa.isBlank()) {
            return Risultato.falso("Targa non valida");
        }
        Optional<Ingresso> ingressoAperto = ingressoRepository.findApertoByTarga(targa.replace(" ", "").toUpperCase());
        if(ingressoAperto.isEmpty()) {
            return Risultato.falso("Il veicolo non e in officina");
        }
        if(note != null && note.length() > 1000) {
            return Risultato.falso("Note troppo lunghe");
        }

        ingressoAperto.get().setNote(note);

        return Risultato.successo();
    }

    public List<Ingresso> findAll() {return ingressoRepository.listAll();}

    public Ingresso findIngressoApertoByTarga(String targa) {
        return ingressoRepository.getApertoByTarga(targa.replace(" ", "").toUpperCase());
    }

    public List<Ingresso> findStoricoByTarga(String targa) {
        return ingressoRepository.findStoricoByTarga(targa.replace(" ", "").toUpperCase());
    }

    public List<Ingresso> findPresentiInData(LocalDate giorno) {return ingressoRepository.findPresentiInData(giorno);}

    public List<Ingresso> findPresentiOggi() {return ingressoRepository.findPresentiOggi();}

    public List<Ingresso> findIngressiByStato(StatoLavorazione stato) {return ingressoRepository.findByStato(stato);}

}