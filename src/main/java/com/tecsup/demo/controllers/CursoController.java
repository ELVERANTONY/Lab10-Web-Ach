package com.tecsup.demo.controllers;

import com.tecsup.demo.domain.entities.Curso;
import com.tecsup.demo.services.CursoService;
import java.io.ByteArrayOutputStream;
import java.util.List;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@Controller
@RequestMapping("/cursos")
@SessionAttributes("curso")
public class CursoController {

    @Autowired
    private CursoService cursoService;

    @GetMapping("/listar")
    public String listar(Model model) {
        List<Curso> cursos = cursoService.findAll();
        model.addAttribute("titulo", "Listado de Cursos");
        model.addAttribute("cursos", cursos);
        return "cursos/listar";
    }

    @GetMapping("/form")
    public String crear(Model model) {
        Curso curso = new Curso();
        model.addAttribute("curso", curso);
        model.addAttribute("titulo", "Formulario de Curso");
        return "cursos/form";
    }

    @PostMapping("/form")
    public String guardarCurso(@Valid @ModelAttribute Curso curso,
                               BindingResult result,
                               Model model,
                               RedirectAttributes flash,
                               SessionStatus status) {
        if(result.hasErrors()) {
            model.addAttribute("titulo", "Formulario de Curso");
            return "cursos/form";
        }

        String mensaje = (curso.getId() != 0) ? "Curso editado con éxito" : "Curso creado con éxito";

        cursoService.save(curso);
        status.setComplete();
        flash.addFlashAttribute("success", mensaje);
        return "redirect:/cursos/listar";
    }

    @GetMapping("/form/{id}")
    public String editarCurso(@PathVariable(value = "id") Integer id,
                              Model model,
                              RedirectAttributes flash) {
        Curso curso = null;

        if(id > 0) {
            curso = cursoService.findOne(id);
            if(curso == null) {
                flash.addFlashAttribute("error", "El ID del curso no existe en la base de datos");
                return "redirect:/cursos/listar";
            }
        } else {
            flash.addFlashAttribute("error", "El ID del curso no puede ser cero");
            return "redirect:/cursos/listar";
        }

        model.addAttribute("curso", curso);
        model.addAttribute("titulo", "Editar Curso");
        return "cursos/form";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarCurso(@PathVariable(value = "id") Integer id,
                                RedirectAttributes flash) {
        if(id > 0) {
            cursoService.delete(id);
            flash.addFlashAttribute("success", "Curso eliminado con éxito");
        }
        return "redirect:/cursos/listar";
    }

    // Método para generar PDF con TODOS los cursos
    @GetMapping("/listar-pdf")
    public ResponseEntity<byte[]> generarPdf() {
        try {
            List<Curso> cursos = cursoService.findAll();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, baos);
            document.open();

            // Título
            Font titleFont = new Font(Font.HELVETICA, 16, Font.BOLD);
            Paragraph title = new Paragraph("Lista de Cursos", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));

            // Tabla
            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);

            // Headers
            PdfPCell cell = new PdfPCell(new Phrase("id"));
            cell.setHorizontalAlignment(Element.ALIGN_LEFT);
            table.addCell(cell);

            cell = new PdfPCell(new Phrase("nombre"));
            cell.setHorizontalAlignment(Element.ALIGN_LEFT);
            table.addCell(cell);

            cell = new PdfPCell(new Phrase("creditos"));
            cell.setHorizontalAlignment(Element.ALIGN_LEFT);
            table.addCell(cell);

            // Datos de todos los cursos
            for (Curso curso : cursos) {
                table.addCell(String.valueOf(curso.getId()));
                table.addCell(curso.getNombre());
                table.addCell(String.valueOf(curso.getCreditos()));
            }

            document.add(table);
            document.close();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "cursos.pdf");

            return ResponseEntity.ok().headers(headers).body(baos.toByteArray());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // Método para generar Excel con TODOS los cursos
    @GetMapping("/listar-excel")
    public ResponseEntity<byte[]> generarExcel() {
        try {
            List<Curso> cursos = cursoService.findAll();

            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Cursos");

            // Título
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Lista de cursos");

            // Headers con fondo amarillo
            Row headerRow = sheet.createRow(4);
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.YELLOW.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Cell cell = headerRow.createCell(0);
            cell.setCellValue("id");
            cell.setCellStyle(headerStyle);

            cell = headerRow.createCell(1);
            cell.setCellValue("nombre");
            cell.setCellStyle(headerStyle);

            cell = headerRow.createCell(2);
            cell.setCellValue("creditos");
            cell.setCellStyle(headerStyle);

            // Datos de todos los cursos
            int rowNum = 5;
            for (Curso curso : cursos) {
                Row dataRow = sheet.createRow(rowNum++);
                dataRow.createCell(0).setCellValue(curso.getId());
                dataRow.createCell(1).setCellValue(curso.getNombre());
                dataRow.createCell(2).setCellValue(curso.getCreditos());
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            workbook.write(baos);
            workbook.close();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", "cursos.xlsx");

            return ResponseEntity.ok().headers(headers).body(baos.toByteArray());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}