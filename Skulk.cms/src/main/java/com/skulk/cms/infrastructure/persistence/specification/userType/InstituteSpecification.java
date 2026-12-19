package com.skulk.cms.infrastructure.persistence.specification.userType;

import com.skulk.cms.infrastructure.persistence.entity.userType.InstituteEntity;
import com.skulk.cms.application.dto.userType.institute.InstituteFilterDto;
import jakarta.persistence.criteria.Predicate;
import lombok.NonNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class InstituteSpecification {
    public static Specification<@NonNull InstituteEntity> withFilter(InstituteFilterDto filterDto) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filterDto.userId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("user").get("id"), filterDto.userId().getId()));
            }

            if (StringUtils.hasText(filterDto.cnpj())) {
                predicates.add(criteriaBuilder.like(root.get("cnpj"), filterDto.cnpj()));
            }

            if (StringUtils.hasText(filterDto.unitName())) {
                predicates.add(criteriaBuilder.like(root.get("unitName"), "%" + filterDto.unitName() + "%"));
            }

            if (StringUtils.hasText(filterDto.officialAddress())) {
                predicates.add(criteriaBuilder.like(root.get("officialAddress"), "%" + filterDto.officialAddress() + "%"));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
