package com.dtp.documentManagement.services;

import net.coobird.thumbnailator.Thumbnails;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xslf.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFPictureData;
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
import com.dtp.documentManagement.dto.DocumentStatsByYear;
import com.dtp.documentManagement.dto.Response;
import com.dtp.documentManagement.dto.ResponseSearch;
import com.dtp.documentManagement.dto.UpdateDocumentRequest;
import com.dtp.documentManagement.entities.*;
import com.dtp.documentManagement.repositories.*;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.*;

@Service
public class DocumentServiceImpl implements DocumentService {

    @Autowired
    DocumentRepository documentRepository;

    @Autowired
    DocumentPDFRepository documentPDFRepository;

    @Autowired
    DocumentWordRepository documentWordRepository;

    @Autowired
    DocumentVersionRepository documentVersionRepository;

    @Autowired
    DocumentTxtRepository documentTxtRepository;

    @Autowired
    DocumentPPTRepository documentPPTRepository;

    @Autowired
    DocumentExcelRepository documentExcelRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    FolderRepository folderRepository;

    @Autowired
    ProjectRepository projectRepository;

    @Autowired
    ProjectService projectService;

    @Autowired
    FolderService folderService;

    @Autowired
    NotificationService notificationService;

    @Autowired
    JwtUtils jwtUtils;

    private static final String UPLOADED_FOLDER = "uploads/";


    @Override
    public List<Document> retrieveAllDocuments() {

        return (List<Document>) documentRepository.findAll();
    }

    @Override
    public List<Document> retrieveArchivedRootDocuments() {
        List<Document> AllDocuments = retrieveAllDocuments();
        List<Document> archivedRootDocuments = new ArrayList<>();
        for (Document document : AllDocuments) {
            if (document.getFolder() == null && document.getArchived()) {
                archivedRootDocuments.add(document);
            }
        }
        return archivedRootDocuments;
    }

    @Override
    public List<Document> retrieveAllArchivedDocuments() {
        List<Document> AllDocuments = retrieveAllDocuments();
        List<Document> archivedDocuments = new ArrayList<>();
        for (Document document : AllDocuments) {
            if (document.getArchived()) {
                archivedDocuments.add(document);
            }
        }
        return archivedDocuments;
    }

    @Override
    public List<Document> retrieveActiveRootDocuments() {
        List<Document> AllDocuments = retrieveAllDocuments();
        List<Document> activeRootDocuments = new ArrayList<>();
        for (Document document : AllDocuments) {
            if (document.getFolder() == null && !document.getArchived()) {
                activeRootDocuments.add(document);
            }
        }
        return activeRootDocuments;
    }

    @Override
    public List<Document> retrieveAllActiveDocuments() {
        List<Document> AllDocuments = retrieveAllDocuments();
        List<Document> activeDocuments = new ArrayList<>();
        for (Document document : AllDocuments) {
            if (!document.getArchived()) {
                activeDocuments.add(document);
            }
        }
        return activeDocuments;
    }


    @Override
    public Response retrieveDocument(Long documentId) {
        Document document = documentRepository.findById(documentId).orElse(null);
        if (document != null) {
            return new Response(200, "Document retrieved", document);
        }
        return new Response(404, "Document not exist");
    }

    /*@Override
    public ResponseSearch searchDocumentsAndFolders(String Sentences) {
        String word = Sentences.trim();
        List<Document> documents = new ArrayList<>();
        List<Folder> folders = new ArrayList<>();
            for(Document document : this.retrieveAllActiveDocuments() ){
                if((document.getTitle()!= null && document.getTitle().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDescription()!= null && document.getDescription().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getTags()!= null && document.getTags().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDocumentPDF()!= null && document.getDocumentPDF().getDocumentTitle()!=null && document.getDocumentPDF().getDocumentTitle().toLowerCase().contains(word.toLowerCase()) ) ||
                        (document.getDocumentPDF()!= null && document.getDocumentPDF().getContent()!=null && document.getDocumentPDF().getContent().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDocumentExcel()!= null && document.getDocumentExcel().getDocumentTitle()!=null && document.getDocumentExcel().getDocumentTitle().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDocumentExcel()!= null && document.getDocumentExcel().getContent()!=null && document.getDocumentExcel().getContent().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDocumentPPT()!= null && document.getDocumentPPT().getDocumentTitle()!=null && document.getDocumentPPT().getDocumentTitle().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDocumentPPT()!= null && document.getDocumentPPT().getContent()!=null && document.getDocumentPPT().getContent().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDocumentTxt()!= null && document.getDocumentTxt().getDocumentTitle()!=null && document.getDocumentTxt().getDocumentTitle().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDocumentTxt()!= null && document.getDocumentTxt().getContent()!=null && document.getDocumentTxt().getContent().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDocumentWord()!= null && document.getDocumentWord().getDocumentTitle()!=null && document.getDocumentWord().getDocumentTitle().toLowerCase().contains(word.toLowerCase())) ||
                        (document.getDocumentWord()!= null && document.getDocumentWord().getContent()!=null && document.getDocumentWord().getContent().toLowerCase().contains(word.toLowerCase())))
                {
                    documents.add(document);
                }
            }
            for(Folder folder : folderService.retrieveAllActiveFolders() ){
                if((folder.getName() != null && folder.getName().toLowerCase().contains(word.toLowerCase())) ||
                        (folder.getTags() != null && folder.getTags().toLowerCase().contains(word.toLowerCase())) ||
                        (folder.getDescription() != null && folder.getDescription().toLowerCase().contains(word.toLowerCase())))
                {
                    folders.add(folder);
                }
            }

        if(folders.isEmpty() && documents.isEmpty()){
            return new ResponseSearch(404, "No documents and folders found");
        }
        return new ResponseSearch(200, "Search",folders,documents);

    }*/
    @Override
    public Page<Object> searchDocumentsAndFolders(String Sentences, int page) {
        String word = Sentences.trim();
        List<Document> documents = new ArrayList<>();
        List<Folder> folders = new ArrayList<>();
        for (Document document : this.retrieveAllActiveDocuments()) {
            if ((document.getTitle() != null && document.getTitle().toLowerCase().contains(word.toLowerCase())) ||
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
                    (document.getDocumentWord() != null && document.getDocumentWord().getContent() != null && document.getDocumentWord().getContent().toLowerCase().contains(word.toLowerCase()))) {
                documents.add(document);
            }
        }
        for (Folder folder : folderService.retrieveAllActiveFolders()) {
            if ((folder.getName() != null && folder.getName().toLowerCase().contains(word.toLowerCase())) ||
                    (folder.getTags() != null && folder.getTags().toLowerCase().contains(word.toLowerCase())) ||
                    (folder.getDescription() != null && folder.getDescription().toLowerCase().contains(word.toLowerCase()))) {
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
    public ResponseSearch searchDocumentsAndFoldersInFolder(String folderId, String Sentences) {
        String word = Sentences.trim();
        List<Document> documents = new ArrayList<>();
        List<Folder> folders = new ArrayList<>();

        if (!folderId.equals("null")) {
            Folder currentFolder = (Folder) folderService.retrieveFolder(Long.parseLong(folderId)).getBody();
            for (Document document : currentFolder.getDocuments()) {
                if ((document.getTitle() != null && document.getTitle().toLowerCase().contains(word.toLowerCase())) ||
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
                        (document.getDocumentWord() != null && document.getDocumentWord().getContent() != null && document.getDocumentWord().getContent().toLowerCase().contains(word.toLowerCase()))) {
                    documents.add(document);
                }
            }
            for (Folder folder : currentFolder.getSubFolders()) {
                if ((folder.getName() != null && folder.getName().toLowerCase().contains(word.toLowerCase())) ||
                        (folder.getTags() != null && folder.getTags().toLowerCase().contains(word.toLowerCase())) ||
                        (folder.getDescription() != null && folder.getDescription().toLowerCase().contains(word.toLowerCase()))) {
                    folders.add(folder);
                }
            }


        } else {
            for (Document document : retrieveActiveRootDocuments()) {
                if ((document.getTitle() != null && document.getTitle().toLowerCase().contains(word.toLowerCase())) ||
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
                        (document.getDocumentWord() != null && document.getDocumentWord().getContent() != null && document.getDocumentWord().getContent().toLowerCase().contains(word.toLowerCase()))) {
                    documents.add(document);
                }
            }
            for (Folder folder : folderService.retrieveAllActiveFolders()) {
                if ((folder.getName() != null && folder.getName().toLowerCase().contains(word.toLowerCase())) ||
                        (folder.getTags() != null && folder.getTags().toLowerCase().contains(word.toLowerCase())) ||
                        (folder.getDescription() != null && folder.getDescription().toLowerCase().contains(word.toLowerCase()))) {
                    folders.add(folder);
                }
            }

        }
        if (folders.isEmpty() && documents.isEmpty()) {
            return new ResponseSearch(404, "No documents and folders found");
        }
        return new ResponseSearch(200, "Search", folders, documents);
    }

    @Override
    public Page<Object> searchArchivedDocumentsAndFolders(String sentences, int page) {
        String word = sentences.trim();
        List<Document> documents = documentRepository.searchArchivedDocuments(word);
        List<Folder> folders = folderRepository.searchArchivedFolders(word);

        List<Object> documentsAndFolders = new ArrayList<>();
        documentsAndFolders.addAll(folders);
        documentsAndFolders.addAll(documents);

        int pageSize = 5;
        int startIndex = page * pageSize;
        int endIndex = Math.min(startIndex + pageSize, documentsAndFolders.size());

        return new PageImpl<>(documentsAndFolders.subList(startIndex, endIndex), PageRequest.of(page, pageSize), documentsAndFolders.size());

    }

    public Page<Object> searchArchivedDocumentsAndFoldersByProject(HttpServletRequest httpServletRequest, String sentences, int page) {
        Long projectId = projectService.retrieveProjectIdByAdmin(httpServletRequest);
        String word = sentences.trim();
        List<Document> documents = documentRepository.searchArchivedDocumentsByProject(projectId, word);
        List<Folder> folders = folderRepository.searchArchivedFoldersByProject(projectId, word);

        List<Object> documentsAndFolders = new ArrayList<>();
        documentsAndFolders.addAll(folders);
        documentsAndFolders.addAll(documents);

        int pageSize = 5;
        int startIndex = page * pageSize;
        int endIndex = Math.min(startIndex + pageSize, documentsAndFolders.size());

        return new PageImpl<>(documentsAndFolders.subList(startIndex, endIndex), PageRequest.of(page, pageSize), documentsAndFolders.size());

    }

    @Override
    public Response addDocuments(List<MultipartFile> multipartFiles, Long folderId, Long authorId) {
        if (!multipartFiles.isEmpty()) {
            for (MultipartFile file : multipartFiles) {
                Document document = new Document();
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
                    if (authorId != null) {
                        User user = userRepository.findById(authorId).orElse(null);
                        document.setAuthor(user);
                    }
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
                        extractDataFromPDFFile(fileUrl, randomUUID.toString(), newDocument);
                    }
                    if (newDocument.getFormat() == FormatDocument.Word) {
                        extractDataFromWordFile(fileUrl, randomUUID.toString(), newDocument);
                    }
                    if (newDocument.getFormat() == FormatDocument.Text) {
                        extractDataFromTextFile(fileUrl, newDocument);
                    }
                    if (newDocument.getFormat() == FormatDocument.PowerPoint) {
                        extractDataFromPPTFile(fileUrl, randomUUID.toString(), newDocument);
                    }
                    if (newDocument.getFormat() == FormatDocument.Excel) {
                        //extractDataFromExcelFile(fileUrl,newDocument);
                    }
                    /*AddNotificationRequest addNotificationRequest = new AddNotificationRequest();
                    addNotificationRequest.setContent(newDocument.getAuthor().getFirstName() + " " +newDocument.getAuthor().getLastName() + " added a new document "+ newDocument.getFormat() + " '"+ newDocument.getTitle()+ "'") ;
                    addNotificationRequest.setUserId(newDocument.getAuthor().getUserId());
                    addNotificationRequest.setDocumentId(newDocument.getDocumentId());
                    notificationService.addNotification(addNotificationRequest);*/

                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

            }


            return new Response(200, "documents added successfully");
        }

        return new Response(404, "document not exist");
    }

    @Override
    public Response updateDocument(UpdateDocumentRequest request, MultipartFile file, Long documentId) {
        Document document = documentRepository.findById(documentId).orElse(null);
        if (document != null) {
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

                        newVersion.setDocumentName(addNumberToFileTitle(document.getTitle(), (document.getVersion() + 1)));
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
                        if (request.getFolder() == null) {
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
                if (request.getFolder() == null) {
                    document.setFolder(null);
                }
                document.setModificationDate(new Date());
                documentRepository.save(document);
                return new Response(200, "Document updated successfully", document);
            }
        }
        return new Response(404, "Document not exist");
    }

    @Override
    public ResponseEntity<byte[]> retrieveFile(String fileName) throws IOException {
        //Document document = documentRepository.findByFileName(fileName);
        File file = new File(UPLOADED_FOLDER + fileName);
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

    @Override
    public ResponseEntity<byte[]> retrieveExtractedImages(String fileName) throws IOException {
        File file = new File(UPLOADED_FOLDER + fileName);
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

    /*@Override
    public Response updateDocument(UpdateDocumentRequest request, Long documentId) {
        Document document = documentRepository.findById(documentId).orElse(null);
        if(document != null)
        {
           document.setTitle(request.getTitle());
           document.setDescription(request.getDescription());
           document.setTags(request.getTags());
           if(request.getFolder() != null){
              document.setFolder(folderRepository.findById(request.getFolder()).get());
           }
           document.setModificationDate(new Date());
           documentRepository.save(document);
            return new Response(200,"Document updated successfully",document);
        }
        return new Response(404,"Document not exist");
    }*/

    @Override
    public Response archiveDocument(Long documentId) {
        Document document = documentRepository.findById(documentId).orElse(null);
        if (document != null) {
            document.setArchived(true);
            document.setModificationDate(new Date());
            document.setFolder(null);
            documentRepository.save(document);
            return new Response(200, "Document archived successfully", document);
        }
        return new Response(404, "Document not exist");
    }

    @Override
    public Response unarchiveDocument(Long documentId) {
        Document document = documentRepository.findById(documentId).orElse(null);
        if (document != null) {
            document.setArchived(false);
            document.setModificationDate(new Date());
            documentRepository.save(document);
            return new Response(200, "Document unarchived successfully", document);
        }
        return new Response(404, "Document not exist");
    }

    @Override
    public Response deleteDocument(Long documentId) {
        Document document = documentRepository.findById(documentId).orElse(null);
        Path uploadPath = Paths.get(UPLOADED_FOLDER).toAbsolutePath().normalize();
        if (document != null) {
            final String fileUrl = uploadPath + "/" + document.getFileName();
            File file = new File(fileUrl);
            String path = file.getAbsolutePath();
            file.delete();
            try {
                Files.deleteIfExists(Paths.get(path));
            } catch (IOException e) {
                return new Response(404, "Document not exist");
            }
            documentRepository.deleteById(documentId);
            return new Response(200, "Document deleted successfully");
        }
        return new Response(404, "Document not exist");
    }

    @Override
    public void extractDataFromPDFFile(String filePath, String randomUUID, Document newDocument) {
        try {
            DocumentPDF documentPDF = new DocumentPDF();
            File file = new File(filePath);
            PDDocument document = PDDocument.load(file);

            String title = document.getDocumentInformation().getTitle();
            documentPDF.setDocumentTitle(title);
            //System.out.println("Titre : " + title);

            PDFTextStripper pdfStripper = new PDFTextStripper();
            String text = pdfStripper.getText(document);
            //System.out.println("Content : \n" + text);
            documentPDF.setContent(text);

            Map<String, Integer> wordCount = new HashMap<>();
            String[] words = text.split("\\s+");
            for (String word : words) {
                if (word.length() >= 5) {
                    Integer count = wordCount.getOrDefault(word, 0);
                    wordCount.put(word, count + 1);
                }
            }

            List<Map.Entry<String, Integer>> sortedWordCount = new ArrayList<>(wordCount.entrySet());
            Collections.sort(sortedWordCount, new Comparator<Map.Entry<String, Integer>>() {
                public int compare(Map.Entry<String, Integer> a, Map.Entry<String, Integer> b) {
                    return b.getValue().compareTo(a.getValue());
                }
            });

            //System.out.println("***********Top 10 words ************** :");
            //Top 10 most repeated words
            List<String> mostFrequentWords = new ArrayList<>();
            int count = 0;
            for (Map.Entry<String, Integer> entry : sortedWordCount) {
                if (count >= 10) {
                    break;
                }
                //System.out.println(entry.getKey() + " => " + entry.getValue());
                mostFrequentWords.add(entry.getKey());
                count++;
            }
            documentPDF.setMostFrequentWords(mostFrequentWords);
            List<String> images = new ArrayList<>();
            int pageNumber = 0;
            for (PDPage page : document.getPages()) {
                PDResources resources = page.getResources();
                Iterable<COSName> objectNames = resources.getXObjectNames();

                for (COSName objectName : objectNames) {
                    if (resources.isImageXObject(objectName)) {
                        PDImageXObject image = (PDImageXObject) resources.getXObject(objectName);
                        int sizeInBytes = image.getStream().toByteArray().length;
                        if (sizeInBytes >= 512000) {
                            BufferedImage bufferedImage = image.getImage();
                            File imageFile = new File(UPLOADED_FOLDER + randomUUID + "_" + "image_" + pageNumber + "_" + objectName.getName() + ".png");
                            ImageIO.write(bufferedImage, "png", imageFile);
                            String imageName = randomUUID + "_" + "image_" + pageNumber + "_" + objectName.getName() + ".png";
                            images.add(imageName);
                        }
                    }
                }
                pageNumber++;
            }
            documentPDF.setImages(images);
            DocumentPDF newdocumentPDF = documentPDFRepository.save(documentPDF);
            newDocument.setDocumentPDF(newdocumentPDF);
            documentRepository.save(newDocument);

            document.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void extractDataFromWordFile(String filePath, String randomUUID, Document newDocument) {
        DocumentWord documentWord = new DocumentWord();
        try (FileInputStream fis = new FileInputStream(new File(filePath))) {
            XWPFDocument document = new XWPFDocument(fis);
            List<XWPFParagraph> paragraphs = document.getParagraphs();
            StringBuilder text = new StringBuilder();
            for (XWPFParagraph para : paragraphs) {
                text.append(para.getText()).append("\n");
            }
            //System.out.println("Content : \n" + text.toString());
            String content = text.toString();
            documentWord.setContent(content);

            Map<String, Integer> wordCount = new HashMap<>();
            String[] words = content.split("\\s+");
            for (String word : words) {
                if (word.length() >= 5) {
                    Integer count = wordCount.getOrDefault(word, 0);
                    wordCount.put(word, count + 1);
                }
            }

            List<Map.Entry<String, Integer>> sortedWordCount = new ArrayList<>(wordCount.entrySet());
            Collections.sort(sortedWordCount, new Comparator<Map.Entry<String, Integer>>() {
                public int compare(Map.Entry<String, Integer> a, Map.Entry<String, Integer> b) {
                    return b.getValue().compareTo(a.getValue());
                }
            });

            //System.out.println("***********Top 10************** :");
            List<String> mostFrequentWords = new ArrayList<>();
            int count = 0;
            for (Map.Entry<String, Integer> entry : sortedWordCount) {
                if (count >= 10) {
                    break;
                }
                //System.out.println(entry.getKey() + " => " + entry.getValue());
                mostFrequentWords.add(entry.getKey());
                count++;
            }
            documentWord.setMostFrequentWords(mostFrequentWords);
            //System.out.println("*********** Extract images ************** :");
            //Extract images
            List<String> images = new ArrayList<>();
            List<XWPFPictureData> pictures = document.getAllPictures();
            for (XWPFPictureData picture : pictures) {
                byte[] data = picture.getData();
                String filename = picture.getFileName();
                try (OutputStream outputStream = new FileOutputStream(new File(UPLOADED_FOLDER + randomUUID + '_' + filename))) {
                    outputStream.write(data);
                    String imageName = randomUUID + '_' + filename;
                    images.add(imageName);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            documentWord.setImages(images);
            DocumentWord newDocumentWord = documentWordRepository.save(documentWord);
            newDocument.setDocumentWord(newDocumentWord);
            documentRepository.save(newDocument);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void extractDataFromTextFile(String filePath, Document newDocument) {
        DocumentTxt documentTxt = new DocumentTxt();
        String line;
        StringBuilder contentBuilder = new StringBuilder();

        try {
            File file = new File(filePath);
            BufferedReader bufferedReader = new BufferedReader(new FileReader(file));

            while ((line = bufferedReader.readLine()) != null) {
                contentBuilder.append(line).append("\n");
            }

            bufferedReader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        String content = contentBuilder.toString();
        //System.out.println(content);
        documentTxt.setContent(content);

        Map<String, Integer> wordCount = new HashMap<>();
        String[] words = content.split("\\s+");
        for (String word : words) {
            if (word.length() >= 5) {
                Integer count = wordCount.getOrDefault(word, 0);
                wordCount.put(word, count + 1);
            }
        }

        List<Map.Entry<String, Integer>> sortedWordCount = new ArrayList<>(wordCount.entrySet());
        Collections.sort(sortedWordCount, new Comparator<Map.Entry<String, Integer>>() {
            public int compare(Map.Entry<String, Integer> a, Map.Entry<String, Integer> b) {
                return b.getValue().compareTo(a.getValue());
            }
        });

        //System.out.println("***********Top 10************** :");
        List<String> mostFrequentWords = new ArrayList<>();
        int count = 0;
        for (Map.Entry<String, Integer> entry : sortedWordCount) {
            if (count >= 10) {
                break;
            }
            //System.out.println(entry.getKey() + " => " + entry.getValue());
            mostFrequentWords.add(entry.getKey());
            count++;

        }
        documentTxt.setMostFrequentWords(mostFrequentWords);
        DocumentTxt newDocumentTxt = documentTxtRepository.save(documentTxt);
        newDocument.setDocumentTxt(newDocumentTxt);
        documentRepository.save(newDocument);
    }

    @Override
    public void extractDataFromPPTFile(String filePath, String randomUUID, Document newDocument) {
        DocumentPPT documentPPT = new DocumentPPT();
        try (FileInputStream fis = new FileInputStream(new File(filePath))) {
            XMLSlideShow ppt = new XMLSlideShow(fis);
            StringBuilder text = new StringBuilder();
            List<XSLFPictureData> images = new ArrayList<>();
            for (XSLFSlide slide : ppt.getSlides()) {
                for (XSLFShape shape : slide.getShapes()) {
                    if (shape instanceof XSLFTextShape) {
                        XSLFTextShape txtShape = (XSLFTextShape) shape;
                        text.append(txtShape.getText()).append("\n");
                    } else if (shape instanceof XSLFPictureShape) {
                        XSLFPictureShape pictureShape = (XSLFPictureShape) shape;
                        XSLFPictureData data = pictureShape.getPictureData();
                        images.add(data);
                    }
                }
            }
            String content = text.toString();
            documentPPT.setContent(content);
            ///////////////////////////////////////////////////////////////////////////////
            // Upload les images
            List<String> imagesPath = new ArrayList<>();
            for (XSLFPictureData picture : images) {
                String filename = picture.getFileName();
                byte[] data = picture.getData();
                int sizeInBytes = data.length;
                if (sizeInBytes >= 256000) {
                    try (OutputStream outputStream = new FileOutputStream(new File(UPLOADED_FOLDER + randomUUID + '_' + filename))) {
                        outputStream.write(data);
                        String imageName = randomUUID + '_' + filename;
                        imagesPath.add(imageName);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
            documentPPT.setImages(imagesPath);

            Map<String, Integer> wordCount = new HashMap<>();
            String[] words = content.split("\\s+");
            for (String word : words) {
                if (word.length() >= 5) {
                    Integer count = wordCount.getOrDefault(word, 0);
                    wordCount.put(word, count + 1);
                }
            }

            List<Map.Entry<String, Integer>> sortedWordCount = new ArrayList<>(wordCount.entrySet());
            Collections.sort(sortedWordCount, new Comparator<Map.Entry<String, Integer>>() {
                public int compare(Map.Entry<String, Integer> a, Map.Entry<String, Integer> b) {
                    return b.getValue().compareTo(a.getValue());
                }
            });

            //System.out.println("***********Top 10************** :");
            List<String> mostFrequentWords = new ArrayList<>();
            int count = 0;
            for (Map.Entry<String, Integer> entry : sortedWordCount) {
                if (count >= 10) {
                    break;
                }
                //System.out.println(entry.getKey() + " => " + entry.getValue());
                mostFrequentWords.add(entry.getKey());
                count++;
            }
            documentPPT.setMostFrequentWords(mostFrequentWords);


            DocumentPPT newDocumentPPT = documentPPTRepository.save(documentPPT);
            newDocument.setDocumentPPT(newDocumentPPT);
            documentRepository.save(newDocument);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void extractDataFromExcelFile(String filePath, Document newDocument) {
        DocumentExcel documentExcel = new DocumentExcel();
        try {
            FileInputStream fileInputStream = new FileInputStream(new File(filePath));
            Workbook workbook = new XSSFWorkbook(fileInputStream);
            Sheet sheet = workbook.getSheetAt(0);
            StringBuilder sb = new StringBuilder();

            for (Row row : sheet) {
                for (Cell cell : row) {
                    switch (cell.getCellType()) {
                        case NUMERIC:
                            sb.append(Double.toString(cell.getNumericCellValue()));
                            break;
                        case STRING:
                            sb.append(cell.getStringCellValue());
                            break;
                        default:
                            break;
                    }
                    sb.append(" ");
                }
                sb.append("\n");
            }

            workbook.close();
            fileInputStream.close();
            String content = sb.toString();
            documentExcel.setContent(content);
            //System.out.println(content);

            Map<String, Integer> wordCount = new HashMap<>();
            String[] words = content.split("\\s+");
            for (String word : words) {
                if (word.length() >= 5) {
                    Integer count = wordCount.getOrDefault(word, 0);
                    wordCount.put(word, count + 1);
                }
            }

            List<Map.Entry<String, Integer>> sortedWordCount = new ArrayList<>(wordCount.entrySet());
            Collections.sort(sortedWordCount, new Comparator<Map.Entry<String, Integer>>() {
                public int compare(Map.Entry<String, Integer> a, Map.Entry<String, Integer> b) {
                    return b.getValue().compareTo(a.getValue());
                }
            });

            //System.out.println("***********Top 10************** :");
            List<String> mostFrequentWords = new ArrayList<>();
            int count = 0;
            for (Map.Entry<String, Integer> entry : sortedWordCount) {
                if (count >= 10) {
                    break;
                }
                //System.out.println(entry.getKey() + " => " + entry.getValue());
                mostFrequentWords.add(entry.getKey());
                count++;
            }
            documentExcel.setMostFrequentWords(mostFrequentWords);
            DocumentExcel newDocumentExcel = documentExcelRepository.save(documentExcel);
            newDocument.setDocumentExcel(newDocumentExcel);
            documentRepository.save(newDocument);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /*@Override
    public void extractDataFromImageFile(String filePath, Document newDocument) {

        Tesseract tesseract = new Tesseract();
        tesseract.setDatapath("path/to/tesseract/data"); // Chemin vers les données Tesseract
        tesseract.setLanguage("fr"); // Langue du texte dans l'image
        try {
            String text = tesseract.doOCR(new File(filePath)); // Chemin vers l'image
            //System.out.println(text);
        } catch (TesseractException e) {
            e.printStackTrace();
        }
    }*/

    @Override
    public String addNumberToFileTitle(String title, int number) {
        int dotIndex = title.lastIndexOf(".");
        String name = title.substring(0, dotIndex);
        String extension = title.substring(dotIndex);
        return name + "_" + number + extension;
    }

    @Override
    public List<Map<String, Object>> getCountFilesByMonth() {
        return documentRepository.countFilesByMonth();
    }

    @Override
    public List<Map<String, Object>> getCountFilesByMonth2() {
        List<Map<String, Object>> result = documentRepository.countFilesByMonth();

        // Créer une liste des mois existants
        List<Integer> existingMonths = new ArrayList<>();
        for (Map<String, Object> entry : result) {
            existingMonths.add((Integer) entry.get("month"));
        }

        // Ajouter les mois manquants avec fileCount à 0
        for (int month = 1; month <= 12; month++) {
            if (!existingMonths.contains(month)) {
                Map<String, Object> missingMonthEntry = new HashMap<>();
                missingMonthEntry.put("year", 2023); // L'année peut être ajustée en fonction de vos besoins
                missingMonthEntry.put("month", month);
                missingMonthEntry.put("fileCount", 0);
                result.add(missingMonthEntry);
            }
        }
// Trier les résultats par an et mois
        result.sort((entry1, entry2) -> {
            int year1 = (Integer) entry1.get("year");
            int month1 = (Integer) entry1.get("month");
            int year2 = (Integer) entry2.get("year");
            int month2 = (Integer) entry2.get("month");
            if (year1 == year2) {
                return Integer.compare(month1, month2);
            } else {
                return Integer.compare(year1, year2);
            }
        });

        return result;
    }

    @Override
    public List<Map<String, Object>> getCountFilesByMonth3() {
        List<Map<String, Object>> result = documentRepository.countFilesByMonth();

        // Créer une liste des mois existants pour chaque année
        Map<Integer, List<Integer>> existingMonthsByYear = new HashMap<>();
        for (Map<String, Object> entry : result) {
            int year = (Integer) entry.get("year");
            int month = (Integer) entry.get("month");
            existingMonthsByYear.computeIfAbsent(year, k -> new ArrayList<>()).add(month);
        }

        // Ajouter les mois manquants avec fileCount à 0 pour chaque année
        for (int year : existingMonthsByYear.keySet()) {
            List<Integer> existingMonths = existingMonthsByYear.get(year);
            for (int month = 1; month <= 12; month++) {
                if (!existingMonths.contains(month)) {
                    Map<String, Object> missingMonthEntry = new HashMap<>();
                    missingMonthEntry.put("year", year);
                    missingMonthEntry.put("month", month);
                    missingMonthEntry.put("fileCount", 0);
                    result.add(missingMonthEntry);
                }
            }
        }

        // Trier les résultats par année et mois
        result.sort((entry1, entry2) -> {
            int year1 = (Integer) entry1.get("year");
            int month1 = (Integer) entry1.get("month");
            int year2 = (Integer) entry2.get("year");
            int month2 = (Integer) entry2.get("month");
            if (year1 == year2) {
                return Integer.compare(month1, month2);
            } else {
                return Integer.compare(year1, year2);
            }
        });

        // return result;
        List<Map<String, Object>> resultByYear = new ArrayList<>();
        int selectedYear = 2023;
        List<Integer> months = new ArrayList<>();
        List<Integer> fileCount = new ArrayList<>();
        for (Map<String, Object> entry : result) {
            if ((Integer) entry.get("year") == selectedYear) {
                months.add((Integer) entry.get("month"));
                fileCount.add((Integer) entry.get("fileCount"));
            }
        }

        return resultByYear;

    }

    @Override
    public Response getCountFilesByMonth4() {
        List<Map<String, Object>> result = documentRepository.countFilesByMonth();

        // Créer une liste des mois existants pour chaque année
        Map<Integer, List<Integer>> existingMonthsByYear = new HashMap<>();
        for (Map<String, Object> entry : result) {
            int year = (Integer) entry.get("year");
            int month = (Integer) entry.get("month");
            existingMonthsByYear.computeIfAbsent(year, k -> new ArrayList<>()).add(month);
        }
        // Ajouter les mois manquants avec fileCount à 0 pour chaque année
        for (int year : existingMonthsByYear.keySet()) {
            List<Integer> existingMonths = existingMonthsByYear.get(year);
            for (int month = 1; month <= 12; month++) {
                if (!existingMonths.contains(month)) {
                    Map<String, Object> missingMonthEntry = new HashMap<>();
                    missingMonthEntry.put("year", year);
                    missingMonthEntry.put("month", month);
                    missingMonthEntry.put("fileCount", 0);
                    result.add(missingMonthEntry);
                }
            }
        }

        // Trier les résultats par an et mois
        result.sort((entry1, entry2) -> {
            int year1 = (Integer) entry1.get("year");
            int month1 = (Integer) entry1.get("month");
            int year2 = (Integer) entry2.get("year");
            int month2 = (Integer) entry2.get("month");
            if (year1 == year2) {
                return Integer.compare(month1, month2);
            } else {
                return Integer.compare(year1, year2);
            }
        });

        // return result;
        List<Map<String, Object>> resultByYear = new ArrayList<>();
        Integer selectedYear = 2023;
        List<Long> months = new ArrayList<>();
        List<Long> fileCount = new ArrayList<>();
        for (Map<String, Object> entry : result) {
            if ((Integer) entry.get("year") == selectedYear) {
                months.add((Long) entry.get("month"));
                fileCount.add((Long) entry.get("fileCount"));
            }
        }
        DocumentStatsByYear documentStatsByYear = new DocumentStatsByYear();
        // return resultByYear;
        documentStatsByYear.setMonths(months);
        documentStatsByYear.setFileCounts(fileCount);
        return new Response(200, "oussema", documentStatsByYear);

    }


    @Override
    public Page<Document> getFilteredDocuments(int sortCriteria, Pageable pageable) {
        return documentRepository.findAllWithSorting(sortCriteria, pageable);
    }

    @Override
    public Page<Document> getFilteredDocumentsByProject(HttpServletRequest httpServletRequest, int sortCriteria, Pageable pageable) {
        Long projectId = projectService.retrieveProjectIdByAdmin(httpServletRequest);
        return documentRepository.findAllWithSortingAndProjectId(projectId, sortCriteria, pageable);

    }

    @Override
    public Response restoreDocumentVersion(Long versionId, Long documentId) {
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

    }


}



