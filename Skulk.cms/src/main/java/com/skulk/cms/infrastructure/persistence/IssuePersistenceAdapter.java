package com.skulk.cms.infrastructure.persistence;

import com.skulk.cms.infrastructure.persistence.entity.IssueEntity;
import com.skulk.cms.infrastructure.persistence.jpa.JpaIssueRepository;
import com.skulk.cms.infrastructure.persistence.mapper.IssuePersistenceMapper;
import com.skulk.cms.application.dto.issue.IssueFilterDto;
import com.skulk.cms.domain.entity.Issue;
import com.skulk.cms.domain.repository.IssueRepository;
import com.skulk.cms.infrastructure.persistence.specification.IssueSpecification;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class IssuePersistenceAdapter implements IssueRepository {
    private final JpaIssueRepository jpaRepository;
    private final IssuePersistenceMapper mapper;

    @Override
    @Transactional
    public Issue save(Issue issue) {
        IssueEntity entity = mapper.toEntity(issue);
        IssueEntity savedEntity = jpaRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    public List<Issue> findCalendarEvents(String userUrl, Instant from, Instant to) {
        return jpaRepository.findCalendarEvents(userUrl, from, to)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Issue> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Issue> findByAuthorId(Long authorId) {
        return jpaRepository.findByAuthor_Id(authorId).stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Issue> findByGroupId(Long groupId) {
        return jpaRepository.findByGroup_Id(groupId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<@NonNull Issue> findAll(IssueFilterDto filterDto) {
        Pageable pageable = PageRequest.of(
                filterDto.page() != null ? filterDto.page() : 0,
                filterDto.size() != null ? filterDto.size() : 10
        );

        Specification<@NonNull IssueEntity> specification = IssueSpecification.withFilter(filterDto);

        return jpaRepository.findAll(specification, pageable).map(mapper::toDomain);
    }
}
