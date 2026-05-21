package com.soldealegria.pdf_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "documento_pdf")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DocumentoPdf {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDocumento;

    private String nombreArchivo;
    private String tipoDocumento;
}