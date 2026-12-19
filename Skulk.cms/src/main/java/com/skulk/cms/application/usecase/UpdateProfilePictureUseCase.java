package com.skulk.cms.application.usecase;

import com.skulk.cms.infrastructure.persistence.UserPersistenceAdapter;
import com.skulk.cms.application.dto.user.ProfilePictureResponse;
import com.skulk.cms.domain.entity.User;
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
public class UpdateProfilePictureUseCase {

    private final UserPersistenceAdapter adapter;

    public UpdateProfilePictureUseCase(UserPersistenceAdapter adapter) {
        this.adapter = adapter;
    }

    @Transactional
    public ProfilePictureResponse execute(String url, MultipartFile multipartFile) throws IOException {
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new IllegalArgumentException("O arquivo não pode estar vazio.");
        }

        User user = adapter.findByUrl(url)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        String contentType = multipartFile.getContentType();
        if (contentType == null || (!contentType.equalsIgnoreCase("image/jpeg") && !contentType.equalsIgnoreCase("image/png"))) {
            throw new IllegalArgumentException("Apenas imagens PNG e JPEG são permitidas.");
        }

        Path uploadFolder = Paths.get("./uploads/profile").toAbsolutePath().normalize();

        if (!Files.exists(uploadFolder)) {
            Files.createDirectories(uploadFolder);
        }

        String extension = contentType.equalsIgnoreCase("image/png") ? ".png" : ".jpg";
        String fileName = "user_" + url + "_" + UUID.randomUUID() + extension;

        Path targetPath = uploadFolder.resolve(fileName);
        Files.copy(multipartFile.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        String relativePath = "/uploads/profile/" + fileName;

        User updatedUser = user.toBuilder().setImagePath(relativePath).build();
        adapter.save(updatedUser);

        return new ProfilePictureResponse(relativePath);
    }
}