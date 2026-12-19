package com.skulk.cms.infrastructure.persistence;

import com.skulk.cms.infrastructure.persistence.entity.group.GroupEntity;
import com.skulk.cms.infrastructure.persistence.jpa.group.JpaGroupRepository;
import com.skulk.cms.infrastructure.persistence.mapper.group.GroupPersistenceMapper;
import com.skulk.cms.application.dto.group.GroupFilterDto;
import com.skulk.cms.application.dto.group.GroupMembersResponse;
import com.skulk.cms.domain.entity.group.Group;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import com.skulk.cms.domain.repository.group.GroupRepository;
import com.skulk.cms.infrastructure.persistence.specification.GroupSpecification;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GroupPersistenceAdapter implements GroupRepository {
    private final JpaGroupRepository jpaRepository;
    private final GroupPersistenceMapper mapper;

    @Override
    @Transactional
    public Group save(Group group) {
        GroupEntity entity = mapper.toEntity(group);
        GroupEntity savedEntity = jpaRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Group> findByTccUrl(String tccUrl) { return jpaRepository.findByTccUrl(tccUrl).map(mapper::toDomain); }

    @Override
    @Transactional(readOnly = true)
    public Optional<Group> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Group> findByCode(String code) {
        return jpaRepository.findByCode(code).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Group> findAllByUserUrl(String url) {
        List<GroupEntity> groupEntities = jpaRepository.findAllByUserUrl(url);

        if (groupEntities.isEmpty()) {
            throw new EntityNotFoundException("No groups found for user url: " + url);
        }

        return groupEntities.stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<List<Group>> findAllByUserUrlAndCanBeEmpty(String url) {
        List<GroupEntity> groupEntities = jpaRepository.findAllByUserUrl(url);

        return Optional.of(groupEntities.stream().map(mapper::toDomain).toList());
    }

    @Transactional(readOnly = true)
    @Override
    public List<GroupMembersResponse> findMemberByGroupCode(String code) {
        Group group = jpaRepository.findByCode(code)
                .map(mapper::toDomain)
                .orElseThrow(() -> new EntityNotFoundException("Group not found with code: " + code));

        List<GroupMembersResponse> members = group.getMembers().stream()
                .map(member -> new GroupMembersResponse(
                        member.getId(),
                        member.getName(),
                        member.getUrl(),
                        member.getImagePath(),
                        member.getUserType()
                ))
                .toList();

        List<GroupMembersResponse> allMembers = new ArrayList<>(members);
        return allMembers;
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<@NonNull Group> findAll(GroupFilterDto filterDto) {
        Pageable pageable = PageRequest.of(
                filterDto.page() != null ? filterDto.page() : 0,
                filterDto.size() != null ? filterDto.size() : 10
        );

        Specification<@NonNull GroupEntity> specification = GroupSpecification.withFilter(filterDto);

        return jpaRepository.findAll(specification, pageable).map(mapper::toDomain);
    }

    @Transactional(readOnly = true)
    public List<Group> findWithUserUrlAndSearchText(String userUrl, String search) {
        Specification<@NonNull GroupEntity> specification = GroupSpecification.searchFilter(userUrl, search);
        return jpaRepository.findAll(specification).stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional
    public boolean isUserMember(String userUrl, String groupCode) {
        Group group = jpaRepository.findByCode(groupCode)
                .map(mapper::toDomain)
                .orElseThrow(() -> new EntityNotFoundException("Group not found with this code: " + groupCode));

        return group.getMembers().stream()
                .anyMatch(member -> Objects.equals(member.getUrl(), userUrl));
    }

    @Override
    @Transactional
    public boolean isUserLeader(String userUrl, String groupCode) {
        Group group = jpaRepository.findByCode(groupCode)
                .map(mapper::toDomain)
                .orElseThrow(() -> new EntityNotFoundException("Group was not found with this code: " + groupCode));

        return Objects.equals(group.getLeader().getUrl(), userUrl);
    }

    public boolean existsByCode(String code) {
        return !jpaRepository.existsByCode(code);
    }

    public boolean existsByTccUrl(String tccUrl) { return jpaRepository.existsByTccUrl(tccUrl); }
}
