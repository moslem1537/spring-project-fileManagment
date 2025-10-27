package com.dtp.documentManagement.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.dtp.documentManagement.entities.DocumentTxt;

@Repository
public interface DocumentTxtRepository extends CrudRepository<DocumentTxt,Long> {
}
