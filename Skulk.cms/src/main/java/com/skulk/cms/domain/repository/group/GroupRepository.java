package com.skulk.cms.domain.repository.group;

import com.skulk.cms.application.dto.group.CompareLeaderDto;
import com.skulk.cms.application.dto.group.GroupFilterDto;
import com.skulk.cms.application.dto.group.GroupMembersResponse;
import com.skulk.cms.domain.entity.group.Group;
import lombok.NonNull;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface GroupRepository {
    Group save(Group issue);

    Optional<Group> findById(Long id);

    Optional<Group> findByTccUrl(String tccUrl);

    List<GroupMembersResponse> findMemberByGroupCode(String code);

    void deleteById(Long id);

    Optional<Group> findByCode(String code);

    Page<@NonNull Group> findAll(GroupFilterDto filterDto);

    boolean existsByCode(String code);

    boolean existsByTccUrl(String tccUrl);

    boolean isUserLeader(String userUrl, String groupCode);

    boolean isUserMember(String userUrl, String groupCode);

    List<Group> findAllByUserUrl(String url);
}
