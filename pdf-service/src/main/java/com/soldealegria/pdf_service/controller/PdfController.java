package com.soldealegria.pdf_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.soldealegria.pdf_service.model.DocumentoPdf;
import com.soldealegria.pdf_service.service.PdfService;

@RestController
@RequestMapping("/pdf")
public class PdfController {

    @Autowired
    private PdfService service;

    @PostMapping
    public DocumentoPdf guardar(@RequestBody DocumentoPdf documento) {
        return service.guardar(documento);
    }

    @GetMapping
    public List<DocumentoPdf> listar() {
        return service.listar();
    }
}