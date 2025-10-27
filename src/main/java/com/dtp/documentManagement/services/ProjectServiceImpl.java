package com.dtp.documentManagement.services;

import net.coobird.thumbnailator.Thumbnails;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.dtp.documentManagement.configurations.JwtUtils;
import com.dtp.documentManagement.dto.*;
import com.dtp.documentManagement.entities.*;
import com.dtp.documentManagement.repositories.*;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.*;

@Service
public class ProjectServiceImpl implements ProjectService {
    @Autowired
    DocumentRepository documentRepository;

    @Autowired
    DocumentPDFRepository documentPDFRepository;

    @Autowired
    DocumentWordRepository documentWordRepository;

    @Autowired
    DocumentTxtRepository documentTxtRepository;

    @Autowired
    DocumentPPTRepository documentPPTRepository;

    @Autowired
    DocumentExcelRepository documentExcelRepository;

    @Autowired
    DocumentVersionRepository documentVersionRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    IUserService userService;

    @Autowired
    FolderRepository folderRepository;

    @Autowired
    ProjectRepository projectRepository;

    @Autowired
    FolderService folderService;

    @Autowired
    NotificationService notificationService;

    @Autowired
    JwtUtils jwtUtils;

    @Autowired
    DocumentService documentService;

    private static final String UPLOADED_FOLDER = "uploads/";

    private static final int SIZE = 5;

    @Override
    public Project retrieveProject(Long projectId) {
        return projectRepository.findById(projectId).orElse(null);
    }

    @Override
    public List<Project> retrieveAllProject() {
        return (List<Project>) projectRepository.findAll();
    }

    @Override
    public Page<Project> retrieveAllProjectWithPagination(int page) {
        List<Project> projectList = (List<Project>) projectRepository.findAll();
        int pageSize = 5;
        int startIndex = page * pageSize;
        int endIndex = Math.min(startIndex + pageSize, projectList.size());

        return new PageImpl<>(projectList.subList(startIndex, endIndex), PageRequest.of(page, pageSize), projectList.size());
    }

    @Override
    public Response addProject(AddProjectRequest request) {
        Project project = new Project();
        project.setName(request.getName());
        return new Response(200, "Project added successfully", projectRepository.save(project));
    }

    @Override
    public long retrieveProjectIdByAdmin(HttpServletRequest request) {
        String token = jwtUtils.resolveToken(request);
        Admin admin = (Admin) userRepository.findByEmail(jwtUtils.extractUsername(token));
        ;
        if (admin.getProject() != null) {
            return admin.getProject().getProjectId();
        }
        return 999999;
    }

    @Override
    public Admin retrieveAdminByProject(Long projectId) {
        Project project = projectRepository.findById(projectId).orElse(null);
        if (project != null) {
            return project.getAdmin();
        } else {
            return null;
        }
    }

    @Override
    public Long retrieveProjectIdByAdmin2(HttpServletRequest request) {
        String token = jwtUtils.resolveToken(request);
        Admin admin = (Admin) userRepository.findByEmail(jwtUtils.extractUsername(token));
        return admin.getProject().getProjectId();
    }

    @Override
    public UserApi retrieveUserApi(HttpServletRequest request) {
        String token = jwtUtils.resolveToken(request);
        String role = jwtUtils.getRolesFromToken(token);

        switch (role) {
            case "UserApiRWF": {
                UserApiRWF user = (UserApiRWF) userRepository.findByEmail(jwtUtils.extractUsername(token));
                return new UserApi(user, user.getProjectId());
            }
            case "UserApiRW": {
                UserApiRW user = (UserApiRW) userRepository.findByEmail(jwtUtils.extractUsername(token));
                return new UserApi(user, user.getProjectId());
            }
            case "UserApiR": {
                UserApiR user = (UserApiR) userRepository.findByEmail(jwtUtils.extractUsername(token));
                return new UserApi(user, user.getProjectId());
            }
            case "UserApiRF": {
                UserApiRF user = (UserApiRF) userRepository.findByEmail(jwtUtils.extractUsername(token));
                return new UserApi(user, user.getProjectId());
            }
            case "UserApiW": {
                UserApiW user = (UserApiW) userRepository.findByEmail(jwtUtils.extractUsername(token));
                return new UserApi(user, user.getProjectId());
            }
        }

        return null;
    }

    @Override
    public Project retrieveProjectByUser(HttpServletRequest request) {
        long projectId = retrieveUserApi(request).getProjectId();
        if (projectId != 0 && projectRepository.existsById(projectId)) {
            return projectRepository.findById(projectId).get();
        }
        return null;
    }
    Page<Document> returnPageDocument(List<Document> documents,int page ){
        int pageSize = 5;
        int startIndex = page * pageSize;
        int endIndex = Math.min(startIndex + pageSize, documents.size());

        return new PageImpl<>(documents.subList(startIndex, endIndex), PageRequest.of(page, pageSize), documents.size());
    }
    @Override
    public Page<Document> retrieveAllDocumentByProjectForUserApi(HttpServletRequest request, Long projectId, int page) {
       return returnPageDocument(projectRepository.findById(retrieveProjectByUser(request).getProjectId()).get().getDocuments(), page);
    }

    @Override
    public Page<Document> retrieveArchivedRootDocumentsByProjectForUserApi(HttpServletRequest request, Long projectId, int page) {
       return returnPageDocument(documentRepository.findArchivedRootDocumentsByProject(projectId), page);
    }

    @Override
    public Page<Document> retrieveAllArchivedDocumentsByProjectForUserApi(HttpServletRequest request, Long projectId, int page) {
        return returnPageDocument(documentRepository.findAllArchivedDocumentsByProject(projectId), page);
    }

    @Override
    public Page<Document> retrieveActiveRootDocumentsByProjectForUserApi(HttpServletRequest request, Long projectId, int page) {
         return returnPageDocument(documentRepository.findActiveRootDocumentsByProject(projectId), page);
    }

    @Override
    public Page<Document> retrieveAllActiveDocumentsByProjectForUserApi(HttpServletRequest request, Long projectId, int page) {
        return returnPageDocument(documentRepository.findAllActiveDocumentsByProject(projectId), page);
    }

    @Override
    public Response retrieveDocumentByDocumentIdAndProjectIdForUserApi(HttpServletRequest request, Long projectId, Long documentId) {
        if (retrieveProjectByUser(request).getProjectId() == projectId) {
            Project project = retrieveProjectByUser(request);
            Document document = documentRepository.findByDocumentIdAndProjectId(documentId, project.getProjectId());
            if (document != null) {
                return new Response(200, "document retrieved Successfully", document);
            } else {
                return new Response(404, "document not found");
            }
        } else {
            return new Response(400, "Invalid project");
        }
    }

    @Override
    public Response addDocumentsByProjectForUserApi(HttpServletRequest request, List<MultipartFile> multipartFiles, Long projectId, Long folderId) {
        if (retrieveProjectByUser(request).getProjectId() == projectId) {
            Project project = retrieveProjectByUser(request);
            if (!multipartFiles.isEmpty()) {
                for (MultipartFile file : multipartFiles) {
                    Document document = new Document();
                    document.setProject(project);
                    document.setCreationDate(new Date());
                    document.setModificationDate(new Date());
                    if (Objects.requireNonNull(file.getContentType()).contains("text/plain")) {
                        document.setFormat(FormatDocument.Text);
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("pdf")) {
                        document.setFormat(FormatDocument.PDF);
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("wordprocessingml.document") || Objects.requireNonNull(file.getContentType()).contains("msword")) {
                        document.setFormat(FormatDocument.Word);
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("spreadsheetml.sheet") || Objects.requireNonNull(file.getContentType()).contains("text/csv")) {
                        document.setFormat(FormatDocument.Excel);
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("presentationml.presentation")) {
                        document.setFormat(FormatDocument.PowerPoint);
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("image")) {
                        document.setFormat(FormatDocument.Image);
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("video")) {
                        document.setFormat(FormatDocument.Video);
                    }
                    try {
                        Path uploadPath = Paths.get(UPLOADED_FOLDER).toAbsolutePath().normalize();
                        Files.createDirectories(uploadPath);

                        String fileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
                        String fileExtension = FilenameUtils.getExtension(fileName);
                        UUID randomUUID = UUID.randomUUID();
                        fileName = randomUUID + "." + fileExtension;
                        Path filePath = uploadPath.resolve(fileName);
                        if (Objects.requireNonNull(file.getContentType()).contains("image")) {
                            BufferedImage resizedImage = Thumbnails.of(file.getInputStream()).size(1098, 717).asBufferedImage();
                            ImageIO.write(resizedImage, fileExtension, filePath.toFile());
                        } else {
                            Files.write(filePath, file.getBytes(), StandardOpenOption.CREATE);
                        }
                        document.setFileName(fileName);
                        document.setTitle(file.getOriginalFilename());
                        document.setSize(file.getSize());
                        document.setAuthor(retrieveUserApi(request).getUser());

                        if (folderId != null) {
                            Folder folder = folderRepository.findById(folderId).orElse(null);
                            document.setFolder(folder);
                        }
                        if (folderId == null) {
                            document.setFolder(null);
                        }
                        Document newDocument = documentRepository.save(document);
                        AddNotificationRequest addNotificationRequest = new AddNotificationRequest();
                        addNotificationRequest.setContent(newDocument.getAuthor().getUserName() + " added a new document ");
                        addNotificationRequest.setUserId(newDocument.getAuthor().getUserId());
                        addNotificationRequest.setDocumentId(newDocument.getDocumentId());
                        notificationService.addNotification(request, addNotificationRequest);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }

                }
                return new Response(200, "documents added successfully");
            }

            return new Response(404, "document not exist");
        } else {
            return new Response(400, "Invalid project");
        }
    }

    @Override
    public Response addDocumentsByProjectForAdmin(HttpServletRequest request, List<MultipartFile> multipartFiles, Long folderId) {
        Project project = projectRepository.findById(retrieveProjectIdByAdmin(request)).orElse(null);
        if (!multipartFiles.isEmpty()) {
            for (MultipartFile file : multipartFiles) {
                Document document = new Document();
                document.setProject(project);
                document.setCreationDate(new Date());
                document.setModificationDate(new Date());
                if (Objects.requireNonNull(file.getContentType()).contains("text/plain")) {
                    document.setFormat(FormatDocument.Text);
                }
                if (Objects.requireNonNull(file.getContentType()).contains("pdf")) {
                    document.setFormat(FormatDocument.PDF);
                }
                if (Objects.requireNonNull(file.getContentType()).contains("wordprocessingml.document") || Objects.requireNonNull(file.getContentType()).contains("msword")) {
                    document.setFormat(FormatDocument.Word);
                }
                if (Objects.requireNonNull(file.getContentType()).contains("spreadsheetml.sheet") || Objects.requireNonNull(file.getContentType()).contains("text/csv")) {
                    document.setFormat(FormatDocument.Excel);
                }
                if (Objects.requireNonNull(file.getContentType()).contains("presentationml.presentation")) {
                    document.setFormat(FormatDocument.PowerPoint);
                }
                if (Objects.requireNonNull(file.getContentType()).contains("image")) {
                    document.setFormat(FormatDocument.Image);
                }
                if (Objects.requireNonNull(file.getContentType()).contains("video")) {
                    document.setFormat(FormatDocument.Video);
                }
                try {
                    Path uploadPath = Paths.get(UPLOADED_FOLDER).toAbsolutePath().normalize();
                    Files.createDirectories(uploadPath);

                    String fileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
                    String fileExtension = FilenameUtils.getExtension(fileName);
                    UUID randomUUID = UUID.randomUUID();
                    fileName = randomUUID + "." + fileExtension;
                    Path filePath = uploadPath.resolve(fileName);
                    if (Objects.requireNonNull(file.getContentType()).contains("image")) {
                        BufferedImage resizedImage = Thumbnails.of(file.getInputStream()).size(1098, 717).asBufferedImage();
                        ImageIO.write(resizedImage, fileExtension, filePath.toFile());
                    } else {
                        Files.write(filePath, file.getBytes(), StandardOpenOption.CREATE);
                    }
                    document.setFileName(fileName);
                    document.setTitle(file.getOriginalFilename());
                    document.setSize(file.getSize());
                    if (folderId != null) {
                        Folder folder = folderRepository.findById(folderId).orElse(null);
                        document.setFolder(folder);
                    }
                    if (folderId == null) {
                        document.setFolder(null);
                    }
                    Document newDocument = documentRepository.save(document);
                    final String fileUrl = uploadPath + "/" + document.getFileName();
                    if (newDocument.getFormat() == FormatDocument.PDF) {
                        documentService.extractDataFromPDFFile(fileUrl, randomUUID.toString(), newDocument);
                    }
                    if (newDocument.getFormat() == FormatDocument.Word) {
                        documentService.extractDataFromWordFile(fileUrl, randomUUID.toString(), newDocument);
                    }
                    if (newDocument.getFormat() == FormatDocument.Text) {
                        documentService.extractDataFromTextFile(fileUrl, newDocument);
                    }
                    if (newDocument.getFormat() == FormatDocument.PowerPoint) {
                        documentService.extractDataFromPPTFile(fileUrl, randomUUID.toString(), newDocument);
                    }
                    if (newDocument.getFormat() == FormatDocument.Excel) {
                        //extractDataFromExcelFile(fileUrl,newDocument);
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

            }

            return new Response(200, "documents added successfully");
        }

        return new Response(404, "document not exist");
    }

    @Override
    public Response addDocumentsApiWithExtractionDataByProject(HttpServletRequest request, List<MultipartFile> multipartFiles, Long projectId, Long folderId) {
        if (retrieveProjectByUser(request).getProjectId() == projectId) {
            Project project = retrieveProjectByUser(request);
            if (!multipartFiles.isEmpty()) {
                for (MultipartFile file : multipartFiles) {
                    Document document = new Document();
                    document.setProject(project);
                    document.setCreationDate(new Date());
                    if (Objects.requireNonNull(file.getContentType()).contains("text/plain")) {
                        document.setFormat(FormatDocument.Text);
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("pdf")) {
                        document.setFormat(FormatDocument.PDF);
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("wordprocessingml.document") || Objects.requireNonNull(file.getContentType()).contains("msword")) {
                        document.setFormat(FormatDocument.Word);
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("spreadsheetml.sheet") || Objects.requireNonNull(file.getContentType()).contains("text/csv")) {
                        document.setFormat(FormatDocument.Excel);
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("presentationml.presentation")) {
                        document.setFormat(FormatDocument.PowerPoint);
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("image")) {
                        document.setFormat(FormatDocument.Image);
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("video")) {
                        document.setFormat(FormatDocument.Video);
                    }
                    try {
                        Path uploadPath = Paths.get(UPLOADED_FOLDER).toAbsolutePath().normalize();
                        Files.createDirectories(uploadPath);

                        String fileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
                        String fileExtension = FilenameUtils.getExtension(fileName);
                        UUID randomUUID = UUID.randomUUID();
                        fileName = randomUUID + "." + fileExtension;
                        Path filePath = uploadPath.resolve(fileName);
                        if (Objects.requireNonNull(file.getContentType()).contains("image")) {
                            BufferedImage resizedImage = Thumbnails.of(file.getInputStream()).size(1098, 717).asBufferedImage();
                            ImageIO.write(resizedImage, fileExtension, filePath.toFile());
                        } else {
                            Files.write(filePath, file.getBytes(), StandardOpenOption.CREATE);
                        }
                        document.setFileName(fileName);
                        document.setTitle(file.getOriginalFilename());
                        document.setSize(file.getSize());
                        document.setAuthor(retrieveUserApi(request).getUser());
                        if (folderId != null) {
                            Folder folder = folderRepository.findById(folderId).orElse(null);
                            document.setFolder(folder);
                        }
                        if (folderId == null) {
                            document.setFolder(null);
                        }
                        Document newDocument = documentRepository.save(document);
                        final String fileUrl = uploadPath + "/" + document.getFileName();
                        if (newDocument.getFormat() == FormatDocument.PDF) {
                            documentService.extractDataFromPDFFile(fileUrl, randomUUID.toString(), newDocument);
                        }
                        if (newDocument.getFormat() == FormatDocument.Word) {
                            documentService.extractDataFromWordFile(fileUrl, randomUUID.toString(), newDocument);
                        }
                        if (newDocument.getFormat() == FormatDocument.Text) {
                            documentService.extractDataFromTextFile(fileUrl, newDocument);
                        }
                        if (newDocument.getFormat() == FormatDocument.PowerPoint) {
                            documentService.extractDataFromPPTFile(fileUrl, randomUUID.toString(), newDocument);
                        }
                        if (newDocument.getFormat() == FormatDocument.Excel) {
                            //extractDataFromExcelFile(fileUrl,newDocument);
                        }
                        AddNotificationRequest addNotificationRequest = new AddNotificationRequest();
                        addNotificationRequest.setContent(newDocument.getAuthor().getUserName() + " added a new document with data processing  ");
                        addNotificationRequest.setUserId(newDocument.getAuthor().getUserId());
                        addNotificationRequest.setDocumentId(newDocument.getDocumentId());
                        notificationService.addNotification(request, addNotificationRequest);

                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }

                }


                return new Response(200, "documents added successfully");
            }
            return new Response(404, "document not exist");
        } else {
            return new Response(400, "Invalid project");
        }
    }

    @Override
    public Response extractionDataFromDocumentByProject(HttpServletRequest request, Long projectId, Long documentId) {
        if (retrieveProjectByUser(request).getProjectId() == projectId) {
            Project project = retrieveProjectByUser(request);
            Document document = documentRepository.findByDocumentIdAndProjectId(documentId, project.getProjectId());
            Path uploadPath = Paths.get(UPLOADED_FOLDER).toAbsolutePath().normalize();
            UUID randomUUID = UUID.randomUUID();
            final String fileUrl = uploadPath + "/" + document.getFileName();
            if (document.getFormat() == FormatDocument.PDF) {
                documentService.extractDataFromPDFFile(fileUrl, randomUUID.toString(), document);
            }
            if (document.getFormat() == FormatDocument.Word) {
                documentService.extractDataFromWordFile(fileUrl, randomUUID.toString(), document);
            }
            if (document.getFormat() == FormatDocument.Text) {
                documentService.extractDataFromTextFile(fileUrl, document);
            }
            if (document.getFormat() == FormatDocument.PowerPoint) {
                documentService.extractDataFromPPTFile(fileUrl, randomUUID.toString(), document);
            }
            /*if(document.getFormat() == FormatDocument.Excel){
                extractDataFromExcelFile(fileUrl,newDocument);
            }*/
            AddNotificationRequest addNotificationRequest = new AddNotificationRequest();
            addNotificationRequest.setContent(document.getAuthor().getUserName() + " extracted data from the document ");
            addNotificationRequest.setUserId(document.getAuthor().getUserId());
            addNotificationRequest.setDocumentId(document.getDocumentId());
            notificationService.addNotification(request, addNotificationRequest);
            return new Response(200, "Successful extraction of data from the document has been performed.");
        } else {
            return new Response(400, "Invalid project");
        }
    }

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
    @Override
    public Response updateDocumentByProjectForAdmin(HttpServletRequest httpServletRequest, UpdateDocumentRequest request, MultipartFile file, Long documentId) {
        Project project = projectRepository.findById(retrieveProjectIdByAdmin(httpServletRequest)).orElse(null);
        if (project != null ) {
            Document document = documentRepository.findById(documentId).orElse(null);
            if (document != null && document.getProject() != null && document.getProject().getProjectId() == project.getProjectId()) {
                if (!file.isEmpty()) {
                    String newFormat = "";
                    if (Objects.requireNonNull(file.getContentType()).contains("text/plain")) {
                        newFormat = "Text";
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("pdf")) {
                        newFormat = "PDF";
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("wordprocessingml.document") || Objects.requireNonNull(file.getContentType()).contains("msword")) {
                        newFormat = "Word";
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("spreadsheetml.sheet") || Objects.requireNonNull(file.getContentType()).contains("text/csv")) {
                        newFormat = "Excel";
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("presentationml.presentation")) {
                        newFormat = "PowerPoint";
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("image")) {
                        newFormat = "Image";
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("video")) {
                        newFormat = "Video";
                    }
                    if (document.getFormat().toString().equals(newFormat)) {
                        try {
                            Path uploadPath = Paths.get(UPLOADED_FOLDER).toAbsolutePath().normalize();
                            Files.createDirectories(uploadPath);

                            String newFileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
                            String fileExtension = FilenameUtils.getExtension(newFileName);
                            UUID randomUUID = UUID.randomUUID();
                            newFileName = randomUUID + "." + fileExtension;
                            Path filePath = uploadPath.resolve(newFileName);
                            if (Objects.requireNonNull(file.getContentType()).contains("image")) {
                                BufferedImage resizedImage = Thumbnails.of(file.getInputStream()).size(1098, 717).asBufferedImage();
                                ImageIO.write(resizedImage, fileExtension, filePath.toFile());
                            } else {
                                Files.write(filePath, file.getBytes(), StandardOpenOption.CREATE);
                            }
                            //////// new version ////
                            DocumentVersion newVersion = new DocumentVersion();
                            newVersion.setVersion(document.getVersion());
                            newVersion.setFileName(document.getFileName());
                            newVersion.setSize(document.getSize());
                            if (document.getModificationDate() != null) {
                                newVersion.setLastModification(document.getModificationDate());
                            } else {
                                newVersion.setLastModification(document.getCreationDate());
                            }

                            newVersion.setDocumentName(documentService.addNumberToFileTitle(document.getTitle(), (document.getVersion())));
                            newVersion.setDocument(document);
                            document.setVersion(document.getVersion() + 1);
                            document.getVersions().add(newVersion);
                            document.setFileName(newFileName);
                            //////// new version ////
                            document.setSize(file.getSize());
                            Document newDocument = documentRepository.save(document);

                            newDocument.setTitle(request.getTitle());
                            newDocument.setDescription(request.getDescription());
                            newDocument.setTags(request.getTags());
                            if (request.getFolder() != null) {
                                newDocument.setFolder(folderRepository.findById(request.getFolder()).orElse(null));
                            }
                            if(request.getFolder() == null){
                                newDocument.setFolder(null);
                            }
                            newDocument.setModificationDate(new Date());
                            documentRepository.save(newDocument);
                            return new Response(200, "Document updated successfully");
                                /*final String fileUrl = uploadPath + "/" + document.getFileName();
                                if(newDocument.getFormat() == FormatDocument.PDF){
                                    extractDataFromPDFFile(fileUrl,randomUUID.toString(),newDocument);
                                }
                                if(newDocument.getFormat() == FormatDocument.Word){
                                    extractDataFromWordFile(fileUrl,randomUUID.toString(),newDocument);
                                }
                                if(newDocument.getFormat() == FormatDocument.Text){
                                    extractDataFromTextFile(fileUrl,newDocument);
                                }
                                if(newDocument.getFormat() == FormatDocument.PowerPoint){
                                    extractDataFromPPTFile(fileUrl,randomUUID.toString(),newDocument);
                                }
                                if(newDocument.getFormat() == FormatDocument.Excel){
                                    //extractDataFromExcelFile(fileUrl,newDocument);
                               }*/
                        /*AddNotificationRequest addNotificationRequest = new AddNotificationRequest();
                        addNotificationRequest.setContent(newDocument.getAuthor().getFirstName() + " " +newDocument.getAuthor().getLastName() + " added a new document "+ newDocument.getFormat() + " '"+ newDocument.getTitle()+ "'") ;
                        addNotificationRequest.setUserId(newDocument.getAuthor().getUserId());
                        addNotificationRequest.setDocumentId(newDocument.getDocumentId());
                        notificationService.addNotification(addNotificationRequest);*/

                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }

                    } else {
                        return new Response(400, "document not match the format of old document");

                    }
                } else {
                    document.setTitle(request.getTitle());
                    document.setDescription(request.getDescription());
                    document.setTags(request.getTags());
                    if (request.getFolder() != null) {
                        document.setFolder(folderRepository.findById(request.getFolder()).orElse(null));
                    }
                    if(request.getFolder() == null){
                        document.setFolder(null);
                    }                    document.setModificationDate(new Date());
                    documentRepository.save(document);
                    return new Response(200, "Document updated successfully", document);
                }
            }
            return new Response(404, "Document not exist");
        } else {
            return new Response(400, "Invalid project");
        }
    }

    @Override
    public Response updateDocumentByProjectForUserApi(HttpServletRequest httpServletRequest, UpdateDocumentRequest request, MultipartFile file, Long documentId, Long projectId) {
        if (retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Document document = documentRepository.findById(documentId).orElse(null);
            if (document != null && document.getProject() != null && document.getProject().getProjectId() == projectId) {
                if (!file.isEmpty()) {
                    String newFormat = "";
                    if (Objects.requireNonNull(file.getContentType()).contains("text/plain")) {
                        newFormat = "Text";
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("pdf")) {
                        newFormat = "PDF";
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("wordprocessingml.document") || Objects.requireNonNull(file.getContentType()).contains("msword")) {
                        newFormat = "Word";
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("spreadsheetml.sheet") || Objects.requireNonNull(file.getContentType()).contains("text/csv")) {
                        newFormat = "Excel";
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("presentationml.presentation")) {
                        newFormat = "PowerPoint";
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("image")) {
                        newFormat = "Image";
                    }
                    if (Objects.requireNonNull(file.getContentType()).contains("video")) {
                        newFormat = "Video";
                    }
                    if (document.getFormat().toString().equals(newFormat)) {
                        try {
                            Path uploadPath = Paths.get(UPLOADED_FOLDER).toAbsolutePath().normalize();
                            Files.createDirectories(uploadPath);

                            String newFileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
                            String fileExtension = FilenameUtils.getExtension(newFileName);
                            UUID randomUUID = UUID.randomUUID();
                            newFileName = randomUUID + "." + fileExtension;
                            Path filePath = uploadPath.resolve(newFileName);
                            if (Objects.requireNonNull(file.getContentType()).contains("image")) {
                                BufferedImage resizedImage = Thumbnails.of(file.getInputStream()).size(1098, 717).asBufferedImage();
                                ImageIO.write(resizedImage, fileExtension, filePath.toFile());
                            } else {
                                Files.write(filePath, file.getBytes(), StandardOpenOption.CREATE);
                            }
                            //////// new version ////
                            DocumentVersion newVersion = new DocumentVersion();
                            newVersion.setVersion(document.getVersion() + 1);
                            newVersion.setFileName(document.getFileName());
                            if (document.getModificationDate() != null) {
                                newVersion.setLastModification(document.getModificationDate());
                            } else {
                                newVersion.setLastModification(document.getCreationDate());
                            }

                            newVersion.setDocumentName(documentService.addNumberToFileTitle(document.getTitle(), (document.getVersion() + 1)));
                            newVersion.setDocument(document);
                            document.setVersion(document.getVersion() + 1);
                            document.getVersions().add(newVersion);
                            document.setFileName(newFileName);
                            //////// new version ////
                            document.setSize(file.getSize());
                            Document newDocument = documentRepository.save(document);

                            newDocument.setTitle(request.getTitle());
                            newDocument.setDescription(request.getDescription());
                            newDocument.setTags(request.getTags());
                            if (request.getFolder() != null) {
                                document.setFolder(folderRepository.findById(request.getFolder()).orElse(null));
                            }
                            newDocument.setModificationDate(new Date());
                            documentRepository.save(newDocument);
                            AddNotificationRequest addNotificationRequest = new AddNotificationRequest();
                            addNotificationRequest.setContent(newDocument.getAuthor().getUserName() + " updated the document ");
                            addNotificationRequest.setUserId(newDocument.getAuthor().getUserId());
                            addNotificationRequest.setDocumentId(newDocument.getDocumentId());
                            notificationService.addNotification(httpServletRequest, addNotificationRequest);
                            return new Response(200, "Document updated successfully");
                                /*final String fileUrl = uploadPath + "/" + document.getFileName();
                                if(newDocument.getFormat() == FormatDocument.PDF){
                                    extractDataFromPDFFile(fileUrl,randomUUID.toString(),newDocument);
                                }
                                if(newDocument.getFormat() == FormatDocument.Word){
                                    extractDataFromWordFile(fileUrl,randomUUID.toString(),newDocument);
                                }
                                if(newDocument.getFormat() == FormatDocument.Text){
                                    extractDataFromTextFile(fileUrl,newDocument);
                                }
                                if(newDocument.getFormat() == FormatDocument.PowerPoint){
                                    extractDataFromPPTFile(fileUrl,randomUUID.toString(),newDocument);
                                }
                                if(newDocument.getFormat() == FormatDocument.Excel){
                                    //extractDataFromExcelFile(fileUrl,newDocument);
                               }*/
                        /*AddNotificationRequest addNotificationRequest = new AddNotificationRequest();
                        addNotificationRequest.setContent(newDocument.getAuthor().getFirstName() + " " +newDocument.getAuthor().getLastName() + " added a new document "+ newDocument.getFormat() + " '"+ newDocument.getTitle()+ "'") ;
                        addNotificationRequest.setUserId(newDocument.getAuthor().getUserId());
                        addNotificationRequest.setDocumentId(newDocument.getDocumentId());
                        notificationService.addNotification(addNotificationRequest);*/

                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }

                    } else {
                        return new Response(400, "document not match the format of old document");

                    }
                } else {
                    document.setTitle(request.getTitle());
                    document.setDescription(request.getDescription());
                    document.setTags(request.getTags());
                    if (request.getFolder() != null) {
                        document.setFolder(folderRepository.findById(request.getFolder()).orElse(null));
                    }
                    document.setModificationDate(new Date());
                    Document newDocument = documentRepository.save(document);
                    AddNotificationRequest addNotificationRequest = new AddNotificationRequest();
                    addNotificationRequest.setContent(newDocument.getAuthor().getUserName() + " updated the document ");
                    addNotificationRequest.setUserId(newDocument.getAuthor().getUserId());
                    addNotificationRequest.setDocumentId(newDocument.getDocumentId());
                    notificationService.addNotification(httpServletRequest, addNotificationRequest);
                    return new Response(200, "Document updated successfully", document);
                }
            }
            return new Response(404, "Document not exist");
        } else {
            return new Response(400, "Invalid project");
        }
    }

    @Override
    public Response archiveDocument(HttpServletRequest httpServletRequest, Long projectId, Long documentId) {
        if (retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Document document = documentRepository.findById(documentId).orElse(null);
            if (document != null && document.getProject() != null && document.getProject().getProjectId() == projectId) {
                document.setArchived(true);
                document.setModificationDate(new Date());
                document.setFolder(null);
                Document newDocument = documentRepository.save(document);
                AddNotificationRequest addNotificationRequest = new AddNotificationRequest();
                addNotificationRequest.setContent(newDocument.getAuthor().getUserName() + " archived the document ");
                addNotificationRequest.setUserId(newDocument.getAuthor().getUserId());
                addNotificationRequest.setDocumentId(newDocument.getDocumentId());
                notificationService.addNotification(httpServletRequest, addNotificationRequest);
                return new Response(200, "Document archived successfully", document);
            }
            return new Response(404, "Document not exist");
        } else {
            return new Response(400, "Invalid project");
        }
    }

    @Override
    public Response unarchiveDocument(HttpServletRequest httpServletRequest, Long projectId, Long documentId) {
        if (retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Document document = documentRepository.findById(documentId).orElse(null);
            if (document != null && document.getProject() != null && document.getProject().getProjectId() == projectId) {
                document.setArchived(false);
                document.setModificationDate(new Date());
                Document newDocument = documentRepository.save(document);
                AddNotificationRequest addNotificationRequest = new AddNotificationRequest();
                addNotificationRequest.setContent(newDocument.getAuthor().getUserName() + " unarchived the document ");
                addNotificationRequest.setUserId(newDocument.getAuthor().getUserId());
                addNotificationRequest.setDocumentId(newDocument.getDocumentId());
                notificationService.addNotification(httpServletRequest, addNotificationRequest);
                return new Response(200, "Document unarchived successfully", document);
            }
            return new Response(404, "Document not exist");
        } else {
            return new Response(400, "Invalid project");
        }
    }

    @Override
    public ResponseEntity<byte[]> retrieveFileByProject(HttpServletRequest httpServletRequest, Long projectId, String fileName) throws IOException {
        if (retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Document document = documentRepository.findByFileName(fileName);
            if (document.getProject().getProjectId() != projectId) {
                return ResponseEntity.notFound().build();
            } else {
                File file = new File(UPLOADED_FOLDER + document.getFileName());
                byte[] fileBytes = FileUtils.readFileToByteArray(file);
                if (fileBytes == null) {
                    return ResponseEntity.notFound().build();
                }
                String extension = FilenameUtils.getExtension(fileName);
                MediaType mediaType = null;

                switch (extension.toLowerCase()) {
                    case "pdf":
                        mediaType = MediaType.APPLICATION_PDF;
                        break;
                    case "doc":
                    case "docx":
                        mediaType = MediaType.valueOf("application/msword");
                        break;
                    case "xls":
                    case "xlsx":
                        mediaType = MediaType.valueOf("application/vnd.ms-excel");
                        break;
                    case "ppt":
                    case "pptx":
                        mediaType = MediaType.valueOf("application/vnd.ms-powerpoint");
                        break;
                    case "jpg":
                    case "jpeg":
                        mediaType = MediaType.IMAGE_JPEG;
                        break;
                    case "png":
                        mediaType = MediaType.IMAGE_PNG;
                        break;
                    case "gif":
                        mediaType = MediaType.IMAGE_GIF;
                        break;
                    case "mp4":
                        mediaType = MediaType.valueOf("video/mp4");
                        break;
                    case "txt":
                        mediaType = MediaType.TEXT_PLAIN;
                        break;
                    default:
                        mediaType = MediaType.APPLICATION_OCTET_STREAM;
                        break;
                }

                return ResponseEntity.ok()
                        .contentType(mediaType)
                        .body(fileBytes);
            }
        } else {
            return ResponseEntity.notFound().build();
        }
    }


    //folders
    ////////////////////////***********************//////////////////////////////
    @Override
    public Page<Folder> retrieveAllFolderByProject(HttpServletRequest request, Long projectId, int page) {
        List<Folder> folders = projectRepository.findById(retrieveProjectByUser(request).getProjectId()).get().getFolders();
        int pageSize = 5;
        int startIndex = page * pageSize;
        int endIndex = Math.min(startIndex + pageSize, folders.size());

        return new PageImpl<>(folders.subList(startIndex, endIndex), PageRequest.of(page, pageSize), folders.size());
    }

    @Override
    public Page<Folder> retrieveAllActiveFoldersByProjectForUserApi(HttpServletRequest request, Long projectId, int page) {
        List<Folder> folders =folderRepository.findFoldersByArchivedFalseAndProject_ProjectId(projectId);
            int pageSize = 5;
            int startIndex = page * pageSize;
            int endIndex = Math.min(startIndex + pageSize, folders.size());
            return new PageImpl<>(folders.subList(startIndex, endIndex), PageRequest.of(page, pageSize), folders.size());
    }

    @Override
    public Page<Folder> retrieveArchivedRootFoldersByProjectForUserApi(HttpServletRequest request, Long projectId, int page) {
       List<Folder> folders = folderRepository.findFoldersByArchivedTrueAndParentNullAndProject_ProjectId(projectId);
        int pageSize = 5;
        int startIndex = page * pageSize;
        int endIndex = Math.min(startIndex + pageSize, folders.size());
        return new PageImpl<>(folders.subList(startIndex, endIndex), PageRequest.of(page, pageSize), folders.size());
    }

    @Override
    public Page<Folder> retrieveAllArchivedFoldersByProjectForUserApi(HttpServletRequest request, Long projectId, int page) {
        List<Folder> folders = folderRepository.findFoldersByArchivedTrueAndProject_ProjectId(projectId);
        int pageSize = 5;
        int startIndex = page * pageSize;
        int endIndex = Math.min(startIndex + pageSize, folders.size());
        return new PageImpl<>(folders.subList(startIndex, endIndex), PageRequest.of(page, pageSize), folders.size());
    }

    @Override
    public Page<Folder> retrieveActiveRootFoldersByProjectForUserApi(HttpServletRequest request, Long projectId, int page) {
        List<Folder> folders = folderRepository.findFoldersByArchivedFalseAndParentNullAndProject_ProjectId(projectId);
        int pageSize = 5;
        int startIndex = page * pageSize;
        int endIndex = Math.min(startIndex + pageSize, folders.size());
        return new PageImpl<>(folders.subList(startIndex, endIndex), PageRequest.of(page, pageSize), folders.size());
    }
    ////////////////////////***********************//////////////////////////////




    @Override
    public List<Folder> retrieveAllActiveFoldersByProjectForAdmin(HttpServletRequest request) {
        Project project = projectRepository.findById(retrieveProjectIdByAdmin(request)).orElse(null);
        if (project != null) {
            return folderRepository.findFoldersByArchivedFalseAndProject_ProjectId(project.getProjectId());
        } else {
            return null;
        }
    }

    ///////////////////////////////////////////////////////////////////

    @Override
    public Response retrieveFolderByFolderIdAndProjectId(HttpServletRequest request, Long projectId, Long folderId) {
        if (retrieveProjectByUser(request).getProjectId() == projectId) {
            Project project = retrieveProjectByUser(request);
            Folder folder = folderRepository.findByFolderIdAndProjectId(folderId, project.getProjectId());
            if (folder != null) {
                return new Response(200, "folder retrieved Successfully", folder);
            } else {
                return new Response(404, "folder not found");
            }
        } else {
            return new Response(400, "Invalid project");
        }
    }

    @Override
    public Page<Object> searchActiveDocumentsAndFoldersByProjectIdForUserApi(HttpServletRequest httpServletRequest, Long projectId, String Sentences, int page) {
            String word = Sentences.trim();
            List<Document> documents = new ArrayList<>();
            List<Folder> folders = new ArrayList<>();
            for (Document document : documentService.retrieveAllActiveDocuments()) {
                if (((document.getTitle() != null && document.getTitle().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDescription() != null && document.getDescription().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getTags() != null && document.getTags().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDocumentPDF() != null && document.getDocumentPDF().getDocumentTitle() != null && document.getDocumentPDF().getDocumentTitle().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDocumentPDF() != null && document.getDocumentPDF().getContent() != null && document.getDocumentPDF().getContent().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDocumentExcel() != null && document.getDocumentExcel().getDocumentTitle() != null && document.getDocumentExcel().getDocumentTitle().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDocumentExcel() != null && document.getDocumentExcel().getContent() != null && document.getDocumentExcel().getContent().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDocumentPPT() != null && document.getDocumentPPT().getDocumentTitle() != null && document.getDocumentPPT().getDocumentTitle().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDocumentPPT() != null && document.getDocumentPPT().getContent() != null && document.getDocumentPPT().getContent().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDocumentTxt() != null && document.getDocumentTxt().getDocumentTitle() != null && document.getDocumentTxt().getDocumentTitle().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDocumentTxt() != null && document.getDocumentTxt().getContent() != null && document.getDocumentTxt().getContent().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDocumentWord() != null && document.getDocumentWord().getDocumentTitle() != null && document.getDocumentWord().getDocumentTitle().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDocumentWord() != null && document.getDocumentWord().getContent() != null && document.getDocumentWord().getContent().toLowerCase().contains(word.toLowerCase()))) &&
                        !document.getArchived() && document.getProject() != null &&  document.getProject().getProjectId() == projectId) {
                    documents.add(document);
                }
            }

            for (Folder folder : folderService.retrieveAllActiveFolders()) {
                if ((folder.getName() != null && folder.getName().toLowerCase().contains(word.toLowerCase())) ||
                        (folder.getTags() != null && folder.getTags().toLowerCase().contains(word.toLowerCase())) ||
                        (folder.getDescription() != null && folder.getDescription().toLowerCase().contains(word.toLowerCase())) &&
                               !folder.getArchived() && folder.getProject() != null && folder.getProject().getProjectId() == projectId) {
                    folders.add(folder);
                }
            }

            List<Object> documentsAndFolders = new ArrayList<>();
            documentsAndFolders.addAll(folders);
            documentsAndFolders.addAll(documents);

            int pageSize = 5;
            int startIndex = page * pageSize;
            int endIndex = Math.min(startIndex + pageSize, documentsAndFolders.size());

            return new PageImpl<>(documentsAndFolders.subList(startIndex, endIndex), PageRequest.of(page, pageSize), documentsAndFolders.size());
    }

    @Override
    public Page<Object> searchArchivedDocumentsAndFoldersByProjectIdForUserApi(HttpServletRequest httpServletRequest, Long projectId, String Sentences, int page) {
        String word = Sentences.trim();
        List<Document> documents = new ArrayList<>();
        List<Folder> folders = new ArrayList<>();
        for (Document document : documentService.retrieveAllActiveDocuments()) {
            if (((document.getTitle() != null && document.getTitle().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDescription() != null && document.getDescription().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getTags() != null && document.getTags().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentPDF() != null && document.getDocumentPDF().getDocumentTitle() != null && document.getDocumentPDF().getDocumentTitle().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentPDF() != null && document.getDocumentPDF().getContent() != null && document.getDocumentPDF().getContent().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentExcel() != null && document.getDocumentExcel().getDocumentTitle() != null && document.getDocumentExcel().getDocumentTitle().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentExcel() != null && document.getDocumentExcel().getContent() != null && document.getDocumentExcel().getContent().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentPPT() != null && document.getDocumentPPT().getDocumentTitle() != null && document.getDocumentPPT().getDocumentTitle().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentPPT() != null && document.getDocumentPPT().getContent() != null && document.getDocumentPPT().getContent().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentTxt() != null && document.getDocumentTxt().getDocumentTitle() != null && document.getDocumentTxt().getDocumentTitle().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentTxt() != null && document.getDocumentTxt().getContent() != null && document.getDocumentTxt().getContent().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentWord() != null && document.getDocumentWord().getDocumentTitle() != null && document.getDocumentWord().getDocumentTitle().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentWord() != null && document.getDocumentWord().getContent() != null && document.getDocumentWord().getContent().toLowerCase().contains(word.toLowerCase()))) &&
                    document.getArchived() && document.getProject() != null &&  document.getProject().getProjectId() == projectId) {
                documents.add(document);
            }
        }

        for (Folder folder : folderService.retrieveAllActiveFolders()) {
            if ((folder.getName() != null && folder.getName().toLowerCase().contains(word.toLowerCase())) ||
                    (folder.getTags() != null && folder.getTags().toLowerCase().contains(word.toLowerCase())) ||
                    (folder.getDescription() != null && folder.getDescription().toLowerCase().contains(word.toLowerCase())) &&
                            folder.getArchived() && folder.getProject() != null && folder.getProject().getProjectId() == projectId) {
                folders.add(folder);
            }
        }

        List<Object> documentsAndFolders = new ArrayList<>();
        documentsAndFolders.addAll(folders);
        documentsAndFolders.addAll(documents);

        int pageSize = 5;
        int startIndex = page * pageSize;
        int endIndex = Math.min(startIndex + pageSize, documentsAndFolders.size());

        return new PageImpl<>(documentsAndFolders.subList(startIndex, endIndex), PageRequest.of(page, pageSize), documentsAndFolders.size());
    }

    @Override
    public Response addFolderByProjectForUserApi(HttpServletRequest httpServletRequest, Long projectId, AddFolderRequestForUserApi request) {
        if (retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Folder folder = new Folder(request.getName(),
                    request.getDescription(),
                    request.getTags());
            folder.setCreationDate(new Date());
            folder.setModificationDate(new Date());
            folder.setProject(retrieveProjectByUser(httpServletRequest));
            folder.setAuthor(retrieveUserApi(httpServletRequest).getUser());
            if (request.getParent() != null) {
                Folder folder1 = folderRepository.findById(request.getParent()).get();
                folder.setParent(folder1);
            }
            Folder newFolder = folderRepository.save(folder);
            AddNotificationRequest addNotificationRequest = new AddNotificationRequest();
            addNotificationRequest.setContent(newFolder.getAuthor().getUserName() + " added new folder ");
            addNotificationRequest.setUserId(newFolder.getAuthor().getUserId());
            addNotificationRequest.setFolderId(newFolder.getFolderId());
            notificationService.addNotification(httpServletRequest, addNotificationRequest);
            return new Response(200, "Folder added successfully", folder);
        } else {
            return new Response(400, "Invalid project");
        }
    }

    @Override
    public Response addFolderByProjectForAdmin(HttpServletRequest httpServletRequest, AddFolderRequest request) {
        Folder folder = new Folder(request.getName(),
                request.getDescription(),
                request.getTags());
        folder.setCreationDate(new Date());
        folder.setModificationDate(new Date());
        folder.setProject(projectRepository.findById(retrieveProjectIdByAdmin(httpServletRequest)).orElse(null));
        folder.setAuthor(null);
        if (request.getParent() != null) {
            Folder folder1 = folderRepository.findById(request.getParent()).orElse(null);
            folder.setParent(folder1);
        }
        folderRepository.save(folder);
        return new Response(200, "Folder added successfully", folder);
    }

    @Override
    public Page<Object> retrieveArchivedRootFoldersAndDocumentsByProjectId(HttpServletRequest httpServletRequest, int page) {
        List<Folder> AllFolders = folderRepository.findAllByOrderByFolderIdDesc();
        List<Folder> archivedRootFolders = new ArrayList<>();
        for (Folder folder : AllFolders) {
            if (folder.getParent() == null && folder.getArchived() && folder.getProject() != null && folder.getProject().getProjectId() == retrieveProjectIdByAdmin(httpServletRequest)) {
                archivedRootFolders.add(folder);
            }
        }
        List<Document> AllDocuments = (List<Document>) documentRepository.findAll();
        List<Document> archivedRootDocuments = new ArrayList<>();
        for (Document document : AllDocuments) {
            if (document.getFolder() == null && document.getArchived() && document.getProject() != null && document.getProject().getProjectId() == retrieveProjectIdByAdmin(httpServletRequest)) {
                archivedRootDocuments.add(document);
            }
        }
        List<Object> documentsAndFolders = new ArrayList<>();
        documentsAndFolders.addAll(archivedRootFolders);
        documentsAndFolders.addAll(archivedRootDocuments);

        int pageSize = 5;
        int startIndex = page * pageSize;
        int endIndex = Math.min(startIndex + pageSize, documentsAndFolders.size());

        return new PageImpl<>(documentsAndFolders.subList(startIndex, endIndex), PageRequest.of(page, pageSize), documentsAndFolders.size());
    }

    @Override
    public Page<Object> retrieveActiveRootFoldersAndDocumentsByProjectId(HttpServletRequest httpServletRequest, int page) {
        List<Folder> AllFolders = folderRepository.findAllByOrderByFolderIdDesc();
        List<Folder> activeRootFolders = new ArrayList<>();
        for (Folder folder : AllFolders) {
            if (folder.getParent() == null && !folder.getArchived() && folder.getProject() != null && folder.getProject().getProjectId() == retrieveProjectIdByAdmin(httpServletRequest)) {
                activeRootFolders.add(folder);
            }
        }
        List<Document> AllDocuments = (List<Document>) documentRepository.findAll();
        List<Document> activeRootDocuments = new ArrayList<>();
        for (Document document : AllDocuments) {
            if (document.getFolder() == null && !document.getArchived() && document.getProject() != null && document.getProject().getProjectId() == retrieveProjectIdByAdmin(httpServletRequest)) {
                activeRootDocuments.add(document);
            }
        }
        List<Object> documentsAndFolders = new ArrayList<>();
        documentsAndFolders.addAll(activeRootFolders);
        documentsAndFolders.addAll(activeRootDocuments);

        int pageSize = 5;
        int startIndex = page * pageSize;
        int endIndex = Math.min(startIndex + pageSize, documentsAndFolders.size());

        return new PageImpl<>(documentsAndFolders.subList(startIndex, endIndex), PageRequest.of(page, pageSize), documentsAndFolders.size());
    }

    @Override
    public Page<Object> retrieveFolderByProjectId(HttpServletRequest httpServletRequest, Long folderId, int page) {
        Folder folder = folderRepository.findById(folderId).orElse(null);
        List<Folder> subFolders = new ArrayList<>();
        Set<Document> documents = new HashSet<>();

        if (folder != null && folder.getProject() != null && folder.getProject().getProjectId() == retrieveProjectIdByAdmin(httpServletRequest)) {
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
    public Page<Object> searchDocumentsAndFoldersByProjectId(HttpServletRequest httpServletRequest, String Sentences, int page) {
        String word = Sentences.trim();
        List<Document> documents = new ArrayList<>();
        List<Folder> folders = new ArrayList<>();
        for (Document document : documentService.retrieveAllActiveDocuments()) {
            if (((document.getTitle() != null && document.getTitle().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDescription() != null && document.getDescription().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getTags() != null && document.getTags().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentPDF() != null && document.getDocumentPDF().getDocumentTitle() != null && document.getDocumentPDF().getDocumentTitle().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentPDF() != null && document.getDocumentPDF().getContent() != null && document.getDocumentPDF().getContent().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentExcel() != null && document.getDocumentExcel().getDocumentTitle() != null && document.getDocumentExcel().getDocumentTitle().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentExcel() != null && document.getDocumentExcel().getContent() != null && document.getDocumentExcel().getContent().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentPPT() != null && document.getDocumentPPT().getDocumentTitle() != null && document.getDocumentPPT().getDocumentTitle().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentPPT() != null && document.getDocumentPPT().getContent() != null && document.getDocumentPPT().getContent().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentTxt() != null && document.getDocumentTxt().getDocumentTitle() != null && document.getDocumentTxt().getDocumentTitle().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentTxt() != null && document.getDocumentTxt().getContent() != null && document.getDocumentTxt().getContent().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentWord() != null && document.getDocumentWord().getDocumentTitle() != null && document.getDocumentWord().getDocumentTitle().toLowerCase().contains(word.toLowerCase())) ||
                    (document.getDocumentWord() != null && document.getDocumentWord().getContent() != null && document.getDocumentWord().getContent().toLowerCase().contains(word.toLowerCase()))) &&
                    document.getProject() != null && document.getProject().getProjectId() == retrieveProjectIdByAdmin(httpServletRequest)) {
                documents.add(document);
            }
        }

        for (Folder folder : folderService.retrieveAllActiveFolders()) {
            if ((folder.getName() != null && folder.getName().toLowerCase().contains(word.toLowerCase())) ||
                    (folder.getTags() != null && folder.getTags().toLowerCase().contains(word.toLowerCase())) ||
                    (folder.getDescription() != null && folder.getDescription().toLowerCase().contains(word.toLowerCase())) &&
                            folder.getProject() != null && folder.getProject().getProjectId() == retrieveProjectIdByAdmin(httpServletRequest)) {
                folders.add(folder);
            }
        }

        List<Object> documentsAndFolders = new ArrayList<>();
        documentsAndFolders.addAll(folders);
        documentsAndFolders.addAll(documents);

        int pageSize = 5;
        int startIndex = page * pageSize;
        int endIndex = Math.min(startIndex + pageSize, documentsAndFolders.size());

        return new PageImpl<>(documentsAndFolders.subList(startIndex, endIndex), PageRequest.of(page, pageSize), documentsAndFolders.size());
    }

    @Override
    public List<Folder> getValidMoveFoldersByProject(HttpServletRequest httpServletRequest, Long folderId) {
        Folder folderToMove = folderRepository.findById(folderId).orElse(null);

        if (folderToMove == null) {
            return Collections.emptyList();
        }

        List<Folder> allFolders = retrieveAllActiveFoldersByProjectForAdmin(httpServletRequest);
        List<Folder> validMoveFolders = new ArrayList<>();

        for (Folder candidateFolder : allFolders) {
            if (!folderService.isDescendantFolder(folderToMove, candidateFolder)) {
                validMoveFolders.add(candidateFolder);
                //string.add(candidateFolder.getName());
            }
        }
        return validMoveFolders;
    }

    @Override
    public Response updateFolderByProjectForAdmin(HttpServletRequest httpServletRequest, UpdateFolderRequest request, Long folderId) {
        Project project = projectRepository.findById(retrieveProjectIdByAdmin(httpServletRequest)).orElse(null);
        Folder folder = folderRepository.findById(folderId).orElse(null);
        if (folder != null) {
            if (folder.getProject() != null && project != null && (folder.getProject().getProjectId() == project.getProjectId())) {
                folder.setName(request.getName());
                folder.setDescription(request.getDescription());
                folder.setTags(request.getTags());
                if (request.getParent() != null) {
                    Folder parent = folderRepository.findById(request.getParent()).orElse(null);
                    if(parent != null){
                        folder.setParent(parent);
                    }
                    else{
                        return new Response(404, "Parent folder not exist ");
                    }
                }
                if (request.getParent() == null) {
                    folder.setParent(null);
                }
                folder.setModificationDate(new Date());
                folderRepository.save(folder);
                return new Response(200, "Folder updated successfully", folder);
            } else {
                return new Response(404, "You are not authorized to update this folder.");
            }
        }
        return new Response(404, "Folder not exist");

    }

    @Override
    public Response editFolderByProject(HttpServletRequest httpServletRequest, Long projectId, Long folderId, UpdateFolderRequest request) {
        if (retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Folder folder = folderRepository.findById(folderId).orElse(null);
            if (folder != null && folder.getProject() != null && folder.getProject().getProjectId() == projectId) {
                folder.setName(request.getName());
                folder.setDescription(request.getDescription());
                folder.setTags(request.getTags());
                if (request.getParent() != null) {
                    folder.setParent(folderRepository.findById(request.getParent()).get());
                }
                folder.setModificationDate(new Date());
                Folder newFolder = folderRepository.save(folder);
                AddNotificationRequest addNotificationRequest = new AddNotificationRequest();
                addNotificationRequest.setContent(newFolder.getAuthor().getUserName() + " updated the folder ");
                addNotificationRequest.setUserId(newFolder.getAuthor().getUserId());
                addNotificationRequest.setFolderId(newFolder.getFolderId());
                notificationService.addNotification(httpServletRequest, addNotificationRequest);
                return new Response(200, "Folder updated successfully", folder);
            }
            return new Response(404, "Folder not exist");

        } else {
            return new Response(400, "Invalid project");
        }
    }

    @Override
    public Response archiveFolderByProject(HttpServletRequest httpServletRequest, Long projectId, long folderId) {
        if (retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Folder folder = folderRepository.findById(folderId).orElse(null);
            if (folder != null && folder.getProject() != null && folder.getProject().getProjectId() == projectId) {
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
                Folder newFolder = folderRepository.save(folder);
                AddNotificationRequest addNotificationRequest = new AddNotificationRequest();
                addNotificationRequest.setContent(newFolder.getAuthor().getUserName() + " archived the folder ");
                addNotificationRequest.setUserId(newFolder.getAuthor().getUserId());
                addNotificationRequest.setFolderId(newFolder.getFolderId());
                notificationService.addNotification(httpServletRequest, addNotificationRequest);
                return new Response(200, "Folder archived successfully", folder);
            }
            return new Response(404, "Folder not exist");
        } else {
            return new Response(400, "Invalid project");
        }
    }

    @Override
    public Response unarchiveFolderByProject(HttpServletRequest httpServletRequest, Long projectId, long folderId) {
        if (retrieveProjectByUser(httpServletRequest).getProjectId() == projectId) {
            Folder folder = folderRepository.findById(folderId).orElse(null);
            if (folder != null && folder.getProject() != null && folder.getProject().getProjectId() == projectId) {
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
                Folder newFolder = folderRepository.save(folder);
                AddNotificationRequest addNotificationRequest = new AddNotificationRequest();
                addNotificationRequest.setContent(newFolder.getAuthor().getUserName() + " unarchived the folder ");
                addNotificationRequest.setUserId(newFolder.getAuthor().getUserId());
                addNotificationRequest.setFolderId(newFolder.getFolderId());
                notificationService.addNotification(httpServletRequest, addNotificationRequest);
                return new Response(200, "Folder unarchived successfully", folder);
            }
            return new Response(404, "Folder not exist");
        } else {
            return new Response(400, "Invalid project");
        }
    }

    @Override
    public Response retrieveDocumentStatByProject(HttpServletRequest httpServletRequest, Long projectId) {
        Project project = projectRepository.findById(retrieveProjectIdByAdmin(httpServletRequest)).orElse(null);
        if (project != null && (project.getProjectId() == projectId)) {
            DocumentStat documentStat = new DocumentStat();
            documentStat.setNumberDocument(documentRepository.getNumberDocumentByProject(projectId));
            documentStat.setNumberImageDocument(documentRepository.getNumberDocumentByProjectAndImageType(projectId));
            documentStat.setNumberTextDocument(documentRepository.getNumberDocumentByProjectAndTextType(projectId));
            documentStat.setNumberPDFDocument(documentRepository.getNumberDocumentByProjectAndPDFType(projectId));
            documentStat.setNumberWordDocument(documentRepository.getNumberDocumentByProjectAndWordType(projectId));
            documentStat.setNumberExcelDocument(documentRepository.getNumberDocumentByProjectAndExcelType(projectId));
            documentStat.setNumberPowerPointDocument(documentRepository.getNumberDocumentByProjectAndPowerPointType(projectId));
            documentStat.setNumberVideoDocument(documentRepository.getNumberDocumentByProjectAndVideoType(projectId));
            documentStat.setNumberFolder(folderRepository.getNumberFolderByProject(projectId));
            return new Response(200, "Document Stat retrieved Successfully", documentStat);
        } else {
            return new Response(400, "Invalid project");
        }
    }

    @Override
    public int retrieveUserStatByProject(HttpServletRequest httpServletRequest) {
        long projectId = retrieveProjectIdByAdmin(httpServletRequest);
        List<User> users = (List<User>) userRepository.findAll();
        List<User> userApisByProject = new ArrayList<>();

        for (User user : users) {
            if (userService.isUserApiWithMatchingRoleAndProject(user, projectId)) {
                userApisByProject.add(user);
            }
        }
        System.out.println(userApisByProject.size());
        return userApisByProject.size();
    }


    @Override
    public Response findLast5DocumentsByProjectIdOrderByDocumentIdDesc(HttpServletRequest httpServletRequest) {
        Project project = projectRepository.findById(retrieveProjectIdByAdmin(httpServletRequest)).orElse(null);
        if (project != null) {
            Pageable pageable = PageRequest.of(0, 5);
            return new Response(200, "Document Stat retrieved Successfully", documentRepository.findDocumentByProjectIdOrderByDocumentIdDesc(project.getProjectId(), pageable));
        } else {
            return new Response(400, "Invalid project");
        }
    }

    @Override
    public Response findLast5Documents() {
        Pageable pageable = PageRequest.of(0, 5);
        List<Document> documents = documentRepository.findLast5Document(pageable);
        if (!documents.isEmpty()) {
            return new Response(200, "Document retrieved Successfully", documents);
        } else {
            return new Response(400, "no documents found.", null);
        }
    }

    @Override
    public Response getDocumentStat() {
        List<Object[]> results = documentRepository.getDocumentCountByFormat();
        StatsAggregator statsAggregator = new StatsAggregator();
        List<String> formats = new ArrayList<>();
        List<Long> counts = new ArrayList<>();
        for (Object[] result : results) {
            String format = result[0].toString();
            formats.add(format);
            Long count = (Long) result[1];
            counts.add(count);

        }
        statsAggregator.setFormatsCounts(counts);
        statsAggregator.setFormats(formats);
        statsAggregator.setDocuments(documentRepository.getNumberDocument());
        statsAggregator.setFolders(folderRepository.getNumberFolder());
        statsAggregator.setUsers(userRepository.findNumberAdmin());
        return new Response(200, "Document Stat retrieved Successfully", statsAggregator);
    }

    @Override
    public Response retrieveNumberOfProject() {
        return new Response(200, "Projects Number retrieved Successfully", projectRepository.getNumberProjects());
    }

    @Override
    public Response retrieveProjectNameByAdmin(HttpServletRequest httpServletRequest) {
        Project project = projectRepository.findById(retrieveProjectIdByAdmin(httpServletRequest)).orElse(null);
        if (project != null) {
            return new Response(200, "Project Name retrieved Successfully", project.getName());
        } else {
            return new Response(404, "Admin don't have a project");
        }
    }

    @Override
    public Response retrieveNumberDocumentsByProject() {
        try {
            /*List<Object> NumberDocumentByProject = projectRepository.getNumberDocumentByProject();;*/
            List<String> projectsName = new ArrayList<>();
            List<Long> numberDocument = new ArrayList<>();
            NumberDocumentByProject numberDocumentByProject = new NumberDocumentByProject();
            for (Map<String, Object> project : projectRepository.getNumberDocumentByProject()) {

                projectsName.add((String) project.get("name"));
                numberDocument.add((Long) project.get("documents"));
            }
            //List numberDocumentByProject = new ArrayList<>();
            numberDocumentByProject.setProjectName(projectsName);
            numberDocumentByProject.setNumberDocuments(numberDocument);

            return new Response(200, "Number Documents By Project retrieved Successfully", numberDocumentByProject);
        } catch (Exception e) {
            return new Response(500, "Internal Server Error");
        }
    }

    @Override
    public Response editProject(Long projectId, String name) {
        Project project = projectRepository.findById(projectId).orElse(null);
        if (project != null) {
            project.setName(name);
            project.setModificationDate(new Date());
            projectRepository.save(project);
            return new Response(200, "Project updated successfully");
        }
        return new Response(404, "Project not found");
    }

    @Override
    public Response editProjectAdmin(long projectId, long userId) {
        Admin admin = (Admin) userRepository.findById(userId).orElse(null);
        if (admin != null) {
            if (admin.getProject() != null) {
                return new Response(400, "Admin already have a project !");
            } else {
                Project project = projectRepository.findById(projectId).orElse(null);
                if (project != null) {
                    if (project.getAdmin() != null) {
                        Admin oldAdmin = (Admin) userRepository.findById(project.getAdmin().getUserId()).orElse(null);
                        if (oldAdmin != null) {
                            oldAdmin.setProject(null);
                            userRepository.save(oldAdmin);
                        }
                    }
                    admin.setProject(project);
                    userRepository.save(admin);
                    project.setModificationDate(new Date());
                    projectRepository.save(project);
                    return new Response(200, "Administrator successfully assigned to the project.");
                } else {
                    return new Response(400, "Please select a project !");
                }
            }
        } else {
            return new Response(400, "Please select an admin !");
        }

    }

    @Override
    public Response deleteProject(Long projectId) {
        Project project = projectRepository.findById(projectId).orElse(null);
        if (project != null) {
            projectRepository.deleteById(projectId);
            return new Response(200, "Project deleted successfully");
        }
        return new Response(404, "Project not exist");


    }

    @Override
    public Page<Project> searchProject(int page, String searchWord) {
        return projectRepository.searchProjectByProjectName(searchWord.trim(), PageRequest.of(page, SIZE));
    }

    @Override
    public Response restoreDocumentVersionByProjectForAdmin(HttpServletRequest httpServletRequest, Long versionId, Long documentId) {
        Project project = projectRepository.findById(retrieveProjectIdByAdmin(httpServletRequest)).orElse(null);
        if (project != null) {

            Document document = documentRepository.findById(documentId).orElse(null);
            if (document != null) {
                DocumentVersion documentVersion = documentVersionRepository.findById(versionId).orElse(null);
                if (documentVersion != null) {
                    DocumentVersion currentVersion = new DocumentVersion();
                    currentVersion.setDocument(document);
                    currentVersion.setVersion(document.getVersion());
                    if (document.getModificationDate() != null) {
                        currentVersion.setLastModification(document.getModificationDate());
                    } else {
                        currentVersion.setLastModification(document.getCreationDate());
                    }
                    currentVersion.setFileName(document.getFileName());
                    currentVersion.setDocumentName(document.getTitle());
                    currentVersion.setSize(document.getSize());
                    documentVersionRepository.save(currentVersion);

                    document.setTitle(documentVersion.getDocumentName());
                    document.setVersion(documentVersion.getVersion());
                    document.setFileName(documentVersion.getFileName());
                    document.setModificationDate(documentVersion.getLastModification());
                    document.setSize(documentVersion.getSize());
                    documentRepository.save(document);
                    documentVersionRepository.deleteById(documentVersion.getVersionId());
                    return new Response(200, "Document version restored successfully");
                } else {
                    return new Response(404, "Document version not exist");
                }
            } else {
                return new Response(404, "Document not exist");
            }
        } else {
            return new Response(400, "Invalid project");
        }

    }

    @Override
    public Page<Document> getFilteredDocumentsByProjectForUserApi(HttpServletRequest httpServletRequest, Long projectId, int sortCriteria, Pageable pageable) {
       return documentRepository.findAllWithSortingAndProjectId(projectId, sortCriteria, pageable);
    }


}
