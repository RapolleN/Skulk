package com.skulk.cms.domain.entity.userType;

import com.skulk.cms.domain.entity.User;
import lombok.Builder;
import lombok.Value;

@Builder(toBuilder = true, setterPrefix = "set")
@Value
public class Teacher {
    Long id;
    User userId;
    String registration;
    String area;
    Institute institute;
}