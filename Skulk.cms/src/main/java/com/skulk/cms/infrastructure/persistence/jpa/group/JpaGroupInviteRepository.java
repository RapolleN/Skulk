package com.skulk.cms.infrastructure.persistence.jpa.group;

import com.skulk.cms.infrastructure.persistence.entity.group.GroupInviteEntity;
import com.skulk.cms.domain.entity.group.GroupInvite;
import com.skulk.cms.domain.util.enums.InviteStatus;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaGroupInviteRepository extends JpaRepository<@NonNull GroupInviteEntity, @NonNull Long>, JpaSpecificationExecutor<@NonNull GroupInviteEntity> {
    @Override
    @NonNull
    Page<@NonNull GroupInviteEntity> findAll(@NonNull Pageable pageable);

    @NonNull
    List<GroupInvite> findAllPendingByUserUrl(String url, InviteStatus inviteStatus);
}