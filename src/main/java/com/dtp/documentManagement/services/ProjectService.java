package com.dtp.documentManagement.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.dtp.documentManagement.dto.*;
import com.dtp.documentManagement.entities.Admin;
import com.dtp.documentManagement.entities.Document;
import com.dtp.documentManagement.entities.Folder;
import com.dtp.documentManagement.entities.Project;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;

public interface ProjectService {

    Project retrieveProject(Long projectId);
    List<Project> retrieveAllProject();

    Page<Project> retrieveAllProjectWithPagination(int page);

    Response addProject(AddProjectRequest request);

    long retrieveProjectIdByAdmin(HttpServletRequest request);

    Admin retrieveAdminByProject(Long projectId);

    Long retrieveProjectIdByAdmin2(HttpServletRequest request);

    UserApi retrieveUserApi(HttpServletRequest request);

    Project retrieveProjectByUser(HttpServletRequest request);
    //document

    ////////////////////////////*******************************////////////////////////////////
    Page<Document> retrieveAllDocumentByProjectForUserApi(HttpServletRequest request, Long projectId, int page);

    Page<Document> retrieveArchivedRootDocumentsByProjectForUserApi(HttpServletRequest request, Long projectId, int page);

    Page<Document> retrieveAllArchivedDocumentsByProjectForUserApi(HttpServletRequest request, Long projectId, int page);

    Page<Document> retrieveActiveRootDocumentsByProjectForUserApi(HttpServletRequest request, Long projectId, int page);

    Page<Document> retrieveAllActiveDocumentsByProjectForUserApi(HttpServletRequest request, Long projectId, int page);

    ////////////////////////////*******************************////////////////////////////////

    Response retrieveDocumentByDocumentIdAndProjectIdForUserApi(HttpServletRequest request, Long projectId, Long documentId);

    Response addDocumentsByProjectForUserApi(HttpServletRequest request, List<MultipartFile> multipartFiles, Long projectId, Long folderId);

    Response addDocumentsByProjectForAdmin(HttpServletRequest request, List<MultipartFile> multipartFiles, Long folderId);

    Response addDocumentsApiWithExtractionDataByProject(HttpServletRequest request, List<MultipartFile> multipartFiles, Long projectId, Long folderId);

    Response extractionDataFromDocumentByProject(HttpServletRequest request, Long projectId, Long documentId);

    //Response updateDocument(HttpServletRequest httpServletRequest, Long projectId,UpdateDocumentRequest request, Long documentId);

    /* @Override
     public Response updateDocument(HttpServletRequest httpServletRequest, Long projectId, UpdateDocumentRequest request, Long documentId) {
         if(retrieveProjectByUser(httpServletRequest).getProjectId() == projectId){
             Document document = documentRepository.findById(documentId).orElse(null);
             if(document != null && document.getProject() !=null && document.getProject().getProjectId() == projectId)
             {
                 document.setTitle(request.getTitle());
                 document.setDescription(request.getDescription());
                 document.setTags(request.getTags());
                 if(request.getFolder() != null){
                     document.setFolder(folderRepository.findById(request.getFolder()).orElse(null));
                 }
                 document.setModificationDate(new Date());
                 documentRepository.save(document);
                 return new Response(200,"Document updated successfully",document);
             }
             return new Response(404,"Document not exist");
         }else{
             return new Response(400,"Invalid project");
         }
     }*/
    Response updateDocumentByProjectForAdmin(HttpServletRequest httpServletRequest, UpdateDocumentRequest request, MultipartFile file, Long documentId);

    Response updateDocumentByProjectForUserApi(HttpServletRequest httpServletRequest, UpdateDocumentRequest request, MultipartFile file, Long documentId, Long projectId);

    Response archiveDocument(HttpServletRequest httpServletRequest, Long projectId, Long documentId);

    Response unarchiveDocument(HttpServletRequest httpServletRequest, Long projectId, Long documentId);

    ResponseEntity<byte[]> retrieveFileByProject(HttpServletRequest httpServletRequest, Long projectId, String fileName) throws IOException;


    //folders
    Page<Folder> retrieveAllFolderByProject(HttpServletRequest request, Long projectId, int page);
    Page<Folder> retrieveAllActiveFoldersByProjectForUserApi(HttpServletRequest request, Long projectId, int page);
    Page<Folder> retrieveArchivedRootFoldersByProjectForUserApi(HttpServletRequest request, Long projectId, int page);
    Page<Folder> retrieveAllArchivedFoldersByProjectForUserApi(HttpServletRequest request, Long projectId, int page);
    Page<Folder> retrieveActiveRootFoldersByProjectForUserApi(HttpServletRequest request, Long projectId, int page);


    List<Folder> retrieveAllActiveFoldersByProjectForAdmin(HttpServletRequest request);

    Response retrieveFolderByFolderIdAndProjectId(HttpServletRequest request, Long projectId, Long folderId);

    Response addFolderByProjectForUserApi(HttpServletRequest httpServletRequest, Long projectId, AddFolderRequestForUserApi request);

    Response addFolderByProjectForAdmin(HttpServletRequest httpServletRequest, AddFolderRequest request);

    Page<Object> retrieveArchivedRootFoldersAndDocumentsByProjectId(HttpServletRequest httpServletRequest, int page);

    Page<Object> retrieveActiveRootFoldersAndDocumentsByProjectId(HttpServletRequest httpServletRequest, int page);

    Page<Object> retrieveFolderByProjectId(HttpServletRequest httpServletRequest, Long folderId, int page);

    Page<Object> searchDocumentsAndFoldersByProjectId(HttpServletRequest httpServletRequest, String words, int page);

    Page<Object> searchActiveDocumentsAndFoldersByProjectIdForUserApi(HttpServletRequest httpServletRequest, Long projectId, String words, int page);

    Page<Object> searchArchivedDocumentsAndFoldersByProjectIdForUserApi(HttpServletRequest httpServletRequest, Long projectId, String words, int page);

    List<Folder> getValidMoveFoldersByProject(HttpServletRequest httpServletRequest, Long folderId);

    Response updateFolderByProjectForAdmin(HttpServletRequest httpServletRequest, UpdateFolderRequest request, Long folderId);

    Response editFolderByProject(HttpServletRequest httpServletRequest, Long projectId, Long folderId, UpdateFolderRequest request);

    Response archiveFolderByProject(HttpServletRequest httpServletRequest, Long projectId, long folderId);

    Response unarchiveFolderByProject(HttpServletRequest httpServletRequest, Long projectId, long folderId);

    Response retrieveDocumentStatByProject(HttpServletRequest httpServletRequest, Long projectId);

    int retrieveUserStatByProject(HttpServletRequest httpServletRequest);

    Response findLast5DocumentsByProjectIdOrderByDocumentIdDesc(HttpServletRequest httpServletRequest);

    Response findLast5Documents();

    Response getDocumentStat();

    Response retrieveNumberOfProject();

    Response retrieveProjectNameByAdmin(HttpServletRequest httpServletRequest);

    Response retrieveNumberDocumentsByProject();

    Response editProject(Long projectId, String name);

    Response editProjectAdmin(long projectId, long userId);

    Response deleteProject(Long projectId);

    Page<Project> searchProject(int page, String searchWord);

    Response restoreDocumentVersionByProjectForAdmin(HttpServletRequest httpServletRequest, Long versionId, Long documentId);

    Page<Document> getFilteredDocumentsByProjectForUserApi(HttpServletRequest httpServletRequest,Long projectId, int sortCriteria, Pageable pageable);
    //superAdmin
}