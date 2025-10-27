package com.dtp.documentManagement.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.dtp.documentManagement.dto.DocumentStat;
import com.dtp.documentManagement.dto.Response;
import com.dtp.documentManagement.dto.ResponseSearch;
import com.dtp.documentManagement.dto.UpdateDocumentRequest;
import com.dtp.documentManagement.entities.Document;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface DocumentService {
    //SuperAdmin
    List<Document> retrieveAllDocuments();
    List<Document> retrieveArchivedRootDocuments();
    List<Document> retrieveAllArchivedDocuments();
    List<Document> retrieveActiveRootDocuments();
    List<Document> retrieveAllActiveDocuments();

    Response retrieveDocument(Long documentId);

    /*ResponseSearch searchDocumentsAndFolders(String word) ;*/
    Page<Object> searchDocumentsAndFolders(String word, int page) ;

    ResponseSearch searchDocumentsAndFoldersInFolder(String folderId, String Sentences);

    Page<Object> searchArchivedDocumentsAndFolders(String Sentences, int page);

    Page<Object> searchArchivedDocumentsAndFoldersByProject(HttpServletRequest httpServletRequest, String Sentences, int page);

    Response addDocuments(List<MultipartFile> multipartFiles, Long folderId, Long authorId);

    Response updateDocument(UpdateDocumentRequest request, MultipartFile multipartFile, Long documentId);

    ResponseEntity<byte[]> retrieveFile(String fileName) throws IOException;

    ResponseEntity<byte[]> retrieveExtractedImages(String fileName) throws IOException;

    //Response updateDocument(UpdateDocumentRequest request, Long documentId);

    Response archiveDocument(Long documentId);

    Response unarchiveDocument(Long documentId);

    Response deleteDocument(Long documentId);

    void extractDataFromPDFFile(String filePath, String randomUUID, Document document);

    void extractDataFromWordFile(String filePath, String randomUUID, Document document);

    void extractDataFromTextFile(String filePath, Document document);

    void extractDataFromPPTFile(String filePath, String randomUUID, Document document);

    void extractDataFromExcelFile(String filePath, Document document);

    String addNumberToFileTitle(String title, int number);

    List<Map<String, Object>> getCountFilesByMonth();

    List<Map<String, Object>> getCountFilesByMonth2();

    List<Map<String, Object>> getCountFilesByMonth3();

    Response getCountFilesByMonth4();

    Page<Document> getFilteredDocuments(int sortCriteria, Pageable pageable);

    Page<Document> getFilteredDocumentsByProject(HttpServletRequest httpServletRequest, int sortCriteria, Pageable pageable);

    Response restoreDocumentVersion(Long versionId, Long documentId);
    //void extractDataFromImageFile(String filePath, Document newDocument);





}
