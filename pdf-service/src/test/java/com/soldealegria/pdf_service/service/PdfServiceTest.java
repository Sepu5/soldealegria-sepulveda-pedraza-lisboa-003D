package com.soldealegria.pdf_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.soldealegria.pdf_service.model.DocumentoPdf;
import com.soldealegria.pdf_service.repository.DocumentoPdfRepository;

@ExtendWith(MockitoExtension.class) // Usamos Mockito para simular objetos
class PdfServiceTest {

    @Mock
    private DocumentoPdfRepository repository; // Simulamos el repositorio

    @InjectMocks
    private PdfService pdfService; // Inyectamos el mock en el servicio real

    @Test
    @DisplayName("Deberia guardar un documento PDF correctamente")
    void guardarDocumentoTest() {
        // Preparacion
        DocumentoPdf documento = new DocumentoPdf();
        documento.setNombreArchivo("cotizacion-001.pdf");
        documento.setTipoDocumento("Cotizacion");

        // Cuando el repositorio guarde cualquier documento, le ponemos el id 1
        when(repository.save(any(DocumentoPdf.class))).thenAnswer(invocation -> {
            DocumentoPdf d = invocation.getArgument(0);
            d.setIdDocumento(1L);
            return d;
        });

        // Ejecucion
        DocumentoPdf resultado = pdfService.guardar(documento);

        // Verificacion
        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdDocumento());
        assertEquals("cotizacion-001.pdf", resultado.getNombreArchivo());
        verify(repository, times(1)).save(documento);
    }

    @Test
    @DisplayName("Deberia listar todos los documentos PDF")
    void listarDocumentosTest() {
        when(repository.findAll()).thenReturn(List.of(new DocumentoPdf(), new DocumentoPdf()));

        List<DocumentoPdf> resultado = pdfService.listar();

        assertEquals(2, resultado.size());
        verify(repository, times(1)).findAll();
    }
}
