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
import service.IngressoService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Path("/presenti")
public class VisualizzaPresentiResource {
    private final Template showPresenti;
    private final IngressoService ingressoService;

    public VisualizzaPresentiResource(@Location("presenti.qute.html") Template showPresenti, IngressoService ingressoService)
    {
        this.showPresenti = showPresenti;
        this.ingressoService = ingressoService;
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance showPresentiResource(@QueryParam("giorno") String giorno)
    {
        //nessuna data scelta: si mostrano i presenti di oggi
        if(giorno == null || giorno.isBlank()) {
            LocalDate oggi = LocalDate.now();
            List<Ingresso> ingressi = ingressoService.findPresentiInData(oggi);
            return showPresenti
                    .data("ingressi", ingressi)
                    .data("giorno", oggi)
                    .data("errorMessage", null);
        }

        //la data arriva dal form come testo (aaaa-mm-gg): si converte in LocalDate
        LocalDate giornoScelto;
        try {
            giornoScelto = LocalDate.parse(giorno);
        } catch (DateTimeParseException e) {
            return showPresenti
                    .data("ingressi", List.of())
                    .data("giorno", LocalDate.now())
                    .data("errorMessage", "Data non valida");
        }

        List<Ingresso> ingressi = ingressoService.findPresentiInData(giornoScelto);
        return showPresenti
                .data("ingressi", ingressi)
                .data("giorno", giornoScelto)
                .data("errorMessage", null);
    }
}