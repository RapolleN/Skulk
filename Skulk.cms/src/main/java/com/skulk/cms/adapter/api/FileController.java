package com.skulk.cms.adapter.api;

import com.skulk.cms.application.dto.file.FileFilterDto;
import com.skulk.cms.application.dto.file.FileRegisterDto;
import com.skulk.cms.application.dto.file.FileUpdateDto;
import com.skulk.cms.application.dto.fileExplorer.FileExplorerDto;
import com.skulk.cms.application.dto.fileExplorer.FileExplorerFilterDto;
import com.skulk.cms.application.dto.fileExplorer.FileInfoDto;
import com.skulk.cms.application.dto.fileExplorer.GroupOrUserDto;
import com.skulk.cms.application.usecase.FileExplorerUsecase;
import com.skulk.cms.application.usecase.FileUsecase;
import com.skulk.cms.domain.entity.File;
import com.skulk.cms.domain.util.enums.GroupOrUserEnum;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileController {
    private final FileUsecase usecase;
    private final FileExplorerUsecase explorerUsecase;

    @GetMapping("/id/{id}")
    public ResponseEntity<@NonNull File> searchById(@PathVariable Long id) {
        return ResponseEntity.ok(usecase.searchOrFail(id));
    }

    @GetMapping
    public ResponseEntity<@NonNull Page<@NonNull File>> searchWithFilter(FileFilterDto filterDto) {
        return ResponseEntity.ok(usecase.searchWithFilter(filterDto));
    }

    @PostMapping
    public ResponseEntity<@NonNull File> create(@RequestBody @Valid FileRegisterDto registerDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usecase.save(registerDto));
    }

    @PutMapping("/id/{id}")
    public ResponseEntity<@NonNull File> update(@PathVariable Long id, @RequestBody @Valid FileUpdateDto updateDto) {
        if (!id.equals(updateDto.id())) {
            throw new IllegalArgumentException("Path id does not match body id.");
        }
        return ResponseEntity.ok(usecase.update(updateDto));
    }

    @DeleteMapping("/id/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        usecase.deleteById(id);
    }

    // EXPLORER
    @GetMapping("/groupsAndUsers")
    public ResponseEntity<Page<GroupOrUserDto>> getGroupsAndUsers(@RequestParam(name = "userUrl") String userUrl, Pageable pageable) {
        Page<GroupOrUserDto> response = explorerUsecase.getGroupsAndUsers(userUrl, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/filesByUrl")
    public ResponseEntity<Page<FileExplorerDto>> getFilesByUrl(FileExplorerFilterDto filterDto) {
        Page<FileExplorerDto> response = explorerUsecase.getFilesByUrl(filterDto);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/getInfo")
    public ResponseEntity<FileInfoDto> getInfo(@RequestParam("url") String url) {
        return ResponseEntity.ok(explorerUsecase.getFileInfoByUrl(url));
    }

    @GetMapping("/getVersions")
    public ResponseEntity<List<Integer>> getVersionsByCode(@RequestParam("code") @NotBlank(message = "To get versions you must insert a file code.") String code) {
        return ResponseEntity.ok(explorerUsecase.getVersionsByCode(code));
    }

    @GetMapping("/searchByCodeAndVersion")
    public ResponseEntity<File> searchByCodeAndVersion(@RequestParam("code") @NotBlank(message = "To get versions you must insert a file code.") String code, @RequestParam("version") Integer version) {
        return ResponseEntity.ok(explorerUsecase.getByCodeAndVersion(code, version));
    }

    @PostMapping("/upload")
    public ResponseEntity<File> uploadFile(
            @RequestParam(name = "file") MultipartFile file,
            @RequestParam("userUrl") String userUrl,
            @RequestParam("targetUrl") String targetUrl,
            @RequestParam("targetType") GroupOrUserEnum targetType,
            @RequestParam("code") String code) throws IOException {

        String contentType = file.getContentType();
        String originalFilename = file.getOriginalFilename();
        long fileSizeInMB = file.getSize() / (1024 * 1024);

        String lowerName = originalFilename != null ? originalFilename.toLowerCase() : "";

        if ((contentType != null && contentType.startsWith("video/")) || lowerName.endsWith(".mp4") || lowerName.endsWith(".webm") || lowerName.endsWith(".ogg")) {
            if (fileSizeInMB > 100) {
                throw new IllegalArgumentException("Video too large. The limit for videos is 100MB.");
            }
        }
        else if ((contentType != null && contentType.startsWith("image/")) || lowerName.endsWith(".png") || lowerName.endsWith(".jpg") ||
                lowerName.endsWith(".jpeg") || lowerName.endsWith(".gif") || lowerName.endsWith(".webp")) {
            if (fileSizeInMB > 10) {
                throw new IllegalArgumentException("Image too large. The limit for images is 10MB.");
            }
        }
        else if (lowerName.endsWith(".txt") || lowerName.endsWith(".xlsx") || lowerName.endsWith(".xls") || lowerName.endsWith(".csv") ||
                lowerName.endsWith(".ods") || lowerName.endsWith(".docx") || lowerName.endsWith(".odt") || lowerName.endsWith(".pdf") ||
                (contentType != null && (
                        contentType.equals("application/pdf") ||
                                contentType.equals("text/plain") ||
                                contentType.contains("spreadsheetml") ||
                                contentType.contains("wordprocessingml") ||
                                contentType.contains("opendocument")
                ))) {

            if (lowerName.endsWith(".pdf") && fileSizeInMB > 50) {
                throw new IllegalArgumentException("PDF too large. The limit for PDFs is 50MB.");
            }
            else if (!lowerName.endsWith(".pdf") && fileSizeInMB > 20) {
                throw new IllegalArgumentException("File too large. The limit for documents and spreadsheets is 20MB.");
            }
        }
        else {
            throw new IllegalArgumentException("File type not allowed.");
        }

        File savedFile = usecase.upload(file, userUrl, targetUrl, targetType, code);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedFile);
    }
}
