package com.skulk.cms.application.usecase.group;

import com.skulk.cms.infrastructure.persistence.GroupInvitePersistenceAdapter;
import com.skulk.cms.infrastructure.persistence.GroupPersistenceAdapter;
import com.skulk.cms.infrastructure.persistence.UserPersistenceAdapter;
import com.skulk.cms.application.dto.group.InviteFilterDto;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.entity.group.Group;
import com.skulk.cms.domain.entity.group.GroupInvite;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import com.skulk.cms.domain.exceptions.IllegalStateException;
import com.skulk.cms.domain.util.enums.InviteStatus;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GroupInviteUsecase {
    private final GroupInvitePersistenceAdapter adapter;
    private final GroupPersistenceAdapter groupAdapter;
    private final UserPersistenceAdapter userAdapter;
    
    @Transactional(readOnly = true)
    public GroupInvite searchOrFail(Long id) {
        return adapter.findById(id).orElseThrow(() -> new EntityNotFoundException("Invite was not found with this id."));
    }
    
    @Transactional(readOnly = true)
    public Page<@NonNull GroupInvite> searchWithFilter(InviteFilterDto filterDto) {
        return adapter.findAll(filterDto);
    }

    @Transactional(readOnly = true)
    public List<GroupInvite> searchUserPendingInvites(String url) {
        return adapter.findAllPendingByUserUrl(url, InviteStatus.PENDING);
    }

    @Transactional
    public void respondInvite(Long inviteId, boolean accept) {
        GroupInvite invite = adapter.findById(inviteId).orElseThrow(() -> new EntityNotFoundException("Invite was not found with this id."));

        if (invite.getStatus() != InviteStatus.PENDING) {
            throw new IllegalStateException("Invite is no longer pending.");
        }

        if (accept) {
            invite = invite.toBuilder()
                    .setStatus(InviteStatus.ACCEPTED)
                    .build();

            Group group = invite.getGroup();
            group.getMembers().add(invite.getUser());
            groupAdapter.save(group);
        } else  {
            invite = invite.toBuilder()
                    .setStatus(InviteStatus.REJECTED)
                    .build();
        }

        adapter.save(invite);
    }
    
    @Transactional
    public void sendInvite(String groupCode, String userUrl) {
        Group group = groupAdapter.findByCode(groupCode).orElseThrow(() -> new EntityNotFoundException("Group was not found with this code."));

        User user = userAdapter.findByUrl(userUrl).orElseThrow(() -> new EntityNotFoundException("User was not found with this url."));

        GroupInvite invite = GroupInvite.builder()
                .setGroup(group)
                .setUser(user)
                .setStatus(InviteStatus.PENDING)
                .build();

        adapter.save(invite);
    }
}
