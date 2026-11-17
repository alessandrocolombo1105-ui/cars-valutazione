package web.resource;


import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import persistance.entity.Ingresso;
import persistance.entity.StatoLavorazione;
import service.IngressoService;

import java.util.List;

@Path("/")
public class VisualizzaHomeResource {
    private final Template showHome;
    private final IngressoService ingressoService;

    public VisualizzaHomeResource(@Location("home.qute.html") Template showHome, IngressoService ingressoService)
    {
        this.showHome = showHome;
        this.ingressoService = ingressoService;
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance showHomeResource(@QueryParam("stato") String stato)
    {
        if(stato == null || stato.isBlank()) {
            List<Ingresso> ingressi = ingressoService.findAll();
            return showHome
                    .data("ingressi", ingressi)
                    .data("stato", "")
                    .data("errorMessage", null);
        }

        StatoLavorazione statoLavorazione;
        try {
            statoLavorazione = StatoLavorazione.valueOf(stato);
        } catch (IllegalArgumentException e) {
            return showHome
                    .data("ingressi", List.of())
                    .data("stato", "")
                    .data("errorMessage", "Stato di lavorazione non valido");
        }

        List<Ingresso> ingressi = ingressoService.findIngressiByStato(statoLavorazione);
        return showHome
                .data("ingressi", ingressi)
                .data("stato", stato)
                .data("errorMessage", null);
    }
}