package com.dtp.documentManagement.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import com.dtp.documentManagement.entities.Project;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface ProjectRepository extends PagingAndSortingRepository<Project,Long> {

    @Query("SELECT count(*) FROM  Project")
    int getNumberProjects();


    @Query("SELECT DISTINCT p.name AS name, COUNT(d) AS documents FROM Project p LEFT JOIN p.documents d GROUP BY p")
    List<Map<String, Object>> getNumberDocumentByProject();

    @Query("SELECT p FROM Project p WHERE LOWER(p.name) LIKE %:searchWord%")
    Page<Project> searchProjectByProjectName(String searchWord, Pageable pageable);
}
