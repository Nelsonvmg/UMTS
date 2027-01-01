package Controller;

import EJB.PersonasFacadeLocal;
import Entity.Personas;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.file.UploadedFile;

@Named
@ViewScoped
public class ImportarController implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private PersonasFacadeLocal personasFacade;

    private UploadedFile file;
    private List<Personas> importadosRecientes = new ArrayList<>();

    public void importarCSV() {
        if (file == null || file.getSize() == 0) {
            addMsg(FacesMessage.SEVERITY_WARN, "Archivo requerido", "Seleccione un archivo CSV o Excel (.xlsx).");
            return;
        }

        importadosRecientes = new ArrayList<>();
        int creados = 0;
        int omitidos = 0;
        String fileName = file.getFileName() != null ? file.getFileName().toLowerCase(Locale.ROOT) : "";

        try {
            List<String[]> filas = fileName.endsWith(".xlsx") || fileName.endsWith(".xls")
                    ? leerExcel()
                    : leerCsv();

            for (String[] data : filas) {
                if (data.length < 4) {
                    omitidos++;
                    continue;
                }
                String nombres = safe(data, 0);
                String apellidos = safe(data, 1);
                String tipoDoc = safe(data, 2);
                String numDoc = safe(data, 3);
                if (nombres.isEmpty() || apellidos.isEmpty() || numDoc.isEmpty()) {
                    omitidos++;
                    continue;
                }
                if (personasFacade.findByNumeroDocumento(numDoc) != null) {
                    omitidos++;
                    continue;
                }

                Personas persona = new Personas();
                persona.setNombres(nombres);
                persona.setApellidos(apellidos);
                persona.setTipoDocumento(tipoDoc.isEmpty() ? "C.C." : tipoDoc);
                persona.setNumeroDocumento(numDoc);
                persona.setTipoTelefono(safe(data, 4).isEmpty() ? "Celular" : safe(data, 4));
                persona.setNumeroTelefono(safe(data, 5));
                String estadoRaw = safe(data, 6);
                persona.setEstado(estadoRaw.isEmpty() || "true".equalsIgnoreCase(estadoRaw) || "1".equals(estadoRaw) || "activo".equalsIgnoreCase(estadoRaw));
                String foto = safe(data, 7);
                if (!foto.isEmpty()) {
                    persona.setFotoUrl(foto);
                }

                personasFacade.create(persona);
                importadosRecientes.add(persona);
                creados++;
            }

            addMsg(FacesMessage.SEVERITY_INFO, "Importación completada",
                    "Registros importados: " + creados + " | Omitidos o duplicados: " + omitidos + ".");
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Error al importar", "Detalle: " + e.getMessage());
        }
    }

    private List<String[]> leerCsv() throws Exception {
        List<String[]> filas = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            String sep = (header != null && header.contains(";") && !header.contains(",")) ? ";" : ",";
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                filas.add(line.split(sep, -1));
            }
        }
        return filas;
    }

    private List<String[]> leerExcel() throws Exception {
        List<String[]> filas = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();
        try (Workbook wb = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = wb.getSheetAt(0);
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                String[] vals = new String[8];
                for (int c = 0; c < 8; c++) {
                    Cell cell = row.getCell(c);
                    vals[c] = cell != null ? formatter.formatCellValue(cell).trim() : "";
                }
                filas.add(vals);
            }
        }
        return filas;
    }

    public StreamedContent getPlantillaCsv() {
        String csv = "nombres,apellidos,tipo_documento,numero_documento,tipo_telefono,numero_telefono,estado,foto_url\n"
                + "Carlos,Mendoza,C.C.,1020304050,Celular,3001112233,true,\n"
                + "Laura,Salazar,C.C.,1020304051,Celular,3001112244,true,\n";
        byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);
        return DefaultStreamedContent.builder()
                .name("plantilla_tecnicos_umts.csv")
                .contentType("text/csv")
                .stream(() -> new ByteArrayInputStream(bytes))
                .build();
    }

    public String cerrarVista() {
        return "/views/frontend/frontend_administrador?faces-redirect=true";
    }

    private String safe(String[] arr, int idx) {
        return (idx < arr.length && arr[idx] != null) ? arr[idx].trim() : "";
    }

    private void addMsg(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
    }

    public UploadedFile getFile() {
        return file;
    }

    public void setFile(UploadedFile file) {
        this.file = file;
    }

    public List<Personas> getImportadosRecientes() {
        return importadosRecientes;
    }
}
