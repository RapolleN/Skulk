package com.skulk.cms.infrastructure.persistence.specification;

import com.skulk.cms.infrastructure.persistence.entity.IssueEntity;
import com.skulk.cms.application.dto.issue.IssueFilterDto;
import jakarta.persistence.criteria.Predicate;
import lombok.NonNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class IssueSpecification {
    public static Specification<@NonNull IssueEntity> withFilter(IssueFilterDto filterDto) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(filterDto.title())) {
                predicates.add(criteriaBuilder.like(root.get("title"), "%" + filterDto.title() + "%"));
            }

            if (StringUtils.hasText(filterDto.description())) {
                predicates.add(criteriaBuilder.like(root.get("description"), "%" + filterDto.description() + "%"));
            }

            if (filterDto.limitDate() != null) {
                predicates.add(criteriaBuilder.equal(root.get("limitDate"), filterDto.limitDate()));
            }

            if (filterDto.group() != null) {
                predicates.add(criteriaBuilder.equal(root.get("group").get("id"), filterDto.group().getId()));
            }

            if (filterDto.author() != null) {
                predicates.add(criteriaBuilder.equal(root.get("author").get("id"), filterDto.author().getId()));
            }

            if (filterDto.visibility() != null) {
                predicates.add(criteriaBuilder.equal(root.get("visibility"), filterDto.visibility()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
