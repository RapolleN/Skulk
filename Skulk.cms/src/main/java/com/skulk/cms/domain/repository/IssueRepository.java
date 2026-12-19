package com.skulk.cms.domain.repository;

import com.skulk.cms.application.dto.issue.IssueFilterDto;
import com.skulk.cms.domain.entity.Issue;
import lombok.NonNull;
import org.springframework.data.domain.Page;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface IssueRepository {
    Issue save(Issue issue);

    Optional<Issue> findById(Long id);

    List<Issue> findByAuthorId(Long authorId);

    List<Issue> findByGroupId(Long groupId);

    void deleteById(Long id);

    Page<@NonNull Issue> findAll(IssueFilterDto filterDto);

    List<Issue> findCalendarEvents(String userUrl, Instant from, Instant to);
}
