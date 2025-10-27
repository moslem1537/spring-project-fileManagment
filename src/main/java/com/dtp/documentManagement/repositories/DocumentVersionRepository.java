package com.dtp.documentManagement.repositories;

import org.springframework.data.repository.PagingAndSortingRepository;

import com.dtp.documentManagement.entities.DocumentVersion;

public interface DocumentVersionRepository extends PagingAndSortingRepository<DocumentVersion,Long> {
}
