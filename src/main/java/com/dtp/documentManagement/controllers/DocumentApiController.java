package com.dtp.documentManagement.controllers;

import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.dtp.documentManagement.dto.Response;
import com.dtp.documentManagement.dto.UpdateDocumentRequest;
import com.dtp.documentManagement.entities.Document;
import com.dtp.documentManagement.entities.Folder;
import com.dtp.documentManagement.services.DocumentService;
import com.dtp.documentManagement.services.ProjectService;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;

@RestController
@Api(tags = "Document Api management")
@RequestMapping("/v1/document")
public class DocumentApiController {

    @Autowired
    DocumentService documentService;

    @Autowired
    ProjectService projectService;

    @GetMapping("/retrieveAllDocumentByProject/{projectId}/{page}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiR') or hasRole('UserApiRF')")
    public ResponseEntity<?> retrieveAllDocumentByProject(HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId, @PathVariable("page") int page){
        if (projectService.retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Page<Document> documents = projectService.retrieveAllDocumentByProjectForUserApi(httpServletRequest, projectId,page);
            if (documents.isEmpty()) {
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.ok(documents);
            }
        }else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invalid project");
        }
    }
    @GetMapping("/retrieveAllArchivedDocumentsByProject/{projectId}/{page}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiR') or hasRole('UserApiRF')")
    public ResponseEntity<?> retrieveAllArchivedDocumentsByProject(HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId, @PathVariable("page") int page){
        if (projectService.retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Page<Document> documents =projectService.retrieveAllArchivedDocumentsByProjectForUserApi(httpServletRequest, projectId,page);
            if (documents.isEmpty()) {
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.ok(documents);
            }
        }else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invalid project");
        }
    }

    @GetMapping("/retrieveAllActiveDocumentsByProject/{projectId}/{page}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiR') or hasRole('UserApiRF')")
    public ResponseEntity<?> retrieveAllActiveDocumentsByProject(HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId, @PathVariable("page") int page){
        if (projectService.retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Page<Document> documents =projectService.retrieveAllActiveDocumentsByProjectForUserApi(httpServletRequest, projectId,page);
            if (documents.isEmpty()) {
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.ok(documents);
            }
        }else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invalid project");
        }
    }
    @GetMapping("/retrieveActiveRootDocumentsByProject/{projectId}/{page}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiR') or hasRole('UserApiRF')")
    public ResponseEntity<?> retrieveActiveRootDocumentsByProject(HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId, @PathVariable("page") int page){
        if (projectService.retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Page<Document> documents =projectService.retrieveActiveRootDocumentsByProjectForUserApi(httpServletRequest, projectId,page);
            if (documents.isEmpty()) {
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.ok(documents);
            }
        }else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invalid project");
        }
    }
    @GetMapping("/retrieveArchivedRootDocumentsByProject/{projectId}/{page}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiR') or hasRole('UserApiRF')")
    public ResponseEntity<?> retrieveArchivedRootDocumentsByProject(HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId, @PathVariable("page") int page){
        if (projectService.retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Page<Document> documents =projectService.retrieveArchivedRootDocumentsByProjectForUserApi(httpServletRequest, projectId,page);
            if (documents.isEmpty()) {
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.ok(documents);
            }
        }else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invalid project");
        }
    }

    @GetMapping("/retrieveDocumentByDocumentIdAndProjectId/{projectId}/{documentId}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiR') or hasRole('UserApiRF')")
    public Response retrieveDocumentByDocumentIdAndProjectId(@PathVariable("documentId") Long documentId, HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId){
        return projectService.retrieveDocumentByDocumentIdAndProjectIdForUserApi(httpServletRequest,projectId,documentId);
    }



    @PostMapping("/addDocumentsByProjectForUserApi/{projectId}/{folderId}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiW')")
    public Response addDocumentsByProjectForUserApi(HttpServletRequest httpServletRequest, @RequestParam("files") List<MultipartFile> multipartFiles,
                                          @PathVariable("folderId") Long folderId, @PathVariable("projectId") Long projectId){
        return projectService.addDocumentsByProjectForUserApi(httpServletRequest,multipartFiles,projectId,folderId);
    }

    @PostMapping("/addDocumentsWithDataProcessingDataByProject/{projectId}/{folderId}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiW')")
    public Response addDocumentsWithDataProcessingDataByProjectForUserApi(HttpServletRequest httpServletRequest, @RequestParam("files") List<MultipartFile> multipartFiles,
                                                               @PathVariable("folderId") Long folderId, @PathVariable("projectId") Long projectId){
        return projectService.addDocumentsApiWithExtractionDataByProject(httpServletRequest,multipartFiles,projectId,folderId);
    }

    @PostMapping("/processingDataForDocumentByProjectForUserApi/{projectId}/{documentId}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiW')")
    public Response processingDataForDocumentByProjectForUserApi(HttpServletRequest httpServletRequest,
                                                        @PathVariable("documentId") Long documentId,
                                                        @PathVariable("projectId") Long projectId){
        return projectService.extractionDataFromDocumentByProject(httpServletRequest,projectId,documentId);
    }

    @PutMapping("/updateDocumentByProjectForUserApi/{projectId}/{documentId}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiW')")
    public Response updateDocumentByProjectForUserApi(HttpServletRequest httpServletRequest,
                                 @RequestParam(value ="file", required=false) MultipartFile multipartFile,
                                 @RequestParam("title") String title,
                                 @RequestParam("description") String description,
                                 @RequestParam("tags") String tags,
                                 @RequestParam("folder") Long folder,
                                 @PathVariable("documentId") Long documentId,
                                 @PathVariable("projectId") Long projectId){
        UpdateDocumentRequest request = new UpdateDocumentRequest(title,description,tags,folder);
        return this.projectService.updateDocumentByProjectForUserApi(httpServletRequest,request,multipartFile,documentId,projectId);
    }

    @PutMapping("/archiveDocument/{projectId}/{documentId}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiW')")
    public Response archiveDocument(HttpServletRequest httpServletRequest,@PathVariable("documentId") Long documentId, @PathVariable("projectId") Long projectId){
        return this.projectService.archiveDocument(httpServletRequest,projectId,documentId);
    }

    @PutMapping("/unarchiveDocument/{projectId}/{documentId}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiW')")
    public Response unarchiveDocument(HttpServletRequest httpServletRequest,@PathVariable("documentId") Long documentId, @PathVariable("projectId") Long projectId){
        return this.projectService.unarchiveDocument(httpServletRequest,projectId,documentId);
    }
    @GetMapping("/searchActiveDocumentsAndFoldersByProjectIdForUserApi/{projectId}/{word}/{page}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRF')")
    public ResponseEntity<?> searchActiveDocumentsAndFoldersByProjectIdForUserApi(HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId, @PathVariable("word") String word, @PathVariable("page") int page) {
        if (projectService.retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Page<Object> documentsAndFolders =projectService.searchActiveDocumentsAndFoldersByProjectIdForUserApi(httpServletRequest,projectId,word,page);
            if (documentsAndFolders.isEmpty()) {
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.ok(documentsAndFolders);
            }
        }else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invalid project");
        }
    }

    @GetMapping("/searchArchivedDocumentsAndFoldersByProjectIdForUserApi/{projectId}/{word}/{page}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRF')")
    public ResponseEntity<?> searchArchivedDocumentsAndFoldersByProjectIdForUserApi(HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId, @PathVariable("word") String word, @PathVariable("page") int page) {
        if (projectService.retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Page<Object> documentsAndFolders =projectService.searchArchivedDocumentsAndFoldersByProjectIdForUserApi(httpServletRequest,projectId,word,page);
            if (documentsAndFolders.isEmpty()) {
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.ok(documentsAndFolders);
            }
        }else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invalid project");
        }
    }
    @GetMapping("/getFilteredDocumentsByProject/{projectId}/{sortCriteria}/{page}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRF')")
    public ResponseEntity<?> getFilteredDocumentsByProject(HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId, @PathVariable("sortCriteria") int sortCriteria, @PathVariable("page") int page) {
        if (projectService.retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Pageable pageable = PageRequest.of(page, 5);
            Page<Document> documents =projectService.getFilteredDocumentsByProjectForUserApi(httpServletRequest,projectId,sortCriteria, pageable);
            if (documents.isEmpty()) {
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.ok(documents);
            }
        }else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invalid project");
        }

    }


    @GetMapping("/retrieveFile/{projectId}/{fileName}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiR') or hasRole('UserApiRF')")
    public ResponseEntity<byte[]> retrieveFileByProject(HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId,@PathVariable("fileName") String fileName) throws IOException {
        return projectService.retrieveFileByProject(httpServletRequest,projectId,fileName);
    }
}
