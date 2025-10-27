package com.dtp.documentManagement.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.dtp.documentManagement.entities.DocumentPPT;

@Repository
public interface DocumentPPTRepository extends CrudRepository<DocumentPPT,Long> {
}
