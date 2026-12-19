package com.skulk.cms.application.usecase;

import com.skulk.cms.infrastructure.persistence.IssuePersistenceAdapter;
import com.skulk.cms.application.dto.issue.CalendarEventDto;
import com.skulk.cms.application.dto.issue.IssueFilterDto;
import com.skulk.cms.application.dto.issue.IssueRegisterDto;
import com.skulk.cms.application.dto.issue.IssueUpdateDto;
import com.skulk.cms.application.usecase.group.GroupUsecase;
import com.skulk.cms.domain.entity.Issue;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import com.skulk.cms.domain.util.enums.EventColor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IssueUsecase {
    private final IssuePersistenceAdapter adapter;
    private final GroupUsecase groupUsecase;

    @Transactional(readOnly = true)
    public Issue searchOrFail(Long id) {
        return adapter.findById(id).orElseThrow(() -> new EntityNotFoundException("Issue was not found with this id!"));
    }

    @Transactional(readOnly = true)
    public List<Issue> searchByAuthorId(Long authorId) {
        List<Issue> issues = adapter.findByAuthorId(authorId);
        if (issues.isEmpty()) {
            throw new EntityNotFoundException("Issue was not found with this User(author)!");
        }
        return issues;
    }

    @Transactional(readOnly = true)
    public List<Issue> searchByGroupId(Long groupId) {
        List<Issue> issues = adapter.findByGroupId(groupId);
        if (issues.isEmpty()) {
            throw new EntityNotFoundException("Issue was not found with this Group!");
        }
        return issues;
    }

    @Transactional(readOnly = true)
    public Page<@NonNull Issue> searchWithFilter(IssueFilterDto filterDto) {
        return adapter.findAll(filterDto);
    }

    @Transactional
    public Issue save(IssueRegisterDto registerDto) {
        Issue issue = Issue.builder()
                .setTitle(registerDto.title())
                .setDescription(registerDto.description())
                .setLimitDate(registerDto.limitDate())
                .setGroupId(registerDto.group())
                .setAuthorId(registerDto.author())
                .setVisibility(registerDto.visibility())
                .setColor((registerDto.color() != null ? registerDto.color() : EventColor.DEFAULT).name())
                .build();

        return adapter.save(issue);
    }

    @Transactional
    public Issue update(IssueUpdateDto updateDto) {
        Issue issue = adapter.findById(updateDto.id()).orElseThrow(() -> new EntityNotFoundException("Issue was not found with this id!"));

        Issue.IssueBuilder issueBuilder = issue.toBuilder();

        if (StringUtils.hasText(updateDto.title())) {
            issueBuilder.setTitle(updateDto.title());
        }

        if (StringUtils.hasText(updateDto.description())) {
            issueBuilder.setDescription(updateDto.description());
        }

        if (updateDto.limitDate() != null) {
            issueBuilder.setLimitDate(updateDto.limitDate());
        }

        if (updateDto.group() != null) {
            issueBuilder.setGroupId(updateDto.group());
        }

        if (updateDto.author() != null) {
            issueBuilder.setAuthorId(updateDto.author());
        }

        if (updateDto.visibility() != null) {
            issueBuilder.setVisibility(updateDto.visibility());
        }

        return adapter.save(issueBuilder.build());
    }

    @Transactional
    public void deleteById(Long id) {
        if (adapter.findById(id).isEmpty()) {
            throw new EntityNotFoundException("Issue was not found with this id!");
        }
        adapter.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<CalendarEventDto> searchEvents(String userUrl, String groupCode, Instant from, Instant to) {
        return adapter.findCalendarEvents(userUrl, from, to)
                .stream()
                .map(this::toDto)
                .filter(event -> groupCode == null || groupCode.equals(event.groupCode()))
                .toList();
    }

    private CalendarEventDto toDto(Issue issue) {
        boolean personal = issue.getGroupId() == null;
        return new CalendarEventDto(
                issue.getId(),
                issue.getTitle(),
                issue.getDescription(),
                EventColor.from(issue.getColor()),
                issue.getLimitDate(),
                personal ? "personal" : "group",
                personal ? null : issue.getGroupId().getCode()
        );
    }
}
