package com.dtp.documentManagement.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.dtp.documentManagement.entities.DocumentPDF;

@Repository
public interface DocumentPDFRepository extends CrudRepository<DocumentPDF,Long> {
}
