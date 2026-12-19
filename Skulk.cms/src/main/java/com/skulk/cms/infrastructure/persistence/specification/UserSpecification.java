package com.skulk.cms.infrastructure.persistence.specification;

import com.skulk.cms.infrastructure.persistence.entity.UserEntity;
import com.skulk.cms.application.dto.user.UserFilterDto;
import jakarta.persistence.criteria.Predicate;
import lombok.NonNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class UserSpecification {
    public static Specification<@NonNull UserEntity> withFilter(UserFilterDto filter) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(filter.name())) {
                predicates.add(criteriaBuilder.like(root.get("name"), "%" + filter.name() + "%"));
            }

            if (StringUtils.hasText(filter.email())) {
                predicates.add(criteriaBuilder.like(root.get("email"), "%" + filter.email() + "%"));
            }

            if (filter.userType() != null) {
                predicates.add(criteriaBuilder.equal(root.get("userType"), filter.userType()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
