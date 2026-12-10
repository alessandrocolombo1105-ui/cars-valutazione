package service;

import jakarta.enterprise.context.ApplicationScoped;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import persistance.entity.Ingresso;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@ApplicationScoped
public class IngressoExportService {

    public byte[] export(List<Ingresso> ingressiToExport) {
        Workbook workbook = new XSSFWorkbook();

        Sheet sheet = workbook.createSheet("PRESENTI OGGI");

        Row titleRow = sheet.createRow(0);
        titleRow.createCell(0).setCellValue("TARGA");
        titleRow.createCell(1).setCellValue("VEICOLO");
        titleRow.createCell(2).setCellValue("PROPRIETARIO");
        titleRow.createCell(3).setCellValue("TELEFONO");
        titleRow.createCell(4).setCellValue("PROBLEMA");
        titleRow.createCell(5).setCellValue("ENTRATO IL");
        titleRow.createCell(6).setCellValue("STATO");

        DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        int currentRow = 0;
        for (Ingresso ingresso : ingressiToExport) {

            currentRow += 1;
            Row row = sheet.createRow(currentRow);

            int currentColumn = 0;

            String exportingTarga = "";
            exportingTarga += ingresso.getVeicolo().getTarga();
            Cell exportingTargaCell = row.createCell(currentColumn++);
            exportingTargaCell.setCellValue(exportingTarga);

            String exportingVeicolo = "";
            exportingVeicolo += ingresso.getVeicolo().getMarca() + " " + ingresso.getVeicolo().getModello();
            Cell exportingVeicoloCell = row.createCell(currentColumn++);
            exportingVeicoloCell.setCellValue(exportingVeicolo);

            String exportingProprietario = "";
            exportingProprietario += ingresso.getVeicolo().getProprietario().getNome() + " " + ingresso.getVeicolo().getProprietario().getCognome();
            Cell exportingProprietarioCell = row.createCell(currentColumn++);
            exportingProprietarioCell.setCellValue(exportingProprietario);

            String exportingTelefono = "";
            if (ingresso.getVeicolo().getProprietario().getTelefono() != null) {
                exportingTelefono += ingresso.getVeicolo().getProprietario().getTelefono();
            }
            Cell exportingTelefonoCell = row.createCell(currentColumn++);
            exportingTelefonoCell.setCellValue(exportingTelefono);

            String exportingProblema = "";
            if (ingresso.getDescrizioneProblema() != null && !ingresso.getDescrizioneProblema().isBlank()) {
                exportingProblema += ingresso.getDescrizioneProblema();
            }
            Cell exportingProblemaCell = row.createCell(currentColumn++);
            exportingProblemaCell.setCellValue(exportingProblema);

            String exportingDataIngresso = "";
            exportingDataIngresso += ingresso.getDataIngresso().format(formatoData);
            Cell exportingDataIngressoCell = row.createCell(currentColumn++);
            exportingDataIngressoCell.setCellValue(exportingDataIngresso);

            String exportingStato = "";
            exportingStato += ingresso.getStato();
            Cell exportingStatoCell = row.createCell(currentColumn++);
            exportingStatoCell.setCellValue(exportingStato);
        }

        //invece di salvarlo in una cartella, il file viene scritto in memoria e restituito
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            System.err.println("Excel File error occurred: " + e.getMessage());
            return null;
        } finally {
            try {
                workbook.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}