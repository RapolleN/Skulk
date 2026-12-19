package com.skulk.cms.infrastructure.persistence;

import com.skulk.cms.infrastructure.persistence.entity.UserEntity;
import com.skulk.cms.infrastructure.persistence.jpa.JpaUserRepository;
import com.skulk.cms.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.skulk.cms.application.dto.user.UserFilterDto;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.repository.UserRepository;
import com.skulk.cms.domain.util.enums.UserType;
import com.skulk.cms.infrastructure.persistence.specification.UserSpecification;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserPersistenceAdapter implements UserRepository {
    private final JpaUserRepository jpaRepository;
    private final UserPersistenceMapper mapper;

    @Override
    @Transactional
    public User save(User user) {
        UserEntity entity = mapper.toEntity(user);
        UserEntity savedEntity = jpaRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmailHash(String emailHash) {
        return jpaRepository.findByEmailHash(emailHash).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<@NonNull User> findAll(UserFilterDto filterDto) {
        Pageable pageable = PageRequest.of(
                filterDto.page() != null ? filterDto.page() : 0,
                filterDto.size() != null ? filterDto.size() : 10
        );

        Specification<@NonNull UserEntity> specification = UserSpecification.withFilter(filterDto);

        return jpaRepository.findAll(specification, pageable)
                .map(mapper::toDomain);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<User> searchAdminByEmailHash(String emailHash, UserType userType) {
        return jpaRepository.searchAdminByEmailHash(emailHash, userType).map(mapper::toDomain);
    }

    @Override
    public Optional<@NonNull User> findByUrl(String url) {
        return jpaRepository.findByUrl(url).map(mapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
