package com.dtp.documentManagement.repositories;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import com.dtp.documentManagement.entities.Document;
import com.dtp.documentManagement.entities.Folder;
import com.dtp.documentManagement.entities.Project;

import java.util.List;

public interface FolderRepository extends CrudRepository<Folder,Long> {
    @Query("SELECT f FROM Folder f ORDER BY f.folderId DESC")
    List<Folder> findAllByOrderByFolderIdDesc();

    @Query("SELECT f FROM Folder f WHERE f.folderId = :folderId AND f.project.projectId = :projectId")
    Folder findByFolderIdAndProjectId(@Param("folderId") long folderId, @Param("projectId") long projectId);

    List<Folder> findFoldersByArchivedTrueAndParentNullAndProject_ProjectId(Long projectId);
    List<Folder> findFoldersByArchivedFalseAndParentNullAndProject_ProjectId(Long projectId);
    List<Folder> findFoldersByArchivedTrueAndProject_ProjectId(Long projectId);
    List<Folder> findFoldersByArchivedFalseAndProject_ProjectId(Long projectId);
/*
    List<Folder> findFoldersByArchivedAndFolderIdIsNullAndProjectLike
*/
    @Query("SELECT f FROM Folder f " +
            "WHERE " +
            "LOWER(f.name) LIKE LOWER(concat('%', :word, '%')) OR " +
            "LOWER(f.description) LIKE LOWER(concat('%', :word, '%')) OR " +
            "LOWER(f.tags) LIKE LOWER(concat('%', :word, '%')) " +
            "ORDER BY " +
            "f.creationDate DESC")
    List<Folder> searchArchivedFolders(String word);

    @Query("SELECT f FROM Folder f " +
            "WHERE " +
            "((LOWER(f.name) LIKE LOWER(concat('%', :word, '%')) OR " +
            "LOWER(f.description) LIKE LOWER(concat('%', :word, '%')) OR " +
            "LOWER(f.tags) LIKE LOWER(concat('%', :word, '%'))) AND f.project.projectId = :projectId)" +
            "ORDER BY " +
            "f.creationDate DESC")
    List<Folder> searchArchivedFoldersByProject(Long projectId, String word);
    @Query("SELECT count(f) FROM  Folder f where f.project.projectId = :projectId ")
    int getNumberFolderByProject(Long projectId);

    @Query("SELECT count(f) FROM Folder f")
    int getNumberFolder();
}
