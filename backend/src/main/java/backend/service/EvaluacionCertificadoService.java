package backend.service;

import backend.dto.EvaluacionRequest;
import backend.mapper.*;
import backend.model.*;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EvaluacionCertificadoService {

    private final EvaluacionCertificadoMapper evalCertMapper;
    private final TareaMapper tareaMapper;
    private final PerfilMapper perfilMapper;
    private final UsuarioMapper usuarioMapper;

    private Oferente obtenerOferenteAutenticado(String correo) {
        Usuario usuario = usuarioMapper.buscarPorCorreo(correo);
        if (usuario == null) throw new RuntimeException("Usuario no encontrado.");
        Oferente oferente = perfilMapper.obtenerOferentePorIdUsuario(usuario.getIdUsuario());
        if (oferente == null) throw new RuntimeException("Perfil de oferente no encontrado.");
        return oferente;
    }

    private ConsultorCasual obtenerConsultorAutenticado(String correo) {
        Usuario usuario = usuarioMapper.buscarPorCorreo(correo);
        if (usuario == null) throw new RuntimeException("Usuario no encontrado.");
        ConsultorCasual consultor = perfilMapper.obtenerConsultorPorIdUsuario(usuario.getIdUsuario());
        if (consultor == null) throw new RuntimeException("Perfil de consultor casual no encontrado.");
        return consultor;
    }

    // --- R12 & R14: EVALUAR TAREA CONCLUIDA Y RECALCULAR PONDERACIÓN ---
    @Transactional
    public EvaluacionDesempeno evaluarTarea(String correo, Integer idTarea, EvaluacionRequest req) {
        Oferente oferente = obtenerOferenteAutenticado(correo);
        TareaContrato tarea = tareaMapper.buscarPorId(idTarea);

        if (tarea == null) throw new RuntimeException("Tarea o contrato no encontrado.");
        if (!tarea.getIdOferente().equals(oferente.getIdOferente())) {
            throw new RuntimeException("Solo el oferente que publicó esta tarea puede evaluarla.");
        }
        if (tarea.getIdConsultorAdjudicado() == null) {
            throw new RuntimeException("Esta tarea no tiene un consultor casual adjudicado.");
        }
        if (!"EN_REVISION".equals(tarea.getEstado()) && !"EN_EJECUCION".equals(tarea.getEstado()) && !"ADJUDICADA".equals(tarea.getEstado())) {
            throw new RuntimeException("La tarea no está en un estado válido para ser evaluada (estado actual: " + tarea.getEstado() + ").");
        }
        if (evalCertMapper.contarEvaluacionPorTarea(idTarea) > 0) {
            throw new RuntimeException("Esta tarea ya fue evaluada anteriormente.");
        }

        // 1. Guardar evaluación
        EvaluacionDesempeno eval = new EvaluacionDesempeno();
        eval.setIdTarea(idTarea);
        eval.setIdOferente(oferente.getIdOferente());
        eval.setIdConsultor(tarea.getIdConsultorAdjudicado());
        eval.setCalificacion(req.getCalificacion());
        eval.setObservaciones(req.getObservaciones() != null ? req.getObservaciones().trim() : "");
        evalCertMapper.insertarEvaluacion(eval);

        // 2. Marcar tarea como FINALIZADA (R12.1)
        tareaMapper.cambiarEstado(idTarea, "FINALIZADA");

        // 3. Calcular y actualizar ponderación por duración en horas (R14.1, R14.2)
        double nuevaPonderacion = calcularPonderacion(tarea.getIdConsultorAdjudicado());
        perfilMapper.actualizarPromedioPonderado(tarea.getIdConsultorAdjudicado(), nuevaPonderacion);

        return eval;
    }

    public double calcularPonderacion(Integer idConsultor) {
        List<EvaluacionDesempeno> historial = evalCertMapper.listarHistorialPorConsultor(idConsultor);
        if (historial.isEmpty()) return 0.0;

        double sumaPonderada = 0.0;
        int totalHoras = 0;

        for (EvaluacionDesempeno item : historial) {
            int horas = (item.getDuracionHoras() != null && item.getDuracionHoras() > 0) ? item.getDuracionHoras() : 1;
            sumaPonderada += item.getCalificacion() * horas;
            totalHoras += horas;
        }

        double resultado = sumaPonderada / totalHoras;
        return Math.round(resultado * 100.0) / 100.0; // Redondeo a 2 decimales
    }

    // --- R13: CONSULTAR HISTORIAL DE EVALUACIONES ---
    public Map<String, Object> obtenerMiHistorial(String correo) {
        ConsultorCasual consultor = obtenerConsultorAutenticado(correo);
        List<EvaluacionDesempeno> evaluaciones = evalCertMapper.listarHistorialPorConsultor(consultor.getIdConsultor());
        int totalHoras = evaluaciones.stream().mapToInt(e -> e.getDuracionHoras() != null ? e.getDuracionHoras() : 0).sum();

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("consultor", consultor);
        respuesta.put("promedioPonderado", consultor.getPromedioPonderado());
        respuesta.put("totalTareasConcluidas", evaluaciones.size());
        respuesta.put("totalHorasAcumuladas", totalHoras);
        respuesta.put("evaluaciones", evaluaciones);
        return respuesta;
    }

    // --- R15: GENERAR CERTIFICADO PDF CON AVAL UAJMS ---
    @Transactional
    public byte[] generarCertificadoPdf(String correo) {
        ConsultorCasual consultor = obtenerConsultorAutenticado(correo);
        List<EvaluacionDesempeno> evaluaciones = evalCertMapper.listarHistorialPorConsultor(consultor.getIdConsultor());

        if (evaluaciones.isEmpty()) {
            throw new RuntimeException("Aún no tienes tareas concluidas y evaluadas para emitir un certificado.");
        }

        double ponderacion = calcularPonderacion(consultor.getIdConsultor());
        String codigoVerificacion = "UAJMS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String aval = "Universidad Autónoma Juan Misael Saracho (UAJMS)";

        // Registrar emisión en base de datos
        CertificadoExperiencia cert = new CertificadoExperiencia();
        cert.setIdConsultor(consultor.getIdConsultor());
        cert.setCalificacionPonderada(ponderacion);
        cert.setAvalInstitucional(aval);
        cert.setCodigoVerificacion(codigoVerificacion);
        evalCertMapper.insertarCertificado(cert);

        // Construir documento PDF
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.LETTER, 50, 50, 50, 50);
            PdfWriter.getInstance(document, out);
            document.open();

            Font fontUniversidad = new Font(Font.HELVETICA, 16, Font.BOLD, new Color(139, 0, 0)); // Rojo institucional UAJMS
            Font fontSubtitulo = new Font(Font.HELVETICA, 12, Font.BOLD, Color.DARK_GRAY);
            Font fontTexto = new Font(Font.HELVETICA, 11, Font.NORMAL, Color.BLACK);
            Font fontNegrita = new Font(Font.HELVETICA, 11, Font.BOLD, Color.BLACK);
            Font fontTablaHeader = new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE);
            Font fontTablaBody = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.BLACK);

            // Encabezado
            Paragraph tituloUni = new Paragraph("UNIVERSIDAD AUTÓNOMA JUAN MISAEL SARACHO", fontUniversidad);
            tituloUni.setAlignment(Element.ALIGN_CENTER);
            document.add(tituloUni);

            Paragraph subtitulo = new Paragraph("CERTIFICADO DE EXPERIENCIA LABORAL Y CONSULTORÍA ESTUDIANTIL\n\n", fontSubtitulo);
            subtitulo.setAlignment(Element.ALIGN_CENTER);
            document.add(subtitulo);

            // Nombre completo del estudiante
            String nombreCompleto = consultor.getNombres() + " " + consultor.getApellidoPaterno() +
                    (consultor.getApellidoMaterno() != null ? " " + consultor.getApellidoMaterno() : "");

            Paragraph cuerpo = new Paragraph();
            cuerpo.setFont(fontTexto);
            cuerpo.setAlignment(Element.ALIGN_JUSTIFIED);
            cuerpo.add("La Plataforma Institucional de Intermediación Laboral Temporal y Consultoría Estudiantil de la UAJMS certifica que el/la estudiante:\n\n");
            cuerpo.add(new Chunk(nombreCompleto.toUpperCase() + "\n", new Font(Font.HELVETICA, 13, Font.BOLD)));
            cuerpo.add("Carrera: " + consultor.getCarrera() + " (" + consultor.getAvanceAcademico() + ")\n\n");
            cuerpo.add("Ha ejecutado y concluido satisfactoriamente las siguientes tareas y contratos temporales bajo supervisión de oferentes registrados, acumulando un desempeño ponderado respaldado por esta Casa Superior de Estudios:\n\n");
            document.add(cuerpo);

            // Tabla de tareas evaluadas
            PdfPTable tabla = new PdfPTable(4);
            tabla.setWidthPercentage(100);
            tabla.setWidths(new float[]{3.5f, 2.5f, 1.2f, 1.3f});

            String[] encabezados = {"Tarea / Contrato", "Oferente", "Horas", "Nota (/100)"};
            for (String h : encabezados) {
                PdfPCell cell = new PdfPCell(new Phrase(h, fontTablaHeader));
                cell.setBackgroundColor(new Color(139, 0, 0));
                cell.setPadding(6);
                tabla.addCell(cell);
            }

            int sumaHoras = 0;
            for (EvaluacionDesempeno ev : evaluaciones) {
                tabla.addCell(new PdfPCell(new Phrase(ev.getTituloTarea(), fontTablaBody)));
                tabla.addCell(new PdfPCell(new Phrase(ev.getNombreOferente(), fontTablaBody)));
                tabla.addCell(new PdfPCell(new Phrase(ev.getDuracionHoras() + " h", fontTablaBody)));
                tabla.addCell(new PdfPCell(new Phrase(ev.getCalificacion() + " pts", fontTablaBody)));
                sumaHoras += ev.getDuracionHoras();
            }
            document.add(tabla);

            // Resumen ponderado y código de verificación
            Paragraph resumen = new Paragraph();
            resumen.setSpacingBefore(15);
            resumen.add(new Chunk("Total de Horas de Experiencia Computable: ", fontNegrita));
            resumen.add(new Chunk(sumaHoras + " horas\n", fontTexto));
            resumen.add(new Chunk("Calificación Ponderada Final: ", fontNegrita));
            resumen.add(new Chunk(ponderacion + " / 100 puntos\n\n", new Font(Font.HELVETICA, 12, Font.BOLD, new Color(0, 102, 51))));

            String fechaHoy = java.time.LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            resumen.add(new Chunk("Tarija - Bolivia, " + fechaHoy + "\n", fontTexto));
            resumen.add(new Chunk("Código de Verificación Institucional: " + codigoVerificacion, new Font(Font.COURIER, 10, Font.BOLD)));
            document.add(resumen);

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error al generar el PDF del certificado: " + e.getMessage());
        }
    }

    public List<CertificadoExperiencia> misCertificadosEmitidos(String correo) {
        ConsultorCasual consultor = obtenerConsultorAutenticado(correo);
        return evalCertMapper.listarCertificadosPorConsultor(consultor.getIdConsultor());
    }
}
