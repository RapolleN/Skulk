package com.skulk.cms.domain.entity.group;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.util.enums.InviteStatus;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Builder(toBuilder = true, setterPrefix = "set")
@Value
public class GroupInvite {
    Long id;
    Group group;
    User user;
    InviteStatus status;
    Instant createdAt = Instant.now();

    @JsonCreator
    public  GroupInvite(
            @JsonProperty("id") Long id,
            @JsonProperty("group") Group group,
            @JsonProperty("user") User user,
            @JsonProperty("status") InviteStatus status
    ) {
        this.id = id;
        this.group = group;
        this.user = user;
        this.status = status;
    }
}
