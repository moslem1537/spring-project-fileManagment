package com.dtp.documentManagement.controllers;

import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dtp.documentManagement.dto.AddProjectRequest;
import com.dtp.documentManagement.dto.Response;
import com.dtp.documentManagement.dto.UpdateFolderRequest;
import com.dtp.documentManagement.entities.Folder;
import com.dtp.documentManagement.entities.Project;
import com.dtp.documentManagement.services.ProjectService;

import javax.servlet.http.HttpServletRequest;
import java.util.List;


@RestController
@Api(tags = "Project management")
@RequestMapping("/project")
public class ProjectController {

    @Autowired
    ProjectService projectService;

    @GetMapping("/retrieveProject/{projectId}")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Project retrieveProject(@PathVariable("projectId") Long projectId) {
        return projectService.retrieveProject(projectId);
    }

    @GetMapping("/retrieveAllProjectWithPagination/{page}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApi')")
    public Page<Project> retrieveAllProjectWithPagination(@PathVariable("page") int page) {
        return projectService.retrieveAllProjectWithPagination(page);
    }

    @GetMapping("/retrieveAllActiveFoldersByProjectForAdmin")
    @PreAuthorize("hasRole('Admin')")
    public List<Folder> retrieveAllActiveFoldersByProjectForAdmin(HttpServletRequest httpServletRequest){
        return projectService.retrieveAllActiveFoldersByProjectForAdmin(httpServletRequest);
    }

    @GetMapping("/retrieveAllProject")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApi')")
    public List<Project> retrieveAllProject() {
        return projectService.retrieveAllProject();
    }

    @PostMapping("/addProject")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Response addProject(@RequestBody AddProjectRequest request) {
        return projectService.addProject(request);
    }

    @GetMapping("/retrieveDocumentStatByProject/{projectId}")
    @PreAuthorize("hasRole('Admin')")
    public Response retrieveDocumentStatByProject(HttpServletRequest httpServletRequest, @PathVariable("projectId") Long projectId) {
        return projectService.retrieveDocumentStatByProject(httpServletRequest, projectId);
    }

    @GetMapping("/getValidMoveFoldersByProject/{id}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public List<Folder> getValidMoveFolders(HttpServletRequest httpServletRequest,@PathVariable("id") Long id){
        return projectService.getValidMoveFoldersByProject(httpServletRequest,id);
    }

    @PutMapping("/updateFolderByProjectForAdmin/{folderId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApi')")
    public Response updateFolder(HttpServletRequest httpServletRequest,@RequestBody UpdateFolderRequest request , @PathVariable("folderId") Long folderId){
        return this.projectService.updateFolderByProjectForAdmin(httpServletRequest, request,folderId);
    }

    @GetMapping("/retrieveDocumentStatByFormat")
    @PreAuthorize("hasRole('SuperAdmin') ")
    public Response retrieveDocumentStatByFormat() {
        return projectService.getDocumentStat();
    }

    @GetMapping("/retrieveUserStatByProject")
    @PreAuthorize("hasRole('Admin')")
    public int retrieveUserStatByProject(HttpServletRequest httpServletRequest) {
        return projectService.retrieveUserStatByProject(httpServletRequest);
    }

    @GetMapping("/last5DocumentsByProject")
    @PreAuthorize("hasRole('Admin')")
    public Response retrieveLast5DocumentsByProject(HttpServletRequest httpServletRequest) {
        return projectService.findLast5DocumentsByProjectIdOrderByDocumentIdDesc(httpServletRequest);
    }

    @GetMapping("/last5Documents")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Response retrieveLast5Documents() {
        return projectService.findLast5Documents();
    }

    @GetMapping("/retrieveNumberOfProject")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Response retrieveNumberOfProject() {
        return projectService.retrieveNumberOfProject();
    }

    @GetMapping("/retrieveProjectNameByAdmin")
    @PreAuthorize("hasRole('Admin')")
    public Response retrieveProjectNameByAdmin(HttpServletRequest httpServletRequest) {
        return projectService.retrieveProjectNameByAdmin(httpServletRequest);
    }

    @GetMapping("/retrieveProjectIdByAdmin")
    @PreAuthorize("hasRole('Admin')")
    public long retrieveProjectIdByAdmin(HttpServletRequest httpServletRequest) {
        return projectService.retrieveProjectIdByAdmin(httpServletRequest);
    }

    @GetMapping("/retrieveNumberDocumentsByProject")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Response retrieveNumberDocumentsByProject() {
        return projectService.retrieveNumberDocumentsByProject();
    }

    @PostMapping("editProject/{projectId}/{name}")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Response editProject(@PathVariable("projectId") Long projectId ,@PathVariable("name") String name){
        return projectService.editProject(projectId, name);
    }
    @PostMapping("editProjectAdmin/{projectId}/{userId}")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Response editProjectAdmin(@PathVariable("projectId") Long projectId, @PathVariable("userId") Long userId){
        return projectService.editProjectAdmin(projectId, userId);
    }

    @DeleteMapping("deleteProject/{projectId}")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Response deleteProject(@PathVariable("projectId") Long projectId){
        return projectService.deleteProject(projectId);
    }

    @GetMapping("/searchProject/{searchWord}/{page}")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Page<Project> searchProject(@PathVariable("searchWord") String searchWord, @PathVariable("page") int page ) {
        return projectService.searchProject(page, searchWord);
    }

    @GetMapping("/restoreDocumentVersionByProjectForAdmin/{documentId}/{versionId}")
    @PreAuthorize("hasRole('Admin')")
    public Response restoreDocumentVersionByProjectForAdmin(HttpServletRequest httpServletRequest,@PathVariable("versionId") Long versionId, @PathVariable("documentId") Long documentId) {
        return projectService.restoreDocumentVersionByProjectForAdmin(httpServletRequest, versionId, documentId);
    }
}
