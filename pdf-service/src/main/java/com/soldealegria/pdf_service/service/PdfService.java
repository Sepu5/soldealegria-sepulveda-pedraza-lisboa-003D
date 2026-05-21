package com.soldealegria.pdf_service.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.soldealegria.pdf_service.model.DocumentoPdf;
import com.soldealegria.pdf_service.repository.DocumentoPdfRepository;

@Service
public class PdfService {

    @Autowired
    private DocumentoPdfRepository repository;

    public DocumentoPdf guardar(DocumentoPdf documento) {
        return repository.save(documento);
    }

    public List<DocumentoPdf> listar() {
        return repository.findAll();
    }
}