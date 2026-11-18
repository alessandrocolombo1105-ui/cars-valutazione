package web.resource;


import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import service.IngressoService;
import service.ProprietarioService;
import service.VeicoloService;
import web.model.Risultato;

import java.net.URI;

@Path("/ingressi/nuovo")
public class NuovoIngressoResource {
    private final Template showNuovo;
    private final IngressoService ingressoService;
    private final VeicoloService veicoloService;
    private final ProprietarioService proprietarioService;

    public NuovoIngressoResource(
            @Location("nuovo.qute.html") Template showNuovo,
            IngressoService ingressoService,
            VeicoloService veicoloService,
            ProprietarioService proprietarioService
    )
    {
        this.showNuovo = showNuovo;
        this.ingressoService = ingressoService;
        this.veicoloService = veicoloService;
        this.proprietarioService = proprietarioService;
    }

    //apre la pagina con il form vuoto
    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response showNuovoResource()
    {
        return mostraPagina(null);
    }

    //riceve il form e registra l'ingresso
    @POST
    @Produces(MediaType.TEXT_HTML)
    public Response nuovoResource(
            @FormParam("targa") String targa,
            @FormParam("marca") String marca,
            @FormParam("modello") String modello,
            @FormParam("annoImmatricolazione") String annoImmatricolazione,
            @FormParam("alimentazione") String alimentazione,
            @FormParam("numeroTelaio") String numeroTelaio,
            @FormParam("chilometraggio") String chilometraggio,
            @FormParam("nome") String nome,
            @FormParam("cognome") String cognome,
            @FormParam("codiceFiscale") String codiceFiscale,
            @FormParam("telefono") String telefono,
            @FormParam("email") String email,
            @FormParam("indirizzo") String indirizzo,
            @FormParam("descrizioneProblema") String descrizioneProblema,
            @FormParam("note") String note
    )
    {
        if (targa == null || targa.isBlank()) {
            return mostraPagina("Targa non valida");
        }
        if (codiceFiscale == null || codiceFiscale.isBlank()) {
            return mostraPagina("Codice fiscale non valido");
        }
        //stesso formato usato nei service: senza spazi e maiuscolo
        targa = targa.replace(" ", "").toUpperCase();
        codiceFiscale = codiceFiscale.trim().toUpperCase();

        //i numeri arrivano dal form come testo: si convertono qui
        Integer anno;
        Integer km;
        try {
            anno = numero(annoImmatricolazione);
            km = numero(chilometraggio);
        } catch (NumberFormatException e) {
            return mostraPagina("Anno o chilometraggio non sono numeri validi");
        }

        //se il proprietario non esiste ancora, si crea
        if (!proprietarioService.existProprietario(codiceFiscale)) {
            Risultato risultatoProprietario = proprietarioService.create(nome, cognome, codiceFiscale, telefono, email, indirizzo);
            if (!risultatoProprietario.isOk()) {
                return mostraPagina(risultatoProprietario.getMessaggioerrore());
            }
        }

//se il veicolo non esiste ancora, si crea collegato al proprietario
        if (!veicoloService.existVeicolo(targa)) {
            Risultato risultatoVeicolo = veicoloService.create(targa, marca, modello, anno, alimentazione, numeroTelaio, km, codiceFiscale);
            if (!risultatoVeicolo.isOk()) {
                return mostraPagina(risultatoVeicolo.getMessaggioerrore());
            }
        }
        //infine si registra l'ingresso in officina (stato ARRIVATO)
        Risultato risultatoIngresso = ingressoService.create(targa, descrizioneProblema, note, km);
        if (!risultatoIngresso.isOk()) {
            return mostraPagina(risultatoIngresso.getMessaggioerrore());
        }

        return Response.seeOther(URI.create("/")).build();
    }

    private Response mostraPagina(String errorMessage) {
        return Response.ok(showNuovo
                .data("errorMessage", errorMessage)
        ).build();
    }

    //campo vuoto = null, altrimenti il numero scritto
    private Integer numero(String valore) {
        if (valore == null || valore.isBlank()) {
            return null;
        }
        return Integer.parseInt(valore.trim());
    }
}