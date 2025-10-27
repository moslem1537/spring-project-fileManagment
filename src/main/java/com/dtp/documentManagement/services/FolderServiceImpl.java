package com.dtp.documentManagement.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.dtp.documentManagement.dto.AddFolderRequest;
import com.dtp.documentManagement.dto.Response;
import com.dtp.documentManagement.dto.UpdateFolderRequest;
import com.dtp.documentManagement.entities.Document;
import com.dtp.documentManagement.entities.Folder;
import com.dtp.documentManagement.entities.User;
import com.dtp.documentManagement.repositories.DocumentRepository;
import com.dtp.documentManagement.repositories.FolderRepository;
import com.dtp.documentManagement.repositories.UserRepository;

import java.util.*;

@Service
public class FolderServiceImpl implements FolderService {

    @Autowired
    FolderRepository folderRepository;

    @Autowired
    DocumentRepository documentRepository;

    @Autowired
    DocumentService documentService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    NotificationService notificationService;

    /* @Autowired
     private SimpMessagingTemplate messagingTemplate;*/
    @Override
    public List<Folder> retrieveAllFolders() {
        List<Folder> AllFolders = (List<Folder>) folderRepository.findAllByOrderByFolderIdDesc();

        List<Folder> activeFolders = new ArrayList<>();
        for (Folder folder : AllFolders) {
            if (!folder.getArchived()) {
                activeFolders.add(folder);
            }
        }
        return activeFolders;
    }

    @Override
    public List<Folder> retrieveActiveRootFolders() {
        List<Folder> AllFolders = (List<Folder>) folderRepository.findAllByOrderByFolderIdDesc();
        List<Folder> rootFolders = new ArrayList<>();
        for (Folder folder : AllFolders) {
            if (folder.getParent() == null && !folder.getArchived()) {
                rootFolders.add(folder);
            }
        }
        return rootFolders;
    }

    @Override
    public Page<Object> retrieveActiveRootFoldersAndDocuments(int page) {
        List<Folder> AllFolders = folderRepository.findAllByOrderByFolderIdDesc();
        List<Folder> activeRootFolders = new ArrayList<>();
        for (Folder folder : AllFolders) {
            if (folder.getParent() == null && !folder.getArchived()) {
                activeRootFolders.add(folder);
            }
        }
       /* List<Document> AllDocuments = (List<Document>) documentRepository.findAll();
        List<Document> activeRootDocuments = new ArrayList<>();
        for(Document document : AllDocuments ){
            if(document.getFolder() == null && !document.getArchived()){
                activeRootDocuments.add(document);
            }
        }*/
        List<Document> activeRootDocuments = documentService.retrieveActiveRootDocuments();
        List<Object> documentsAndFolders = new ArrayList<>();
        documentsAndFolders.addAll(activeRootFolders);
        documentsAndFolders.addAll(activeRootDocuments);

        int pageSize = 5;
        int startIndex = page * pageSize;
        int endIndex = Math.min(startIndex + pageSize, documentsAndFolders.size());

        return new PageImpl<>(documentsAndFolders.subList(startIndex, endIndex), PageRequest.of(page, pageSize), documentsAndFolders.size());
    }

    @Override
    public List<Folder> retrieveAllActiveFolders() {
        List<Folder> AllFolders = (List<Folder>) folderRepository.findAllByOrderByFolderIdDesc();
        List<Folder> folders = new ArrayList<>();
        for (Folder folder : AllFolders) {
            if (!folder.getArchived()) {
                folders.add(folder);
            }
        }
        return folders;
    }

    /*@Override
    public List<Folder> retrieveArchivedRootFolders() {
        List<Folder> AllFolders = (List<Folder>) folderRepository.findAllByOrderByFolderIdDesc();
        List<Folder> archivedRootFolders = new ArrayList<>();
        for(Folder folder : AllFolders ){
            if(folder.getParent() == null && folder.getArchived()){
                archivedRootFolders.add(folder);
            }
        }
        return archivedRootFolders;
    }*/

    @Override
    public Page<Object> retrieveArchivedRootFoldersAndDocuments(int page) {
        List<Folder> AllFolders = folderRepository.findAllByOrderByFolderIdDesc();
        List<Folder> archivedRootFolders = new ArrayList<>();
        for (Folder folder : AllFolders) {
            if (folder.getParent() == null && folder.getArchived()) {
                archivedRootFolders.add(folder);
            }
        }
        List<Document> archivedRootDocuments = documentService.retrieveArchivedRootDocuments();

        List<Object> documentsAndFolders = new ArrayList<>();
        documentsAndFolders.addAll(archivedRootFolders);
        documentsAndFolders.addAll(archivedRootDocuments);

        int pageSize = 5;
        int startIndex = page * pageSize;
        int endIndex = Math.min(startIndex + pageSize, documentsAndFolders.size());

        return new PageImpl<>(documentsAndFolders.subList(startIndex, endIndex), PageRequest.of(page, pageSize), documentsAndFolders.size());
    }

    @Override
    public Long retrieveParentFolderId(Long folderId) {
        Folder folder = folderRepository.findById(folderId).orElse(null);
        if (folder != null && folder.getParent() != null) {
            return folder.getParent().getFolderId();
        }
        return null;
    }

    @Override
    public List<Folder> retrieveAllArchivedFolders() {
        List<Folder> AllFolders = folderRepository.findAllByOrderByFolderIdDesc();
        List<Folder> folders = new ArrayList<>();
        for (Folder folder : AllFolders) {
            if (folder.getArchived()) {
                folders.add(folder);
            }
        }
        return folders;
    }

    @Override
    public Response retrieveFolder(Long folderId) {
        Folder folder = folderRepository.findById(folderId).orElse(null);
        if (folder != null) {
            return new Response(200, "Folder retrieved", folder);
        }
        return new Response(404, "Folder Not exist");
    }

    /* @Override
     public Page<Object> retrieveFolder2(Long folderId, int page) {
         Folder folder = folderRepository.findById(folderId).orElse(null);
         List<Folder> folderList = new ArrayList<>();
         Set<Document> documentList = new HashSet<>();
         List<Object> documentsAndFolder = new ArrayList<>();
         if(folder!=null){
             folderList = folder.getSubFolders();
             documentsAndFolder.add(folderList);
             documentList = folder.getDocuments();
             documentsAndFolder.add(documentList);
             return documentsAndFolder(new PageRequest(page, 5));
         }
         return null;
     }*/
    @Override
    public Page<Object> retrieveFolder2(Long folderId, int page) {
        Folder folder = folderRepository.findById(folderId).orElse(null);
        List<Folder> subFolders = new ArrayList<>();
        Set<Document> documents = new HashSet<>();

        if (folder != null) {
            subFolders = folder.getSubFolders();
            documents = folder.getDocuments();
        }

        List<Object> documentsAndFolders = new ArrayList<>();
        documentsAndFolders.addAll(subFolders);
        documentsAndFolders.addAll(documents);

        int pageSize = 5;
        int startIndex = page * pageSize;
        int endIndex = Math.min(startIndex + pageSize, documentsAndFolders.size());

        return new PageImpl<>(documentsAndFolders.subList(startIndex, endIndex), PageRequest.of(page, pageSize), documentsAndFolders.size());
    }

    @Override
    public Response addFolder(AddFolderRequest request) {
        Folder folder = new Folder(request.getName(),
                request.getDescription(),
                request.getTags());
        folder.setCreationDate(new Date());
        folder.setModificationDate(new Date());
        if (request.getAuthor() != null) {
            User user = userRepository.findById(request.getAuthor()).get();
            folder.setAuthor(user);
        }
        if (request.getParent() != null) {
            Folder folder1 = folderRepository.findById(request.getParent()).get();
            folder.setParent(folder1);
        }
        folderRepository.save(folder);
        /*AddNotificationRequest addNotificationRequest = new AddNotificationRequest();
        addNotificationRequest.setContent(folder.getAuthor().getFirstName() + " " +folder.getAuthor().getLastName() + " added a new folder " + "'"+ folder.getName()+ "'") ;
        addNotificationRequest.setUserId(folder.getAuthor().getUserId());
        addNotificationRequest.setFolderId(folder.getFolderId());
        notificationService.addNotification(addNotificationRequest);*/
        return new Response(200, "Folder added successfully", folder);
    }

    @Override
    public Response updateFolder(UpdateFolderRequest request, Long folderId) {
        Folder folder = folderRepository.findById(folderId).orElse(null);
        if (folder != null) {
            folder.setName(request.getName());
            folder.setDescription(request.getDescription());
            folder.setTags(request.getTags());
            if (request.getParent() != null) {
                folder.setParent(folderRepository.findById(request.getParent()).get());
            }
            if(request.getParent() == null){
                folder.setParent(null);
            }
            folder.setModificationDate(new Date());
            folderRepository.save(folder);
            return new Response(200, "Folder updated successfully", folder);
        }
        return new Response(404, "Folder not exist");

    }

    @Override
    public Response archiveFolder(long folderId) {
        Folder folder = folderRepository.findById(folderId).orElse(null);
        if (folder != null) {
            folder.setArchived(true);
            folder.setModificationDate(new Date());
            folder.setParent(null);
            for (Document document : folder.getDocuments()) {
                document.setArchived(true);
                documentRepository.save(document);
            }
            for (Folder subFolder : folder.getSubFolders()) {
                subFolder.setArchived(true);
                folderRepository.save(subFolder);
                for (Document subDocument : subFolder.getDocuments()) {
                    subDocument.setArchived(true);
                    documentRepository.save(subDocument);
                }
            }
            folderRepository.save(folder);
            return new Response(200, "Folder archived successfully", folder);
        }
        return new Response(404, "Folder not exist");

    }

    @Override
    public Response UnarchiveFolder(long folderId) {
        Folder folder = folderRepository.findById(folderId).orElse(null);
        if (folder != null) {
            folder.setArchived(false);
            folder.setModificationDate(new Date());
            folder.setParent(null);
            for (Document document : folder.getDocuments()) {
                document.setArchived(false);
                documentRepository.save(document);
            }
            for (Folder subFolder : folder.getSubFolders()) {
                subFolder.setArchived(false);
                folderRepository.save(subFolder);
                for (Document subDocument : subFolder.getDocuments()) {
                    subDocument.setArchived(false);
                    documentRepository.save(subDocument);
                }
            }
            folderRepository.save(folder);
            return new Response(200, "Folder unarchived successfully", folder);
        }
        return new Response(404, "Folder not exist");

    }

    @Override
    public Response deleteFolder(Long folderId) {
        Folder folder = folderRepository.findById(folderId).orElse(null);
        if (folder != null) {
            folderRepository.deleteById(folder.getFolderId());
            return new Response(200, "Folder deleted successfully");
        }
        return new Response(404, "Folder not exist");

    }

    @Override
    public List<Folder> getValidMoveFolders(Long folderId) {
        Folder folderToMove = folderRepository.findById(folderId).orElse(null);

        if (folderToMove == null) {
            return Collections.emptyList();
        }

        List<Folder> allFolders = retrieveAllActiveFolders();
        List<Folder> validMoveFolders = new ArrayList<>();

        for (Folder candidateFolder : allFolders) {
            if (!isDescendantFolder(folderToMove, candidateFolder)) {
                validMoveFolders.add(candidateFolder);
                //string.add(candidateFolder.getName());
            }
        }


       //return string;

        return validMoveFolders;
    }

    @Override
    public boolean isDescendantFolder(Folder folderToMove, Folder candidateFolder) {
        if (folderToMove.getFolderId() == candidateFolder.getFolderId()) {
            return false;
        }

        Folder parent = candidateFolder.getParent();
        while (parent != null) {
            if (folderToMove.getFolderId() == parent.getFolderId()) {
                return true;
            }
            parent = parent.getParent();
        }

        for (Folder subFolder : candidateFolder.getSubFolders()) {
            if (isDescendantFolder(folderToMove, subFolder)) {
                return true;
            }
        }

        return false;
    }
}
