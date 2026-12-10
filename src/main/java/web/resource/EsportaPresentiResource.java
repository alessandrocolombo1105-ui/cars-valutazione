package web.resource;


import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;
import persistance.entity.Ingresso;
import service.IngressoExportService;
import service.IngressoService;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@Path("/presenti/excel")
public class EsportaPresentiResource {
    private final IngressoService ingressoService;
    private final IngressoExportService exportService;

    public EsportaPresentiResource(IngressoService ingressoService, IngressoExportService exportService)
    {
        this.ingressoService = ingressoService;
        this.exportService = exportService;
    }

    //scarica il file excel dei veicoli presenti oggi
    @GET
    @Produces("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public Response esportaResource()
    {
        List<Ingresso> ingressi = ingressoService.findPresentiOggi();

        byte[] file = exportService.export(ingressi);
        if (file == null) {
            return Response.seeOther(URI.create("/presenti")).build();
        }

        String nomeFile = "presenti_" + LocalDate.now() + ".xlsx";
        return Response.ok(file)
                .header("Content-Disposition", "attachment; filename=\"" + nomeFile + "\"")
                .build();
    }
}