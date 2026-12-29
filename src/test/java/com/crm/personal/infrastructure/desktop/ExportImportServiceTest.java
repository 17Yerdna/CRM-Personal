package com.crm.personal.infrastructure.desktop;

import com.crm.personal.application.contact.command.CreateContactCommand;
import com.crm.personal.application.contact.port.CreateContactUseCase;
import com.crm.personal.infrastructure.persistence.model.CampoDinamico;
import com.crm.personal.infrastructure.persistence.repository.CampoDinamicoRepository;
import com.crm.personal.infrastructure.persistence.repository.ContactoRepository;
import com.crm.personal.infrastructure.persistence.repository.TimelineRecordRepository;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ExportImportServiceTest {

    @Test
    void rejectsInvalidDynamicFieldTypeDuringImport() throws Exception {
        CampoDinamicoRepository campoRepository = mock(CampoDinamicoRepository.class);
        CreateContactUseCase createContactUseCase = mock(CreateContactUseCase.class);
        ExportImportService service = service(campoRepository, createContactUseCase);
        when(campoRepository.findByActivoTrue()).thenReturn(List.of(campo(1L, "Edad", "NUMBER")));

        var result = service.importarDesdeExcel(new ByteArrayInputStream(workbook("Edad (NUMBER)", "no-numero")));

        assertEquals(0, result.getImportados());
        assertEquals(1, result.getErrores());
        assertTrue(result.getMensajesError().getFirst().contains("Edad"));
        verify(createContactUseCase, never()).create(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void normalizesTypedDynamicFieldsDuringImport() throws Exception {
        CampoDinamicoRepository campoRepository = mock(CampoDinamicoRepository.class);
        CreateContactUseCase createContactUseCase = mock(CreateContactUseCase.class);
        ExportImportService service = service(campoRepository, createContactUseCase);
        when(campoRepository.findByActivoTrue()).thenReturn(List.of(
            campo(1L, "Edad", "NUMBER"),
            campo(2L, "Fecha de nacimiento", "DATE"),
            campo(3L, "Activo", "BOOLEAN")
        ));

        var result = service.importarDesdeExcel(new ByteArrayInputStream(workbook(
            new String[] {"Edad (NUMBER)", "Fecha de nacimiento (DATE)", "Activo (BOOLEAN)"},
            new String[] {"42,5", "31/01/1990", "sí"}
        )));

        assertEquals(1, result.getImportados());
        assertEquals(0, result.getErrores());
        ArgumentCaptor<CreateContactCommand> captor = ArgumentCaptor.forClass(CreateContactCommand.class);
        verify(createContactUseCase).create(captor.capture());
        assertEquals("42.5", captor.getValue().dynamicFields().get(1L));
        assertEquals("1990-01-31", captor.getValue().dynamicFields().get(2L));
        assertEquals("true", captor.getValue().dynamicFields().get(3L));
    }

    private ExportImportService service(CampoDinamicoRepository campoRepository, CreateContactUseCase createContactUseCase) {
        return new ExportImportService(
            mock(ContactoRepository.class),
            campoRepository,
            mock(TimelineRecordRepository.class),
            createContactUseCase
        );
    }

    private CampoDinamico campo(Long id, String nombre, String tipo) {
        CampoDinamico campo = new CampoDinamico();
        campo.setId(id);
        campo.setNombre(nombre);
        campo.setTipo(tipo);
        campo.setActivo(true);
        return campo;
    }

    private byte[] workbook(String dynamicHeader, String dynamicValue) throws Exception {
        return workbook(new String[] {dynamicHeader}, new String[] {dynamicValue});
    }

    private byte[] workbook(String[] dynamicHeaders, String[] dynamicValues) throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("Contactos");
            var header = sheet.createRow(0);
            header.createCell(0).setCellValue("Nombre *");
            header.createCell(1).setCellValue("DNI * (8 dígitos)");
            header.createCell(2).setCellValue("Dirección *");
            for (int i = 0; i < dynamicHeaders.length; i++) {
                header.createCell(3 + i).setCellValue(dynamicHeaders[i]);
            }

            var row = sheet.createRow(1);
            row.createCell(0).setCellValue("Andrea");
            row.createCell(1).setCellValue("12345678");
            row.createCell(2).setCellValue("Av. Lima 123");
            for (int i = 0; i < dynamicValues.length; i++) {
                row.createCell(3 + i).setCellValue(dynamicValues[i]);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }
}
