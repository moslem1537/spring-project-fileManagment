package com.dtp.documentManagement.controllers;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dtp.documentManagement.dto.AddFolderRequest;
import com.dtp.documentManagement.dto.Response;
import com.dtp.documentManagement.dto.UpdateFolderRequest;
import com.dtp.documentManagement.entities.Folder;
import com.dtp.documentManagement.services.FolderService;
import com.dtp.documentManagement.services.ProjectService;

import javax.servlet.http.HttpServletRequest;
import java.util.List;


@RestController
@Api(tags = "Folder management")
@RequestMapping("/folder")
public class FolderController {

    @Autowired
    FolderService folderService;
    @Autowired
    ProjectService projectService;


    @GetMapping("/RetrieveAllActiveFolders")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') ")
    public List<Folder> RetrieveAllActiveFolders(){
        return folderService.retrieveAllFolders();
    }
    @GetMapping("/retrieveActiveRootFolders")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') ")
    public List<Folder> retrieveActiveRootFolders(){
        return folderService.retrieveActiveRootFolders();
    }

    @GetMapping("/retrieveActiveRootFoldersAndDocuments/{page}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') ")
    public Page<Object> retrieveActiveRootFoldersAndDocuments(@PathVariable("page") int page){
        return folderService.retrieveActiveRootFoldersAndDocuments(page);
    }

    @GetMapping("/retrieveActiveRootFoldersAndDocumentsByProjectId/{page}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') ")
    public Page<Object> retrieveActiveRootFoldersAndDocumentsByProjectId(HttpServletRequest httpServletRequest,@PathVariable("page") int page){
        return projectService.retrieveActiveRootFoldersAndDocumentsByProjectId(httpServletRequest,page);
    }


    /*@GetMapping("/retrieveArchivedRootFolders")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public List<Folder> retrieveArchivedRootFolders(){
        return folderService.retrieveArchivedRootFolders();
    }*/

    @GetMapping("/retrieveArchivedRootFoldersAndDocuments/{page}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Page<Object> retrieveArchivedRootFoldersAndDocuments(@PathVariable("page") int page){
        return folderService.retrieveArchivedRootFoldersAndDocuments(page);
    }

    @GetMapping("/retrieveArchivedRootFoldersAndDocumentsByProjectId/{page}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Page<Object> retrieveArchivedRootFoldersAndDocumentsByProjectId(HttpServletRequest httpServletRequest,@PathVariable("page") int page){
        return projectService.retrieveArchivedRootFoldersAndDocumentsByProjectId(httpServletRequest,page);
    }

    @GetMapping("/retrieveParentFolderId/{id}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Long retrieveParentFolderId(@PathVariable("id") Long id){
        return folderService.retrieveParentFolderId(id);
    }

    @GetMapping("/RetrieveFolder/{id}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Response RetrieveFolder(@PathVariable("id") Long id){
        return folderService.retrieveFolder(id);
    }



    @GetMapping("/retrieveFolderByProjectId/{id}/{page}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Page<Object> retrieveFolderByProjectId(HttpServletRequest httpServletRequest, @PathVariable("id") Long id, @PathVariable("page") int page){
        return projectService.retrieveFolderByProjectId(httpServletRequest, id, page);
    }

    @GetMapping("/RetrieveFolder2/{id}/{page}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Page<Object> RetrieveFolder2(@PathVariable("id") Long id, @PathVariable("page") int page){
        return folderService.retrieveFolder2(id,page);
    }

    @PostMapping("/addFolder")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Response addFolder(@RequestBody AddFolderRequest request){
       return this.folderService.addFolder(request);
    }

    @PostMapping("/addFolderForAdmin")
    @PreAuthorize("hasRole('Admin')")
    public Response addFolderForAdmin(HttpServletRequest httpServletRequest, @RequestBody AddFolderRequest request){
        return this.projectService.addFolderByProjectForAdmin(httpServletRequest,request);
    }

    @PutMapping("/updateFolder/{folderId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Response updateFolder(@RequestBody UpdateFolderRequest request , @PathVariable("folderId") Long folderId){
       return this.folderService.updateFolder(request,folderId);
    }

    @PutMapping("/archiveFolder/{folderId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Response archiveFolder(@PathVariable("folderId") Long folderId){
        return this.folderService.archiveFolder(folderId);
    }

    @PutMapping("/unarchiveFolder/{folderId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') ")
    public Response unarchiveFolder(@PathVariable("folderId") Long folderId){
        return this.folderService.UnarchiveFolder(folderId);
    }

    @DeleteMapping("/deleteFolder/{folderId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Response deleteFolder(@PathVariable("folderId") Long folderId){
        return this.folderService.deleteFolder(folderId);
    }

    @GetMapping("/getValidMoveFolders/{id}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public List<Folder> getValidMoveFolders(@PathVariable("id") Long id){
        return folderService.getValidMoveFolders(id);
    }

}
