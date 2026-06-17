package com.soldealegria.pdf_service.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.soldealegria.pdf_service.config.ErrorResponse;
import com.soldealegria.pdf_service.model.DocumentoPdf;
import com.soldealegria.pdf_service.service.PdfService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/pdf")
@Tag(name = "PDF", description = "Operaciones para gestionar documentos PDF")
public class PdfController {

    @Autowired
    private PdfService service;

    @Operation(
            summary = "Listar documentos PDF",
            description = "Devuelve la lista de todos los documentos PDF")
    @GetMapping
    public CollectionModel<EntityModel<DocumentoPdf>> listar() {

        List<EntityModel<DocumentoPdf>> documentos = service.listar()
                .stream()
                .map(doc -> EntityModel.of(doc,
                        linkTo(methodOn(PdfController.class)
                                .obtenerPorId(doc.getIdDocumento()))
                                .withSelfRel(),
                        linkTo(methodOn(PdfController.class)
                                .listar())
                                .withRel("documentos")))
                .collect(Collectors.toList());

        return CollectionModel.of(documentos,
                linkTo(methodOn(PdfController.class).listar()).withSelfRel());
    }

    @Operation(
            summary = "Buscar documento por id",
            description = "Devuelve un documento PDF según su id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Documento encontrado"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Documento no encontrado",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public EntityModel<DocumentoPdf> obtenerPorId(@PathVariable Long id) {

        DocumentoPdf documento = service.listar()
                .stream()
                .filter(doc -> doc.getIdDocumento().equals(id))
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("Documento no encontrado"));

        return EntityModel.of(documento,
                linkTo(methodOn(PdfController.class)
                        .obtenerPorId(id))
                        .withSelfRel(),
                linkTo(methodOn(PdfController.class)
                        .listar())
                        .withRel("documentos"));
    }

    @Operation(
            summary = "Guardar documento PDF",
            description = "Registra un nuevo documento PDF")
    @PostMapping
    public ResponseEntity<EntityModel<DocumentoPdf>> guardar(
            @RequestBody DocumentoPdf documento) {

        DocumentoPdf nuevo = service.guardar(documento);

        EntityModel<DocumentoPdf> recurso = EntityModel.of(nuevo,
                linkTo(methodOn(PdfController.class)
                        .obtenerPorId(nuevo.getIdDocumento()))
                        .withSelfRel());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(recurso);
    }
}