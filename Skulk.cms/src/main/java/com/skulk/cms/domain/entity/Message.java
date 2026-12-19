package com.skulk.cms.domain.entity;

import com.skulk.cms.domain.entity.group.Group;
import com.skulk.cms.domain.util.enums.ChannelType;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Builder(toBuilder = true, setterPrefix = "set")
@Value
public class Message {
    Long id;
    String content;
    Instant sentAt;
    User sender;
    User recipient;
    Group group;
    ChannelType channelType;
}
