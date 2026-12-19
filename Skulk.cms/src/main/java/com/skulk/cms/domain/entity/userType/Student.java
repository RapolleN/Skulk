package com.skulk.cms.domain.entity.userType;

import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.util.enums.StudentPeriod;
import lombok.Builder;
import lombok.Value;

@Builder(toBuilder = true, setterPrefix = "set")
@Value
public class Student {
    Long id;
    User userId;
    String ra;
    String course;
    StudentPeriod period;
    Institute institute;
}
