package web.resource;


import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import persistance.entity.Proprietario;
import service.ProprietarioService;

import java.util.List;

@Path("/proprietari")
public class VisualizzaProprietariResource {
    private final Template showProprietari;
    private final ProprietarioService proprietarioService;

    public VisualizzaProprietariResource(
            @Location("proprietari.qute.html") Template showProprietari,
            ProprietarioService proprietarioService
    )
    {
        this.showProprietari = showProprietari;
        this.proprietarioService = proprietarioService;
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance showProprietariResource()
    {
        List<Proprietario> proprietari = proprietarioService.findAll();
        return showProprietari.data("proprietari", proprietari);
    }
}