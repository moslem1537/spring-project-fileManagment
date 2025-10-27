package com.dtp.documentManagement.controllers;
/*
package com.dtp.documentManagement.controllers;

import com.dtp.documentManagement.dto.AddFolderRequest;
import com.dtp.documentManagement.dto.Response;
import com.dtp.documentManagement.dto.UpdateDocumentRequest;
import com.dtp.documentManagement.dto.UpdateFolderRequest;
import com.dtp.documentManagement.services.DocumentService;
import com.dtp.documentManagement.services.ProjectService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@Api(tags = "Api management")
@RequestMapping("/v1")
public class UserApiController {

    @Autowired
    DocumentService documentService;

    @Autowired
    ProjectService projectService;

    //Document

    @GetMapping("/document/retrieveAllDocumentByProject/{projectId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiR') or hasRole('UserApiRF')")
    public Response retrieveAllDocumentByProject(HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId){
        return projectService.retrieveAllDocumentByProject(httpServletRequest, projectId);
    }

    @GetMapping("/document/retrieveDocumentByDocumentIdAndProjectId/{projectId}/{documentId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiR') or hasRole('UserApiRF')")
    public Response retrieveDocumentByDocumentIdAndProjectId(@PathVariable("documentId") Long documentId, HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId){
        return projectService.retrieveDocumentByDocumentIdAndProjectId(httpServletRequest,projectId,documentId);
    }



    @PostMapping("/document/addDocumentsByProject/{projectId}/{folderId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiW')")
    public Response addDocumentsByProject(HttpServletRequest httpServletRequest, @RequestParam("files") List<MultipartFile> multipartFiles,
                                          @PathVariable("folderId") Long folderId, @PathVariable("projectId") Long projectId){
        return projectService.addDocumentsByProject(httpServletRequest,multipartFiles,projectId,folderId);
    }

    @PostMapping("/document/addDocumentsApiWithExtractionDataByProject/{projectId}/{folderId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiW')")
    public Response addDocumentsApiWithExtractionDataByProject(HttpServletRequest httpServletRequest, @RequestParam("files") List<MultipartFile> multipartFiles,
                                                               @PathVariable("folderId") Long folderId, @PathVariable("projectId") Long projectId){
        return projectService.addDocumentsApiWithExtractionDataByProject(httpServletRequest,multipartFiles,projectId,folderId);
    }

    @PostMapping("/document/extractionDataFromDocumentByProject/{projectId}/{documentId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiW')")
    public Response extractionDataFromDocumentByProject(HttpServletRequest httpServletRequest,
                                                        @PathVariable("documentId") Long documentId,
                                                        @PathVariable("projectId") Long projectId){
        return projectService.extractionDataFromDocumentByProject(httpServletRequest,projectId,documentId);
    }

    @PutMapping("/document/editDocument/{projectId}/{documentId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') ")
    public Response editDocument(HttpServletRequest httpServletRequest, @RequestBody UpdateDocumentRequest request , @PathVariable("documentId") Long documentId, @PathVariable("projectId") Long projectId){
        return this.projectService.updateDocument(httpServletRequest,projectId,request,documentId);
    }

    @PutMapping("/document/archiveDocument/{projectId}/{documentId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApi')")
    public Response archiveDocument(HttpServletRequest httpServletRequest,@PathVariable("documentId") Long documentId, @PathVariable("projectId") Long projectId){
        return this.projectService.archiveDocument(httpServletRequest,projectId,documentId);
    }

    @PutMapping("/document/unarchiveDocument/{projectId}/{documentId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApi')")
    public Response unarchiveDocument(HttpServletRequest httpServletRequest,@PathVariable("documentId") Long documentId, @PathVariable("projectId") Long projectId){
        return this.projectService.unarchiveDocument(httpServletRequest,projectId,documentId);
    }

    //Folder

    @GetMapping("/folder/retrieveAllFolderByProject/{projectId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiR') or hasRole('UserApiRF')")
    public Response retrieveAllFolderByProject(HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId){
        return projectService.retrieveAllFolderByProject(httpServletRequest,projectId);
    }

    @GetMapping("/folder/retrieveFolderByFolderIdAndProjectId/{projectId}/{folderId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiR') or hasRole('UserApiRF')")
    public Response retrieveFolderByFolderIdAndProjectId(@PathVariable("folderId") Long folderId, HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId){
        return projectService.retrieveFolderByFolderIdAndProjectId(httpServletRequest,projectId,folderId);
    }

    @PostMapping("/folder/addFolder/{projectId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiW')")
    public Response addFolder(HttpServletRequest httpServletRequest, @RequestBody AddFolderRequest request, @PathVariable("projectId") Long projectId){
        return this.projectService.addFolderByProject(httpServletRequest,projectId,request);
    }

    @PutMapping("/folder/editFolder/{projectId}/{folderId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') ")
    public Response editFolder(HttpServletRequest httpServletRequest,@RequestBody UpdateFolderRequest request , @PathVariable("folderId") Long folderId, @PathVariable("projectId") Long projectId){
        return this.projectService.editFolderByProject(httpServletRequest,projectId,folderId,request);
    }

    @PutMapping("/folder/archiveFolder/{projectId}/{folderId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApi')")
    public Response archiveFolder(HttpServletRequest httpServletRequest,@PathVariable("folderId") Long folderId, @PathVariable("projectId") Long projectId){
        return this.projectService.archiveFolderByProject(httpServletRequest,projectId,folderId);
    }

    @PutMapping("/folder/unarchiveFolder/{projectId}/{folderId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApi')")
    public Response unarchiveFolder(HttpServletRequest httpServletRequest,@PathVariable("folderId") Long folderId, @PathVariable("projectId") Long projectId){
        return this.projectService.unarchiveFolderByProject(httpServletRequest,projectId,folderId);
    }
}
*/
