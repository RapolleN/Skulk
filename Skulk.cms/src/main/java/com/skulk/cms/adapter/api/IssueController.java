package com.skulk.cms.adapter.api;

import com.skulk.cms.application.dto.issue.CalendarEventDto;
import com.skulk.cms.application.dto.issue.IssueFilterDto;
import com.skulk.cms.application.dto.issue.IssueRegisterDto;
import com.skulk.cms.application.dto.issue.IssueUpdateDto;
import com.skulk.cms.application.usecase.IssueUsecase;
import com.skulk.cms.domain.entity.Issue;
import com.skulk.cms.domain.exceptions.IllegalArgumentException;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/issues")
@RequiredArgsConstructor
public class IssueController {
    private final IssueUsecase usecase;

    @GetMapping("/{id}")
    public ResponseEntity<@NonNull Issue> searchById(@PathVariable Long id) {
        return ResponseEntity.ok(usecase.searchOrFail(id));
    }

    @GetMapping("/author/{authorId}")
    public ResponseEntity<List<Issue>> searchByAuthor(@PathVariable Long authorId) {
        return ResponseEntity.ok(usecase.searchByAuthorId(authorId));
    }

    @GetMapping("/group/{groupId}")
    public ResponseEntity<List<Issue>> searchByGroup(@PathVariable Long groupId) {
        return ResponseEntity.ok(usecase.searchByGroupId(groupId));
    }

    @GetMapping("/events")
    public ResponseEntity<@NonNull List<CalendarEventDto>> searchEvents(
            @RequestParam String userUrl,
            @RequestParam(required = false) String groupCode,
            @RequestParam Instant from,
            @RequestParam Instant to) {
        if (!from.isBefore(to)) {
            throw new IllegalArgumentException("'from' must be before 'to'.");
        }
        return ResponseEntity.ok(usecase.searchEvents(userUrl, groupCode, from, to));
    }

    @GetMapping
    public ResponseEntity<@NonNull Page<@NonNull Issue>> searchWithFilter(IssueFilterDto filterDto) {
        return ResponseEntity.ok(usecase.searchWithFilter(filterDto));
    }

    @PostMapping
    public ResponseEntity<@NonNull Issue> create(@RequestBody @Valid IssueRegisterDto registerDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usecase.save(registerDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<@NonNull Issue> update(@PathVariable Long id, @RequestBody @Valid IssueUpdateDto updateDto) {
        if (!id.equals(updateDto.id())) {
            throw new IllegalArgumentException("Path id does not match body id.");
        }
        return ResponseEntity.ok(usecase.update(updateDto));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        usecase.deleteById(id);
    }
}
