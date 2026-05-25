//package in.bushansirgur.cloudshareapi.service;
//
//import in.bushansirgur.cloudshareapi.document.FileMetadataDocument;
//import in.bushansirgur.cloudshareapi.document.ProfileDocument;
//import in.bushansirgur.cloudshareapi.dto.FileMetadataDTO;
//import in.bushansirgur.cloudshareapi.repository.FileMetadataRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//import org.springframework.util.StringUtils;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.nio.file.StandardCopyOption;
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Optional;
//import java.util.UUID;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//public class FileMetadataService {
//
//    private final ProfileService profileService;
//    private final UserCreditsService userCreditsService;
//    private final FileMetadataRepository fileMetadataRepository;
//
//    public List<FileMetadataDTO> uploadFiles(MultipartFile files[]) throws IOException {
//        ProfileDocument currentProfile = profileService.getCurrentProfile();
//        List<FileMetadataDocument> savedFiles = new ArrayList<>();
//
//        if (!userCreditsService.hasEnoughCredits(files.length)) {
//            throw new RuntimeException("Not enough credits to upload files. Please purchase more credits");
//        }
//
//        Path uploadPath = Paths.get("upload").toAbsolutePath().normalize();
//        Files.createDirectories(uploadPath);
//
//        for (MultipartFile file : files) {
//            String fileName = UUID.randomUUID()+"."+ StringUtils.getFilenameExtension(file.getOriginalFilename());
//            Path targetLocation = uploadPath.resolve(fileName);
//            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
//
//            FileMetadataDocument fileMetadata = FileMetadataDocument.builder()
//                    .fileLocation(targetLocation.toString())
//                    .name(file.getOriginalFilename())
//                    .size(file.getSize())
//                    .type(file.getContentType())
//                    .clerkId(currentProfile.getClerkId())
//                    .isPublic(false)
//                    .uploadedAt(LocalDateTime.now())
//                    .build();
//
//            userCreditsService.consumeCredit();
//
//            savedFiles.add(fileMetadataRepository.save(fileMetadata));
//        }
//        return savedFiles.stream().map(fileMetadataDocument -> mapToDTO(fileMetadataDocument))
//                .collect(Collectors.toList());
//
//    }
//
//    private FileMetadataDTO mapToDTO(FileMetadataDocument fileMetadataDocument) {
//        return FileMetadataDTO.builder()
//                .id(fileMetadataDocument.getId())
//                .fileLocation(fileMetadataDocument.getFileLocation())
//                .name(fileMetadataDocument.getName())
//                .size(fileMetadataDocument.getSize())
//                .type(fileMetadataDocument.getType())
//                .clerkId(fileMetadataDocument.getClerkId())
//                .isPublic(fileMetadataDocument.getIsPublic())
//                .uploadedAt(fileMetadataDocument.getUploadedAt())
//                .build();
//    }
//
//    public List<FileMetadataDTO> getFiles() {
//        ProfileDocument currentProfile = profileService.getCurrentProfile();
//        List<FileMetadataDocument> files = fileMetadataRepository.findByClerkId(currentProfile.getClerkId());
//        return files.stream().map(this::mapToDTO).collect(Collectors.toList());
//    }
//
//    public FileMetadataDTO getPublicFile(String id) {
//        Optional<FileMetadataDocument> fileOptional = fileMetadataRepository.findById(id);
//        if (fileOptional.isEmpty() || !fileOptional.get().getIsPublic()) {
//            throw new RuntimeException("Unable to get the file");
//        }
//
//        FileMetadataDocument document = fileOptional.get();
//        return mapToDTO(document);
//    }
//
//    public FileMetadataDTO getDownloadableFile(String id) {
//        FileMetadataDocument file = fileMetadataRepository.findById(id).orElseThrow(() -> new RuntimeException("File not found"));
//        return mapToDTO(file);
//    }
//
//    public void deleteFile(String id) {
//        try {
//            ProfileDocument currentProfile = profileService.getCurrentProfile();
//            FileMetadataDocument file = fileMetadataRepository.findById(id)
//                    .orElseThrow(() -> new RuntimeException("File not found"));
//
//            if (!file.getClerkId().equals(currentProfile.getClerkId())) {
//                throw new RuntimeException("File is not belong to current user");
//            }
//
//            Path filePath = Paths.get(file.getFileLocation());
//            Files.deleteIfExists(filePath);
//
//            fileMetadataRepository.deleteById(id);
//        }catch (Exception e) {
//            throw new RuntimeException("Error deleting the file");
//        }
//    }
//
//    public FileMetadataDTO togglePublic(String id) {
//        FileMetadataDocument file = fileMetadataRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("File not found"));
//
//        file.setIsPublic(!file.getIsPublic());
//        fileMetadataRepository.save(file);
//        return mapToDTO(file);
//    }
//}
//
//
//




package in.bushansirgur.cloudshareapi.service;

import in.bushansirgur.cloudshareapi.document.FileMetadataDocument;
import in.bushansirgur.cloudshareapi.dto.FileMetadataDTO;
import in.bushansirgur.cloudshareapi.repository.FileMetadataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FileMetadataService {

    private final UserCreditsService userCreditsService;
    private final FileMetadataRepository fileMetadataRepository;

    // ✅ FIXED: Matches controller signature exactly
    public List<FileMetadataDTO> uploadFiles(MultipartFile[] files, String userId) throws IOException {
        // ✅ FIXED: Pass userId to credits check
        if (!userCreditsService.hasEnoughCredits(userId, files.length)) {
            throw new RuntimeException("Not enough credits to upload files. Please purchase more credits");
        }

        Path uploadPath = Paths.get("upload").toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        List<FileMetadataDTO> uploadedFiles = new ArrayList<>();

        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                // ✅ FIXED: UUID import added
                String fileName = UUID.randomUUID() + "." + StringUtils.getFilenameExtension(file.getOriginalFilename());
                Path targetLocation = uploadPath.resolve(fileName);
                Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

                FileMetadataDocument fileMetadata = FileMetadataDocument.builder()
                        .fileLocation(targetLocation.toString())
                        .name(file.getOriginalFilename())
                        .size(file.getSize())
                        .type(file.getContentType())
                        .clerkId(userId)  // ✅ Use passed userId
                        .isPublic(false)
                        .uploadedAt(LocalDateTime.now())
                        .build();

                userCreditsService.consumeCredit(userId);  // ✅ Pass userId

                FileMetadataDocument savedFile = fileMetadataRepository.save(fileMetadata);
                uploadedFiles.add(mapToDTO(savedFile));
            }
        }

        return uploadedFiles;
    }

    private FileMetadataDTO mapToDTO(FileMetadataDocument fileMetadataDocument) {
        return FileMetadataDTO.builder()
                .id(fileMetadataDocument.getId())
                .fileLocation(fileMetadataDocument.getFileLocation())
                .name(fileMetadataDocument.getName())
                .size(fileMetadataDocument.getSize())
                .type(fileMetadataDocument.getType())
                .clerkId(fileMetadataDocument.getClerkId())
                .isPublic(fileMetadataDocument.getIsPublic())
                .uploadedAt(fileMetadataDocument.getUploadedAt())
                .build();
    }

    // ✅ FIXED: Matches controller - renamed from getFiles()
    public List<FileMetadataDTO> getFilesForUser(String userId) {
        List<FileMetadataDocument> files = fileMetadataRepository.findByClerkId(userId);
        return files.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public FileMetadataDTO getPublicFile(String id) {
        return fileMetadataRepository.findById(id)
                .filter(FileMetadataDocument::getIsPublic)
                .map(this::mapToDTO)
                .orElseThrow(() -> new RuntimeException("Unable to get the file"));
    }

    // ✅ FIXED: Matches controller signature
    public FileMetadataDTO getDownloadableFile(String id, String userId) {
        FileMetadataDocument file = fileMetadataRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found"));

        // ✅ Ownership verification
        if (!file.getClerkId().equals(userId)) {
            throw new RuntimeException("File does not belong to user");
        }

        return mapToDTO(file);
    }

    // ✅ FIXED: Matches controller signature
    public void deleteFile(String id, String userId) {
        FileMetadataDocument file = fileMetadataRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found"));

        if (!file.getClerkId().equals(userId)) {
            throw new RuntimeException("File does not belong to user");
        }

        try {
            Path filePath = Paths.get(file.getFileLocation());
            Files.deleteIfExists(filePath);
            fileMetadataRepository.deleteById(id);
        } catch (Exception e) {
            throw new RuntimeException("Error deleting the file", e);
        }
    }

    // ✅ FIXED: Matches controller signature
    public FileMetadataDTO togglePublic(String id, String userId) {
        FileMetadataDocument file = fileMetadataRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found"));

        if (!file.getClerkId().equals(userId)) {
            throw new RuntimeException("File does not belong to user");
        }

        file.setIsPublic(!file.getIsPublic());
        FileMetadataDocument savedFile = fileMetadataRepository.save(file);
        return mapToDTO(savedFile);
    }
}
