package com.skulk.cms.domain.repository.group;

import com.skulk.cms.application.dto.group.InviteFilterDto;
import com.skulk.cms.domain.entity.group.GroupInvite;
import com.skulk.cms.domain.util.enums.InviteStatus;
import lombok.NonNull;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface GroupInviteRepository {
    GroupInvite save(GroupInvite issue);

    Optional<GroupInvite> findById(Long id);

    void deleteById(Long id);

    Page<@NonNull GroupInvite> findAll(InviteFilterDto filterDto);

    List<GroupInvite> findAllPendingByUserUrl(String url, InviteStatus inviteStatus);
}
