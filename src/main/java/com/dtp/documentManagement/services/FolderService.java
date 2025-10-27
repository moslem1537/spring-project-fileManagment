package com.dtp.documentManagement.services;

import org.springframework.data.domain.Page;

import com.dtp.documentManagement.dto.AddFolderRequest;
import com.dtp.documentManagement.dto.Response;
import com.dtp.documentManagement.dto.UpdateFolderRequest;
import com.dtp.documentManagement.entities.Folder;

import java.util.List;

public interface FolderService {

    List<Folder> retrieveAllFolders();
    List<Folder> retrieveActiveRootFolders();

    Page<Object> retrieveActiveRootFoldersAndDocuments(int page);

    List<Folder> retrieveAllActiveFolders();

    Page<Object> retrieveArchivedRootFoldersAndDocuments(int page);

    Long retrieveParentFolderId(Long folderId);

    /*List<Folder> retrieveArchivedRootFolders();*/
    List<Folder> retrieveAllArchivedFolders();
    Response retrieveFolder(Long folderId);

    Page<Object> retrieveFolder2(Long folderId, int page);
    Response addFolder(AddFolderRequest request);
    Response updateFolder(UpdateFolderRequest request, Long folderId);

    Response archiveFolder(long folderId);

    Response UnarchiveFolder(long folderId);

    Response deleteFolder(Long folderId);

    List<Folder> getValidMoveFolders(Long folderId);

    boolean isDescendantFolder(Folder folderToMove, Folder candidateFolder);
}
