package com.skulk.cms.application.usecase.group;

import com.skulk.cms.infrastructure.persistence.GroupPersistenceAdapter;
import com.skulk.cms.application.dto.group.GroupPictureResponse;
import com.skulk.cms.domain.entity.group.Group;
import com.skulk.cms.domain.exceptions.AccessDeniedException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class UpdateGroupPictureUseCase {
    private final GroupPersistenceAdapter adapter;

    public UpdateGroupPictureUseCase(GroupPersistenceAdapter adapter) {
        this.adapter = adapter;
    }

    @Transactional
    public GroupPictureResponse execute(String code, MultipartFile multipartFile, String url) throws IOException {
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new IllegalArgumentException("O arquivo não pode estar vazio.");
        }

        Group group = adapter.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Grupo não encontrado."));

        boolean isLeader = adapter.isUserLeader(url, code);

        if (!isLeader) throw new AccessDeniedException("User can't edit the picture, isn't the leader.");

        String contentType = multipartFile.getContentType();
        if (contentType == null || (!contentType.equalsIgnoreCase("image/jpeg") && !contentType.equalsIgnoreCase("image/png"))) {
            throw new IllegalArgumentException("Apenas imagens PNG e JPEG são permitidas.");
        }

        Path uploadFolder = Paths.get("./uploads/groupPicture").toAbsolutePath().normalize();

        if (!Files.exists(uploadFolder)) {
            Files.createDirectories(uploadFolder);
        }

        String extension = contentType.equalsIgnoreCase("image/png") ? ".png" : ".jpg";
        String fileName = "group_" + code + "_" + UUID.randomUUID() + extension;

        Path targetPath = uploadFolder.resolve(fileName);
        Files.copy(multipartFile.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        String relativePath = "/uploads/groupPicture/" + fileName;

        Group updatedGroup = group.toBuilder().setImagePath(relativePath).build();
        adapter.save(updatedGroup);

        return new GroupPictureResponse(relativePath);
    }
}
