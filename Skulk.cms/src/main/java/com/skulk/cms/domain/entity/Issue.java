package com.skulk.cms.domain.entity;

import com.skulk.cms.domain.entity.group.Group;
import com.skulk.cms.domain.util.enums.Visibility;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Builder(toBuilder = true, setterPrefix = "set")
@Value
public class Issue {
    Long id;
    String title;
    String description;
    String color;
    Instant limitDate;
    Group groupId;
    User authorId;
    Visibility visibility;
}
