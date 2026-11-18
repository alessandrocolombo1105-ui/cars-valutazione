package web.resource;


import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import persistance.entity.Ingresso;
import persistance.entity.Veicolo;
import service.IngressoService;
import service.VeicoloService;

import java.net.URI;
import java.util.List;

@Path("/veicoli/{targa}")
public class VisualizzaVeicoloResource {
    private final Template showDettaglio;
    private final IngressoService ingressoService;
    private final VeicoloService veicoloService;

    public VisualizzaVeicoloResource(
            @Location("dettaglio.qute.html") Template showDettaglio,
            IngressoService ingressoService,
            VeicoloService veicoloService
    )
    {
        this.showDettaglio = showDettaglio;
        this.ingressoService = ingressoService;
        this.veicoloService = veicoloService;
    }


    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response showDettaglioResource(@PathParam("targa") String targa)
    {
        if (!veicoloService.existVeicolo(targa)) {
            return Response.seeOther(URI.create("/")).build();
        }

        Veicolo veicolo = veicoloService.findVeicoloByTarga(targa);
        List<Ingresso> storico = ingressoService.findStoricoByTarga(targa);

        return Response.ok(showDettaglio
                .data("veicolo", veicolo)
                .data("storico", storico)
        ).build();
    }
}