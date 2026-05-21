package com.soldealegria.pdf_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.soldealegria.pdf_service.model.DocumentoPdf;

@Repository
public interface DocumentoPdfRepository extends JpaRepository<DocumentoPdf, Long> {

}