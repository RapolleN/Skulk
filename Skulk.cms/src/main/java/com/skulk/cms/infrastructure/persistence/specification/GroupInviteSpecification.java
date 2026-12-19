package com.skulk.cms.infrastructure.persistence.specification;

import com.skulk.cms.infrastructure.persistence.entity.group.GroupInviteEntity;
import com.skulk.cms.application.dto.group.InviteFilterDto;
import jakarta.persistence.criteria.Predicate;
import lombok.NonNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class GroupInviteSpecification {
    public static Specification<@NonNull GroupInviteEntity> withFilter(InviteFilterDto filter) {
        return ((root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.groupId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("group"), filter.groupId()));
            }

            if (StringUtils.hasText(filter.groupCode())) {
                predicates.add(criteriaBuilder.equal(
                        root.join("group").get("code"),
                        filter.groupCode()
                ));
            }

            if (filter.userId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("user"), filter.userId()));
            }

            if (StringUtils.hasText(filter.userUrl())) {
                predicates.add(criteriaBuilder.equal(
                        root.join("user").get("url"),
                        filter.userUrl()
                ));
            }

            if (filter.status() != null) {
                predicates.add(criteriaBuilder.like(root.get("status"), filter.status()));
            }

            if (filter.createdAt() != null) {
                predicates.add(criteriaBuilder.equal(root.get("createdAt"), filter.createdAt()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        });
    }
}
