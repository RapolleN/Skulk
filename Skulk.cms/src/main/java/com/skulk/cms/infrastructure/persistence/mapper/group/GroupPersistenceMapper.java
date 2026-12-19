package com.skulk.cms.infrastructure.persistence.mapper.group;

import com.skulk.cms.infrastructure.persistence.entity.group.GroupEntity;
import com.skulk.cms.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.skulk.cms.application.dto.group.GroupMembersResponse;
import com.skulk.cms.application.dto.group.GroupResponseDto;
import com.skulk.cms.domain.entity.group.Group;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.exceptions.DomainNotFoundException;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class GroupPersistenceMapper {
    private final UserPersistenceMapper userMapper;

    public GroupPersistenceMapper(UserPersistenceMapper userMapper) {
        this.userMapper = userMapper;
    }

    public GroupEntity toEntity(Group domain) {
        if (domain == null) throw new DomainNotFoundException("Domain from Group was not found!");

        GroupEntity entity = new GroupEntity();
        if (domain.getId() != null && domain.getId() > 0) {
            entity.setId(domain.getId());
        }
        entity.setCode(domain.getCode());
        entity.setTccName(domain.getTccName());
        entity.setTccUrl(domain.getTccUrl());
        entity.setThemeTcc(domain.getThemeTCC());
        entity.setSummary(domain.getSummary());
        entity.setFormationDate(domain.getFormationDate());
        entity.setImagePath(domain.getImagePath());
        entity.setMembersNum(domain.getMembersNum());
        entity.setLeader(userMapper.toEntity(domain.getLeader()));

        if (domain.getMembers() != null) {
            entity.setMembers(domain.getMembers().stream()
                    .map(userMapper::toEntity)
                    .toList());
        }

        return entity;
    }

    public GroupEntity toEntityReference(Group domain) {
        if (domain == null) {
            return null;
        }
        GroupEntity entity = new GroupEntity();
        entity.setId(domain.getId());
        return entity;
    }

    public Group toDomain(GroupEntity entity) {
        if (entity == null) throw new EntityNotFoundException("Entity from Group was not found!");

        List<User> membersDomain = entity.getMembers() != null
                ? entity.getMembers().stream().map(userMapper::toDomain).toList()
                : List.of();

        return Group.builder()
                .setId(entity.getId())
                .setCode(entity.getCode())
                .setTccName(entity.getTccName())
                .setTccUrl(entity.getTccUrl())
                .setThemeTCC(entity.getThemeTcc())
                .setSummary(entity.getSummary())
                .setFormationDate(entity.getFormationDate())
                .setImagePath(entity.getImagePath())
                .setMembersNum(entity.getMembersNum())
                .setLeader(userMapper.toDomain(entity.getLeader()))
                .setMembers(membersDomain)
                .build();
    }

    public GroupResponseDto toDto(Group group) {
        if (group == null) return null;

        List<GroupMembersResponse> members = new ArrayList<>();

        if (group.getMembers() != null) {
            members.addAll(group.getMembers().stream()
                    .map(member -> new GroupMembersResponse(
                            member.getId(),
                            member.getName(),
                            member.getUrl(),
                            member.getImagePath(),
                            member.getUserType()
                    )).toList());
        }

        return new GroupResponseDto(
                group.getId(),
                group.getCode(),
                group.getTccName(),
                group.getTccUrl(),
                group.getThemeTCC(),
                group.getSummary(),
                group.getFormationDate(),
                group.getImagePath(),
                group.getMembersNum(),
                group.getLeader(),
                members
        );
    }
}
