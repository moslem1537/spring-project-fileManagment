package com.dtp.documentManagement.controllers;

import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dtp.documentManagement.dto.AddFolderRequest;
import com.dtp.documentManagement.dto.AddFolderRequestForUserApi;
import com.dtp.documentManagement.dto.Response;
import com.dtp.documentManagement.dto.UpdateFolderRequest;
import com.dtp.documentManagement.entities.Folder;
import com.dtp.documentManagement.services.ProjectService;

import javax.servlet.http.HttpServletRequest;


@RestController
@Api(tags = "Folder Api management")
@RequestMapping("/v1/folder")
public class FolderApiController {

    @Autowired
    ProjectService projectService;

    @GetMapping("/retrieveAllFolderByProject/{projectId}/{page}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiR') or hasRole('UserApiRF')")
    public ResponseEntity<?> retrieveAllFolderByProjectForUserApi(HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId, @PathVariable("page") int page) {
        if (projectService.retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Page<Folder> folders = projectService.retrieveAllFolderByProject(httpServletRequest, projectId, page);
            if (folders.isEmpty()) {
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.ok(folders);
            }
        }else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invalid project");
        }
    }

    @GetMapping("/retrieveAllActiveFoldersByProjectForUserApi/{projectId}/{page}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiR') or hasRole('UserApiRF')")
    public ResponseEntity<?> retrieveAllActiveFoldersByProjectForUserApi(HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId, @PathVariable("page") int page){
        if (projectService.retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Page<Folder> folders = projectService.retrieveAllActiveFoldersByProjectForUserApi(httpServletRequest,projectId,page);
            if (folders.isEmpty()) {
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.ok(folders);
            }
        }else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invalid project");
        }
    }
    @GetMapping("/retrieveArchivedRootFoldersByProjectForUserApi/{projectId}/{page}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiR') or hasRole('UserApiRF')")
    public ResponseEntity<?> retrieveArchivedRootFoldersByProjectForUserApi(HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId, @PathVariable("page") int page){
        if (projectService.retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Page<Folder> folders = projectService.retrieveArchivedRootFoldersByProjectForUserApi(httpServletRequest,projectId,page);
            if (folders.isEmpty()) {
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.ok(folders);
            }
        }else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invalid project");
        }



    }
    @GetMapping("/retrieveAllArchivedFoldersByProjectForUserApi/{projectId}/{page}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiR') or hasRole('UserApiRF')")
    public ResponseEntity<?> retrieveAllArchivedFoldersByProjectForUserApi(HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId, @PathVariable("page") int page){
        if (projectService.retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Page<Folder> folders = projectService.retrieveAllArchivedFoldersByProjectForUserApi(httpServletRequest,projectId,page);
            if (folders.isEmpty()) {
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.ok(folders);
            }
        }else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invalid project");
        }
    }
    @GetMapping("/retrieveActiveRootFoldersByProjectForUserApi/{projectId}/{page}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiR') or hasRole('UserApiRF')")
    public ResponseEntity<?> retrieveActiveRootFoldersByProjectForUserApi(HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId, @PathVariable("page") int page){
        if (projectService.retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Page<Folder> folders = projectService.retrieveActiveRootFoldersByProjectForUserApi(httpServletRequest,projectId,page);
            if (folders.isEmpty()) {
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.ok(folders);
            }
        }else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invalid project");
        }
    }

    @GetMapping("/retrieveFolderByFolderIdAndProjectId/{projectId}/{folderId}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiR') or hasRole('UserApiRF')")
    public Response retrieveFolderByFolderIdAndProjectId(@PathVariable("folderId") Long folderId, HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId){
        return projectService.retrieveFolderByFolderIdAndProjectId(httpServletRequest,projectId,folderId);
    }

    @PostMapping("/addFolder/{projectId}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiW')")
    public Response addFolder(HttpServletRequest httpServletRequest, @RequestBody AddFolderRequestForUserApi request, @PathVariable("projectId") Long projectId){
        return this.projectService.addFolderByProjectForUserApi(httpServletRequest,projectId,request);
    }

    @PutMapping("/editFolder/{projectId}/{folderId}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiW')")
    public Response editFolder(HttpServletRequest httpServletRequest, @RequestBody UpdateFolderRequest request , @PathVariable("folderId") Long folderId, @PathVariable("projectId") Long projectId){
        return this.projectService.editFolderByProject(httpServletRequest,projectId,folderId,request);
    }

    @PutMapping("/archiveFolder/{projectId}/{folderId}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiW')")
    public Response archiveFolder(HttpServletRequest httpServletRequest,@PathVariable("folderId") Long folderId, @PathVariable("projectId") Long projectId){
        return this.projectService.archiveFolderByProject(httpServletRequest,projectId,folderId);
    }

    @PutMapping("/unarchiveFolder/{projectId}/{folderId}")
    @PreAuthorize("hasRole('UserApiRWF') or hasRole('UserApiRW') or hasRole('UserApiW')")
    public Response unarchiveFolder(HttpServletRequest httpServletRequest,@PathVariable("folderId") Long folderId, @PathVariable("projectId") Long projectId){
        return this.projectService.unarchiveFolderByProject(httpServletRequest,projectId,folderId);
    }



}
