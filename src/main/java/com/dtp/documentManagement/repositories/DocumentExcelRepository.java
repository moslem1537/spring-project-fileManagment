package com.dtp.documentManagement.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.dtp.documentManagement.entities.DocumentExcel;

@Repository
public interface DocumentExcelRepository extends CrudRepository<DocumentExcel,Long> {
}
