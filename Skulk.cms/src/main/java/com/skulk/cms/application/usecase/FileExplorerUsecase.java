package com.skulk.cms.application.usecase;

import com.skulk.cms.infrastructure.persistence.FilePersistenceAdapter;
import com.skulk.cms.application.dto.fileExplorer.FileExplorerDto;
import com.skulk.cms.application.dto.fileExplorer.FileExplorerFilterDto;
import com.skulk.cms.application.dto.fileExplorer.FileInfoDto;
import com.skulk.cms.application.dto.fileExplorer.GroupOrUserDto;
import com.skulk.cms.application.usecase.group.GroupUsecase;
import com.skulk.cms.domain.entity.File;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.entity.group.Group;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import com.skulk.cms.domain.util.enums.GroupOrUserEnum;
import com.skulk.cms.domain.util.enums.UserType;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class FileExplorerUsecase {
    private final GroupUsecase groupUsecase;
    private final UserUsecase userUsecase;
    private final FilePersistenceAdapter fileAdapter;

    @Transactional(readOnly = true)
    public Page<FileExplorerDto> getFilesByUrl(FileExplorerFilterDto filterDto) {
        return fileAdapter.findFilesByUrl(filterDto);
    }

    @Transactional(readOnly = true)
    public List<Integer> getVersionsByCode(String code) {
        return fileAdapter.findAllVersionsByCode(code);
    }

    @Transactional(readOnly = true)
    public File getByCodeAndVersion(@NotBlank(message = "To get versions you must insert a file code.") String code, Integer version) {
        return fileAdapter.findByCodeAndVersion(code, version).orElseThrow(() -> new EntityNotFoundException("File was not found in this version: " + version));
    }

    @Transactional(readOnly = true)
    public FileInfoDto getFileInfoByUrl(String url) {
        File file = fileAdapter.findByPath(url).orElseThrow(() -> new EntityNotFoundException("File was not found with this path: " + url));

        String receiverName = "";
        if (file.getGroup() != null) {
            receiverName = file.getGroup().getTccName();
        }
        if (file.getReceiver() != null) {
            receiverName = file.getReceiver().getName();
        }

        return new FileInfoDto(
                file.getFileName(),
                file.getVersion(),
                receiverName,
                file.getUser().getName(),
                file.getUploadDate(),
                file.getCode()
        );
    }

    @Transactional(readOnly = true)
    public Page<GroupOrUserDto> getGroupsAndUsers(String userUrl, Pageable pageable) {
        List<Group> groups = groupUsecase.searchAllByUserUrlAndCanBeEmpty(userUrl).orElseGet(Collections::emptyList);

        Set<GroupOrUserDto> uniqueItems = new HashSet<>();

        User currentUser = userUsecase.searchByUrl(userUrl);
        GroupOrUserEnum mappedUserType = mapUserTypeToEnum(currentUser.getUserType());
        uniqueItems.add(new GroupOrUserDto(
                currentUser.getName(),
                currentUser.getUrl(),
                currentUser.getImagePath(),
                mappedUserType
        ));

        for (Group group : groups) {
            uniqueItems.add(new GroupOrUserDto(
                group.getTccName(),
                    group.getTccUrl(),
                    group.getImagePath(),
                    GroupOrUserEnum.GROUP
            ));

            var members = groupUsecase.searchMembersByGroupCode(group.getCode());
            for (var member : members) {
                GroupOrUserEnum mappedType = mapUserTypeToEnum(member.userType());

                uniqueItems.add(new GroupOrUserDto(
                   member.name(),
                   member.url(),
                        member.imagePath(),
                        mappedType
                ));
            }
        }

        List<GroupOrUserDto> allItemsList = new ArrayList<>(uniqueItems);

        int pageSize = pageable.getPageSize();
        int currentPage = pageable.getPageNumber();
        int startItem = currentPage * pageSize;

        List<GroupOrUserDto> pagedList;
        if (allItemsList.size() < startItem) {
            pagedList = List.of();
        } else {
            int toIndex = Math.min(startItem + pageSize, allItemsList.size());
            pagedList = allItemsList.subList(startItem, toIndex);
        }

        return new PageImpl<>(pagedList, pageable, allItemsList.size());
    }

    private GroupOrUserEnum mapUserTypeToEnum(UserType userType) {
        if (userType == null) {
            return GroupOrUserEnum.GROUP;
        }

        return switch (userType) {
            case STUDENT -> GroupOrUserEnum.STUDENT;
            case TEACHER -> GroupOrUserEnum.TEACHER;
            case INSTITUTE -> GroupOrUserEnum.INSTITUTE;
            case ADMIN -> GroupOrUserEnum.ADMIN;
            default -> GroupOrUserEnum.GROUP;
        };
    }

    private String resolveMimeType(String extension) {
        if (extension == null) return "application/octet-stream";

        return switch (extension.toLowerCase()) {
            // Images
            case "png" -> "image/png";
            case "jpg", "jpeg" -> "image/jpeg";
            case "gif" -> "image/gif";
            // Videos
            case "mp4" -> "video/mp4";
            case "webm" -> "video/webm";
            // Texts
            case "txt" -> "text/plain";
            case "html" -> "text/html";
            // Word documents and Spreadsheets
            case "pdf" -> "application/pdf";
            case "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "csv" -> "text/csv";
            default -> "application/octet-stream";
        };
    }
}
