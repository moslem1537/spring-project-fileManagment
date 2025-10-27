package com.dtp.documentManagement.controllers;

import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.dtp.documentManagement.dto.Response;
import com.dtp.documentManagement.dto.UpdateDocumentRequest;
import com.dtp.documentManagement.entities.Document;
import com.dtp.documentManagement.services.DocumentService;
import com.dtp.documentManagement.services.ProjectService;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@Api(tags = "Document management")
@RequestMapping("/document")
public class DocumentController {

    @Autowired
    DocumentService documentService;

    @Autowired
    ProjectService projectService;

    @GetMapping("/retrieveDocuments")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public List<Document> retrieveDocuments() {
        return documentService.retrieveAllDocuments();
    }

    @GetMapping("/retrieveArchivedDocuments")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public List<Document> retrieveArchivedDocuments() {
        return documentService.retrieveArchivedRootDocuments();
    }

    @GetMapping("/retrieveActiveDocuments")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public List<Document> retrieveActiveDocuments() {
        return documentService.retrieveActiveRootDocuments();
    }

    @GetMapping("/retrieveDocument/{documentId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Response retrieveDocument(@PathVariable("documentId") Long documentId) {
        return documentService.retrieveDocument(documentId);
    }

    @GetMapping("/retrieveFile/{fileName}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public ResponseEntity<byte[]> retrieveFile(@PathVariable("fileName") String fileName) throws IOException {
        return documentService.retrieveFile(fileName);
    }

    @GetMapping("/retrieveExtractedImages/{fileName}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public ResponseEntity<byte[]> retrieveExtractedImages(@PathVariable("fileName") String fileName) throws IOException {
        return documentService.retrieveExtractedImages(fileName);
    }

    @PostMapping("/addDocuments/{folderId}/{authorId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Response addDocuments(@RequestParam("files") List<MultipartFile> multipartFiles,
                                 @PathVariable("folderId") Long folderId,
                                 @PathVariable("authorId") Long authorId) {
        return documentService.addDocuments(multipartFiles, folderId, authorId);
    }

    @PostMapping("/addDocumentsByProjectForAdmin/{folderId}")
    @PreAuthorize("hasRole('Admin')")
    public Response addDocumentsByProjectForAdmin(HttpServletRequest httpServletRequest, @RequestParam("files") List<MultipartFile> multipartFiles,
                                                  @PathVariable("folderId") Long folderId) {
        return projectService.addDocumentsByProjectForAdmin(httpServletRequest, multipartFiles, folderId);
    }

    @PutMapping("/updateDocument/{documentId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Response updateDocument(@RequestParam(value = "file", required = false) MultipartFile multipartFile,
                                   @RequestParam("title") String title,
                                   @RequestParam("description") String description,
                                   @RequestParam("tags") String tags,
                                   @RequestParam("folder") String folder,
                                   @PathVariable("documentId") Long documentId) {
        Long folderLong;
        if (Objects.equals(folder, "null")) {
            folderLong = null;
        }
        else {
            folderLong = Long.parseLong(folder);
        }
        UpdateDocumentRequest request = new UpdateDocumentRequest(title, description, tags, folderLong);

        return documentService.updateDocument(request, multipartFile, documentId);
    }
//
    @PutMapping("/updateDocumentByProjectForAdmin/{documentId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Response updateDocumentByProjectForAdmin(HttpServletRequest httpServletRequest,
                                                    @RequestParam(value = "file", required = false) MultipartFile multipartFile,
                                                    @RequestParam("title") String title,
                                                    @RequestParam("description") String description,
                                                    @RequestParam("tags") String tags,
                                                    @RequestParam("folder") String folder,
                                                    @PathVariable("documentId") Long documentId) {
        Long folderLong;
        if (Objects.equals(folder, "null")) {
            folderLong = null;
        }
        else {
            folderLong = Long.parseLong(folder);
        }
        UpdateDocumentRequest request = new UpdateDocumentRequest(title, description, tags, folderLong);


        return projectService.updateDocumentByProjectForAdmin(httpServletRequest, request, multipartFile, documentId);
    }


    /* @PutMapping("/updateDocument/{documentId}")
     @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
     public Response updateDocument(@PathVariable("documentId") Long documentId, @RequestBody UpdateDocumentRequest request){
         return documentService.updateDocument(request,documentId);
     }*/
    @PutMapping("/archiveDocument/{documentId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Response archiveDocument(@PathVariable("documentId") Long documentId) {
        return documentService.archiveDocument(documentId);
    }

    @PutMapping("/unarchiveDocument/{documentId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Response unarchiveDocument(@PathVariable("documentId") Long documentId) {
        return documentService.unarchiveDocument(documentId);
    }

    @DeleteMapping("/deleteDocument/{documentId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Response deleteDocument(@PathVariable("documentId") Long documentId) {
        return documentService.deleteDocument(documentId);
    }

    /*@GetMapping("/searchDocumentsAndFolders/{word}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public ResponseSearch searchDocumentsAndFolders(@PathVariable("word") String word) {
        return documentService.searchDocumentsAndFolders(word);
    }*/
    @GetMapping("/searchDocumentsAndFolders/{word}/{page}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Page<Object> searchDocumentsAndFolders(@PathVariable("word") String word, @PathVariable("page") int page) {
        return documentService.searchDocumentsAndFolders(word, page);
    }

    @GetMapping("/searchArchivedDocumentsAndFolders/{word}/{page}")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Page<Object> searchArchivedDocumentsAndFolders(@PathVariable("word") String word, @PathVariable("page") int page) {
        return documentService.searchArchivedDocumentsAndFolders(word, page);
    }

    @GetMapping("/searchArchivedDocumentsAndFoldersByProject/{word}/{page}")
    @PreAuthorize("hasRole('Admin')")
    public Page<Object> searchArchivedDocumentsAndFoldersByProject(HttpServletRequest httpServletRequest, @PathVariable("word") String word, @PathVariable("page") int page) {
        return documentService.searchArchivedDocumentsAndFoldersByProject(httpServletRequest, word, page);
    }

    @GetMapping("/searchDocumentsAndFoldersByProjectId/{word}/{page}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Page<Object> searchDocumentsAndFoldersByProjectId(HttpServletRequest httpServletRequest, @PathVariable("word") String word, @PathVariable("page") int page) {
        return projectService.searchDocumentsAndFoldersByProjectId(httpServletRequest, word, page);
    }


    /*@GetMapping("/searchDocumentsAndFoldersInFolder/{folderId}/{word}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public ResponseSearch searchDocumentsAndFoldersInFolder(@PathVariable("folderId") String folderId,@PathVariable("word") String word) {
        return documentService.searchDocumentsAndFoldersInFolder(folderId,word);
    }*/

    @GetMapping("/count-by-month")
    @PreAuthorize("hasRole('SuperAdmin')")
    public List<Map<String, Object>> getCountFilesByMonth() {
        return documentService.getCountFilesByMonth();
    }

    @GetMapping("/count-by-month2")
    @PreAuthorize("hasRole('SuperAdmin')")
    public List<Map<String, Object>> getCountFilesByMonth2() {
        return documentService.getCountFilesByMonth2();
    }

    @GetMapping("/count-by-month3")
    @PreAuthorize("hasRole('SuperAdmin')")
    public List<Map<String, Object>> getCountFilesByMonth3() {
        return documentService.getCountFilesByMonth3();
    }

    @GetMapping("/count-by-month4")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Response getCountFilesByMonth4() {
        return documentService.getCountFilesByMonth4();
    }

    @GetMapping("/filteredDocuments/{sortCriteria}/{page}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Page<Document> getFilteredDocuments(@PathVariable("sortCriteria") int sortCriteria, @PathVariable("page") int page) {
        Pageable pageable = PageRequest.of(page, 5);
        return documentService.getFilteredDocuments(sortCriteria, pageable);
    }

    @GetMapping("/getFilteredDocumentsByProject/{sortCriteria}/{page}")
    @PreAuthorize("hasRole('Admin')")
    public Page<Document> getFilteredDocumentsByProject(HttpServletRequest httpServletRequest,@PathVariable("sortCriteria") int sortCriteria, @PathVariable("page") int page) {
        Pageable pageable = PageRequest.of(page, 5);
        return documentService.getFilteredDocumentsByProject(httpServletRequest,sortCriteria, pageable);
    }

    @GetMapping("/restoreDocumentVersion/{documentId}/{versionId}")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Response restoreDocumentVersion(@PathVariable("versionId") Long versionId, @PathVariable("documentId") Long documentId) {
        return documentService.restoreDocumentVersion(versionId, documentId);

    }


}
