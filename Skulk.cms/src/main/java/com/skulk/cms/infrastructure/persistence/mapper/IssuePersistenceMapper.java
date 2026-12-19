package com.skulk.cms.infrastructure.persistence.mapper;

import com.skulk.cms.infrastructure.persistence.entity.IssueEntity;
import com.skulk.cms.infrastructure.persistence.jpa.group.JpaGroupRepository;
import com.skulk.cms.infrastructure.persistence.mapper.group.GroupPersistenceMapper;
import com.skulk.cms.domain.entity.Issue;
import com.skulk.cms.domain.exceptions.DomainNotFoundException;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class IssuePersistenceMapper {
    private final GroupPersistenceMapper groupMapper;
    private final UserPersistenceMapper userMapper;
    private final JpaGroupRepository groupRepository;

    public IssueEntity toEntity(Issue domain) {
        if (domain == null) throw new DomainNotFoundException("Domain from Issue was not found!");

        IssueEntity entity = new IssueEntity();
        if (domain.getId() != null) {
            entity.setId(domain.getId());
        }
        entity.setTitle(domain.getTitle());
        entity.setDescription(domain.getDescription());
        entity.setColor(domain.getColor());
        entity.setLimitDate(domain.getLimitDate());
        if (domain.getGroupId() != null) {
            entity.setGroup(groupRepository.findById(domain.getGroupId().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Entity from Group was not found!")));
        } else {
            entity.setGroup(null);
        }
        entity.setAuthor(userMapper.toEntityReference(domain.getAuthorId()));
        entity.setVisibility(domain.getVisibility());
        return entity;
    }

    public Issue toDomain(IssueEntity entity) {
        if (entity == null) throw new EntityNotFoundException("Entity from Issue was not found!");

        return Issue.builder()
                .setId(entity.getId())
                .setTitle(entity.getTitle())
                .setDescription(entity.getDescription())
                .setColor(entity.getColor())
                .setLimitDate(entity.getLimitDate())
                .setGroupId(entity.getGroup() != null ? groupMapper.toDomain(entity.getGroup()) : null)
                .setAuthorId(userMapper.toDomain(entity.getAuthor()))
                .setVisibility(entity.getVisibility())
                .build();
    }
}
