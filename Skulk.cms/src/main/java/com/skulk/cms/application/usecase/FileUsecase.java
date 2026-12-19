package com.skulk.cms.application.usecase;

import com.skulk.cms.infrastructure.persistence.FilePersistenceAdapter;
import com.skulk.cms.infrastructure.persistence.GroupPersistenceAdapter;
import com.skulk.cms.infrastructure.persistence.UserPersistenceAdapter;
import com.skulk.cms.application.dto.file.FileFilterDto;
import com.skulk.cms.application.dto.file.FileRegisterDto;
import com.skulk.cms.application.dto.file.FileUpdateDto;
import com.skulk.cms.domain.entity.File;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.entity.group.Group;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import com.skulk.cms.domain.exceptions.IllegalArgumentException;
import com.skulk.cms.domain.util.enums.GroupOrUserEnum;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FileUsecase {
    private final FilePersistenceAdapter adapter;
    private final UserPersistenceAdapter userAdapter;
    private final GroupPersistenceAdapter groupAdapter;
    private static final String CHAR_POOL = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final SecureRandom RANDOM = new SecureRandom();

    @Transactional(readOnly = true)
    public File searchOrFail(Long id) {
        return adapter.findById(id).orElseThrow(() -> new EntityNotFoundException("File was not found with this id!"));
    }

    @Transactional(readOnly = true)
    public Page<@NonNull File> searchWithFilter(FileFilterDto filterDto) {
        return adapter.findAll(filterDto);
    }

    @Transactional
    public File save(FileRegisterDto registerDto) {
        String fileCode = (registerDto.code() != null && !registerDto.code().isBlank())
                ? registerDto.code()
                : generateUniqueFileCode();

        File file = File.builder()
                .setFileName(registerDto.fileName())
                .setPath(registerDto.path())
                .setVersion(registerDto.version())
                .setCode(fileCode)
                .setUser(registerDto.author())
                .setGroup(registerDto.group())
                .build();

        return adapter.save(file);
    }

    @Transactional
    public File update(FileUpdateDto updateDto) {
        return null;
    }

    @Transactional
    public void deleteById(Long id) {
        if (adapter.findById(id).isEmpty()) {
            throw new EntityNotFoundException("File was not found with this id!");
        }
        adapter.deleteById(id);
    }

    public File upload(MultipartFile file, String userUrl, String targetUrl, GroupOrUserEnum targetType, String code) throws IOException {
        if (file.isEmpty()) throw new IllegalArgumentException("The file cannot be empty!");

        String originalName = file.getOriginalFilename();
        User sender = userAdapter.findByUrl(userUrl).orElseThrow(() -> new EntityNotFoundException("User was not found with this url."));

        Group group = null;
        User receiver = null;

        if (targetType == GroupOrUserEnum.GROUP) {
            group = groupAdapter.findByTccUrl(targetUrl).orElseThrow(() -> new EntityNotFoundException("Group was not found with this url."));
        } else {
            receiver = userAdapter.findByUrl(targetUrl).orElseThrow(() -> new EntityNotFoundException("Receiver was not found with this url."));
        }

        String newFileHash = calculateHash(file);

        Optional<File> existingFileOpt = Optional.empty();

        if (code != null && !code.isBlank()) {
            existingFileOpt = adapter.findByCode(code);
        }

        if (existingFileOpt.isEmpty()) {
            existingFileOpt = adapter.findLatestByFileNameAndTarget(originalName, group, receiver);
        }

        int nextVersion = 1;
        String fileCode;

        if (existingFileOpt.isPresent()) {
            File existing = existingFileOpt.get();
            fileCode = existing.getCode();
            nextVersion = existing.getVersion() + 1;

            if (newFileHash.equals(existing.getHash())) {
                throw new IllegalArgumentException("Este arquivo idêntico já foi enviado nesta versão!");
            }
        } else {
            fileCode = generateUniqueFileCode();
        }

        String uploadDir = "uploads/files/";
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String uniqueFileName = fileCode + "_v" + nextVersion + "_" + originalName;
        Path filePath = uploadPath.resolve(uniqueFileName);

        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        String dbPath = "/uploads/files/" + uniqueFileName;

        File savedFile = File.builder()
                .setFileName(originalName)
                .setPath(dbPath)
                .setVersion(nextVersion)
                .setCode(fileCode)
                .setUser(sender)
                .setGroup(group)
                .setReceiver(receiver)
                .setHash(newFileHash)
                .build();

        return adapter.save(savedFile);
    }

    private String calculateHash(MultipartFile file) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(file.getBytes());

            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();

        } catch (NoSuchAlgorithmException | IOException e) {
            throw new RuntimeException("Erro ao calcular o hash do arquivo", e);
        }
    }

    private String generateUniqueFileCode() {
        int maxAttempts = 10;

        for (int i = 0; i < maxAttempts; i++) {
            StringBuilder sb = new StringBuilder(12);
            for (int j = 0; j < 12; j++) {
                int randomIndex = RANDOM.nextInt(CHAR_POOL.length());
                sb.append(CHAR_POOL.charAt(randomIndex));
            }
            String code = sb.toString();

            if (!adapter.existsByCode(code)) {
                return code;
            }
        }

        throw new RuntimeException("Não foi possível gerar um código de arquivo único após várias tentativas.");
    }
}