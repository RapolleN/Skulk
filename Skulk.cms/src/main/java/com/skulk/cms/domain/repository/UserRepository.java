package com.skulk.cms.domain.repository;

import com.skulk.cms.application.dto.user.UserFilterDto;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.util.enums.UserType;
import lombok.NonNull;
import org.springframework.data.domain.Page;

import java.util.Optional;

public interface UserRepository {
    User save(User user);

    Optional<User> findById(Long id);

    Optional<User> findByEmailHash(String emailHash);

    void deleteById(Long id);

    Page<@NonNull User> findAll(UserFilterDto filterDto);

    Optional<User> searchAdminByEmailHash(String emailHash, UserType userType);

    Optional<User> findByUrl(String url);
}
