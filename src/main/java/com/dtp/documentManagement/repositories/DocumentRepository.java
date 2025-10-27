package com.dtp.documentManagement.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;

import com.dtp.documentManagement.entities.Document;

import java.util.List;
import java.util.Map;

public interface DocumentRepository extends PagingAndSortingRepository<Document,Long> {
    Document findByFileName(String fileName);
    @Query("SELECT d FROM Document d WHERE d.documentId = :documentId AND d.project.projectId = :projectId")
    Document findByDocumentIdAndProjectId(@Param("documentId") long documentId, @Param("projectId") long projectId);

    /*@Query("SELECT d FROM Document d WHERE d.folder IS NULL AND d.archived = true")
    List<Document> findArchivedRootDocuments();*/

    @Query("SELECT d FROM Document d WHERE d.folder IS NULL AND d.archived = true AND d.project.projectId = :id AND d.project IS NOT NULL ORDER BY d.documentId DESC")
    List<Document> findArchivedRootDocumentsByProject(@Param("id") Long id);

    @Query("SELECT d FROM Document d WHERE d.folder IS NULL AND d.archived = false AND d.project.projectId = :id AND d.project IS NOT NULL ORDER BY d.documentId DESC")
    List<Document> findActiveRootDocumentsByProject(@Param("id") Long id);

    @Query("SELECT d FROM Document d WHERE d.archived = true AND d.project.projectId = :id AND d.project IS NOT NULL ORDER BY d.documentId DESC")
    List<Document> findAllArchivedDocumentsByProject(@Param("id") Long id);

    @Query("SELECT d FROM Document d WHERE d.archived = false AND d.project.projectId = :id AND d.project IS NOT NULL ORDER BY d.documentId DESC")
    List<Document> findAllActiveDocumentsByProject(@Param("id") Long id);

    @Query("SELECT count(d) FROM  Document d where d.project.projectId = :projectId")
    int getNumberDocumentByProject(Long projectId);

    @Query("SELECT count(d) FROM  Document d where d.project.projectId = :projectId AND d.format = 'PDF'")
    int getNumberDocumentByProjectAndPDFType(Long projectId);

    @Query("SELECT count(d) FROM  Document d where d.project.projectId = :projectId AND d.format = 'Word'")
    int getNumberDocumentByProjectAndWordType(Long projectId);

    @Query("SELECT count(d) FROM  Document d where d.project.projectId = :projectId AND d.format = 'Text'")
    int getNumberDocumentByProjectAndTextType(Long projectId);

    @Query("SELECT count(d) FROM  Document d where d.project.projectId = :projectId AND d.format = 'Excel'")
    int getNumberDocumentByProjectAndExcelType(Long projectId);

    @Query("SELECT count(d) FROM  Document d where d.project.projectId = :projectId AND d.format = 'PowerPoint'")
    int getNumberDocumentByProjectAndPowerPointType(Long projectId);

    @Query("SELECT count(d) FROM  Document d where d.project.projectId = :projectId AND d.format = 'Image'")
    int getNumberDocumentByProjectAndImageType(Long projectId);

    @Query("SELECT count(d) FROM  Document d where d.project.projectId = :projectId AND d.format = 'Video'")
    int getNumberDocumentByProjectAndVideoType(Long projectId);


    @Query("SELECT d FROM Document d WHERE d.project.projectId = :projectId AND d.archived = false ORDER BY d.documentId DESC")
    List<Document> findDocumentByProjectIdOrderByDocumentIdDesc(Long projectId, Pageable pageable);

    // for superAdmin

    @Query("SELECT d FROM Document d WHERE d.archived = false ORDER BY d.documentId DESC")
    List<Document> findLast5Document(Pageable pageable);
    @Query("SELECT YEAR(d.creationDate) AS year, MONTH(d.creationDate) AS month, COUNT(*) AS fileCount " +
            "FROM Document d " +
            "GROUP BY YEAR(d.creationDate), MONTH(d.creationDate) " +
            "ORDER BY YEAR(d.creationDate), MONTH(d.creationDate)")
    List<Map<String, Object>> countFilesByMonth();

    @Query("SELECT count(d) FROM  Document d")
    int getNumberDocument();

    /*@Query("SELECT count(d) AS number, d.project.name AS project FROM  Document d ORDER BY d.project.name")
    int getNumberDocumentOrderByProject();*/

    @Query("SELECT COUNT(d) AS number, d.project.name AS project FROM Document d GROUP BY d.project.name ORDER BY d.project.name")
    List<Object[]> getNumberOfDocumentsByProject();

    @Query("SELECT d.format, COUNT(d) " +
            "FROM Document d " +
            "GROUP BY d.format " +
            "ORDER BY d.format")
    List<Object[]> getDocumentCountByFormat();


    /*@Query("SELECT d FROM Document d " +
            "WHERE (:sortCriteria = 4 AND d.format = 'PDF') OR " +
            "(:sortCriteria = 5 AND d.format = 'Word') OR " +
            "(:sortCriteria = 6 AND d.format = 'PowerPoint') OR " +
            "(:sortCriteria = 7 AND d.format = 'Text') OR " +
            "(:sortCriteria = 8 AND d.format = 'Excel') OR " +
            "(:sortCriteria = 9 AND d.format = 'Video') OR " +
            "(:sortCriteria = 10 AND d.format = 'Image') OR" +
            "(:sortCriteria NOT IN (4, 5, 6, 7, 8, 9, 10)) " +
            "ORDER BY " +
            "CASE " +
            "WHEN :sortCriteria = 1 THEN 1 " +
            "WHEN :sortCriteria = 2 THEN 2 " +
            "WHEN :sortCriteria = 3 THEN 3 " +
            "ELSE 4 END, " +
            "CASE WHEN :sortCriteria = 1 THEN d.creationDate END ASC, " +
            "CASE WHEN :sortCriteria = 2 THEN d.creationDate END DESC, " +
            "CASE WHEN :sortCriteria = 3 THEN d.size END ASC, " +
            "d.creationDate DESC")
    Page<Document> findAllWithSorting(int sortCriteria, Pageable pageable);*/
    @Query("SELECT d FROM Document d " +
            "WHERE (((:sortCriteria = 1 AND d.format = 'PDF') OR " +
            "(:sortCriteria = 2 AND d.format = 'Word') OR " +
            "(:sortCriteria = 3 AND d.format = 'PowerPoint') OR " +
            "(:sortCriteria = 4 AND d.format = 'Text') OR " +
            "(:sortCriteria = 5 AND d.format = 'Excel') OR " +
            "(:sortCriteria = 6 AND d.format = 'Video') OR " +
            "(:sortCriteria = 7 AND d.format = 'Image')) AND d.archived = false)" +
            "ORDER BY " +
            "d.creationDate DESC")
    Page<Document> findAllWithSorting(int sortCriteria, Pageable pageable);
    @Query("SELECT d FROM Document d " +
            "WHERE (((:sortCriteria = 1 AND d.format = 'PDF') OR " +
            "(:sortCriteria = 2 AND d.format = 'Word') OR " +
            "(:sortCriteria = 3 AND d.format = 'PowerPoint') OR " +
            "(:sortCriteria = 4 AND d.format = 'Text') OR " +
            "(:sortCriteria = 5 AND d.format = 'Excel') OR " +
            "(:sortCriteria = 6 AND d.format = 'Video') OR " +
            "(:sortCriteria = 7 AND d.format = 'Image')) AND d.project.projectId = :projectId AND d.archived = false )" +
            "ORDER BY " +
            "d.creationDate DESC")
    Page<Document> findAllWithSortingAndProjectId(Long projectId,int sortCriteria, Pageable pageable);

    @Query("SELECT d FROM Document d " +
            "WHERE " +
            "LOWER(d.title) LIKE LOWER(concat('%', :word, '%')) OR " +
            "LOWER(d.description) LIKE LOWER(concat('%', :word, '%')) OR " +
            "LOWER(d.tags) LIKE LOWER(concat('%', :word, '%')) OR " +
            "(d.documentPDF IS NOT NULL AND (LOWER(d.documentPDF.documentTitle) LIKE LOWER(concat('%', :word, '%')) OR LOWER(d.documentPDF.content) LIKE LOWER(concat('%', :word, '%')))) OR " +
            "(d.documentExcel IS NOT NULL AND (LOWER(d.documentExcel.documentTitle) LIKE LOWER(concat('%', :word, '%')) OR LOWER(d.documentExcel.content) LIKE LOWER(concat('%', :word, '%')))) OR " +
            "(d.documentPPT IS NOT NULL AND (LOWER(d.documentPPT.documentTitle) LIKE LOWER(concat('%', :word, '%')) OR LOWER(d.documentPPT.content) LIKE LOWER(concat('%', :word, '%')))) OR " +
            "(d.documentTxt IS NOT NULL AND (LOWER(d.documentTxt.documentTitle) LIKE LOWER(concat('%', :word, '%')) OR LOWER(d.documentTxt.content) LIKE LOWER(concat('%', :word, '%')))) OR " +
            "(d.documentWord IS NOT NULL AND (LOWER(d.documentWord.documentTitle) LIKE LOWER(concat('%', :word, '%')) OR LOWER(d.documentWord.content) LIKE LOWER(concat('%', :word, '%'))))" +
            "ORDER BY " +
            "d.creationDate DESC")
    List<Document> searchArchivedDocuments(String word);

    @Query("SELECT d FROM Document d " +
            "WHERE " +
            "((LOWER(d.title) LIKE LOWER(concat('%', :word, '%')) OR " +
            "LOWER(d.description) LIKE LOWER(concat('%', :word, '%')) OR " +
            "LOWER(d.tags) LIKE LOWER(concat('%', :word, '%')) OR " +
            "(d.documentPDF IS NOT NULL AND (LOWER(d.documentPDF.documentTitle) LIKE LOWER(concat('%', :word, '%')) OR LOWER(d.documentPDF.content) LIKE LOWER(concat('%', :word, '%')))) OR " +
            "(d.documentExcel IS NOT NULL AND (LOWER(d.documentExcel.documentTitle) LIKE LOWER(concat('%', :word, '%')) OR LOWER(d.documentExcel.content) LIKE LOWER(concat('%', :word, '%')))) OR " +
            "(d.documentPPT IS NOT NULL AND (LOWER(d.documentPPT.documentTitle) LIKE LOWER(concat('%', :word, '%')) OR LOWER(d.documentPPT.content) LIKE LOWER(concat('%', :word, '%')))) OR " +
            "(d.documentTxt IS NOT NULL AND (LOWER(d.documentTxt.documentTitle) LIKE LOWER(concat('%', :word, '%')) OR LOWER(d.documentTxt.content) LIKE LOWER(concat('%', :word, '%')))) OR " +
            "(d.documentWord IS NOT NULL AND (LOWER(d.documentWord.documentTitle) LIKE LOWER(concat('%', :word, '%')) OR LOWER(d.documentWord.content) LIKE LOWER(concat('%', :word, '%'))))) AND d.project.projectId = :projectId)" +
            "ORDER BY " +
            "d.creationDate DESC")
    List<Document> searchArchivedDocumentsByProject(Long projectId, String word);

}
