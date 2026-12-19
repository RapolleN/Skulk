package com.skulk.cms.application.dto.issue;

import com.skulk.cms.domain.entity.group.Group;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.util.enums.EventColor;
import com.skulk.cms.domain.util.enums.Visibility;

import java.time.Instant;

public record IssueRegisterDto(
        String title,
        String description,
        Instant limitDate,
        Group group,
        User author,
        Visibility visibility,
        EventColor color
){
}
