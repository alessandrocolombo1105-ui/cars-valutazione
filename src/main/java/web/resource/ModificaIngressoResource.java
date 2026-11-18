package web.resource;


import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import persistance.entity.Ingresso;
import persistance.entity.StatoLavorazione;
import service.IngressoService;
import service.ProprietarioService;
import service.VeicoloService;

import java.net.URI;

@Path("/ingressi/{id}/modifica")
public class ModificaIngressoResource {
    private final Template showModifica;
    private final IngressoService ingressoService;
    private final VeicoloService veicoloService;
    private final ProprietarioService proprietarioService;

    public ModificaIngressoResource(
            @Location("modifica.qute.html") Template showModifica,
            IngressoService ingressoService,
            VeicoloService veicoloService,
            ProprietarioService proprietarioService
    )
    {
        this.showModifica = showModifica;
        this.ingressoService = ingressoService;
        this.veicoloService = veicoloService;
        this.proprietarioService = proprietarioService;
    }

    //apre la pagina con il form gia compilato
    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response showModificaResource(@PathParam("id") Long id)
    {
        return mostraPagina(id, null);
    }

    //riceve il form e salva le modifiche
    @POST
    @Produces(MediaType.TEXT_HTML)
    public Response modificaResource(
            @PathParam("id") Long id,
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
            @FormParam("stato") String stato,
            @FormParam("descrizioneProblema") String descrizioneProblema,
            @FormParam("note") String note
    )
    {
        Ingresso ingresso = ingressoService.getById(id);
        if (ingresso == null) {
            return Response.seeOther(URI.create("/")).build();
        }
        Long idVeicolo = ingresso.getVeicolo().getId();
        Long idProprietario = ingresso.getVeicolo().getProprietario().getId();

        //i numeri arrivano dal form come testo: si convertono qui
        Integer anno;
        Integer km;
        try {
            anno = numero(annoImmatricolazione);
            km = numero(chilometraggio);
        } catch (NumberFormatException e) {
            return mostraPagina(id, "Anno o chilometraggio non sono numeri validi");
        }

        //lo stato arriva dalla tendina come testo: si converte nell'enum
        StatoLavorazione statoLavorazione;
        try {
            statoLavorazione = StatoLavorazione.valueOf(stato);
        } catch (IllegalArgumentException | NullPointerException e) {
            return mostraPagina(id, "Stato di lavorazione non valido");
        }

        //vuoto = null, cosi nel database non finisce una stringa vuota
        if (numeroTelaio != null && numeroTelaio.isBlank()) numeroTelaio = null;

        try {
            proprietarioService.update(idProprietario, nome, cognome, codiceFiscale, telefono, email, indirizzo);
            veicoloService.update(idVeicolo, targa, marca, modello, anno, alimentazione, numeroTelaio, km);
            ingressoService.update(id, statoLavorazione, descrizioneProblema, note);
        } catch (Exception e) {
            //il database rifiuta targa, telaio o codice fiscale gia usati da un altro record
            return mostraPagina(id, "Salvataggio non riuscito: targa, telaio o codice fiscale gia usati da un altro record");
        }

        return Response.seeOther(URI.create("/")).build();
    }

    private Response mostraPagina(Long id, String errorMessage) {
        Ingresso ingresso = ingressoService.getById(id);
        if (ingresso == null) {
            return Response.seeOther(URI.create("/")).build();
        }
        return Response.ok(showModifica
                .data("ingresso", ingresso)
                .data("stati", StatoLavorazione.values())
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