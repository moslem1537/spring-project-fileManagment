package com.dtp.documentManagement.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.dtp.documentManagement.entities.DocumentWord;

@Repository
public interface DocumentWordRepository extends CrudRepository<DocumentWord,Long> {
}
