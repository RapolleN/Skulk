package com.skulk.cms.application.dto.userType.institute;

public record InstituteUpdateDto(
        Long id,
        String cnpj,
        String unitName,
        String officialAddress
) {
}
