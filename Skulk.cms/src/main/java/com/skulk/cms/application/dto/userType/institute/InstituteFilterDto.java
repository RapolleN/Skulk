package com.skulk.cms.application.dto.userType.institute;

import com.skulk.cms.domain.entity.User;

public record InstituteFilterDto(User userId, String cnpj, String unitName, String officialAddress, Integer page, Integer size) {
}
