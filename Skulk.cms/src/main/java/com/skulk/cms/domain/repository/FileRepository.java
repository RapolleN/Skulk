package com.skulk.cms.domain.repository;

import com.skulk.cms.application.dto.file.FileFilterDto;
import com.skulk.cms.domain.entity.File;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.entity.group.Group;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface FileRepository {
    File save(File file);

    Optional<File> findById(Long id);

    void deleteById(Long id);

    Page<@NonNull File> findAll(FileFilterDto filterDto);

    Optional<File> findByPath(String path);

    Optional<File> findByCode(String code);

    boolean existsByCode(String code);

    Optional<File> findLatestByFileNameAndTarget(
            String fileName,
            Group group,
            User user
    );

    List<Integer> findAllVersionsByCode(String code);

    Optional<File> findByCodeAndVersion(String code, Integer version);
}