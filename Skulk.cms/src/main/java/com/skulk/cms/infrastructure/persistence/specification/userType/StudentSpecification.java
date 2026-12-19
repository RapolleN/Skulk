package com.skulk.cms.infrastructure.persistence.specification.userType;

import com.skulk.cms.infrastructure.persistence.entity.userType.StudentEntity;
import com.skulk.cms.application.dto.userType.student.StudentFilterDto;
import jakarta.persistence.criteria.Predicate;
import lombok.NonNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class StudentSpecification {
    public static Specification<@NonNull StudentEntity> withFilter(StudentFilterDto filter) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.user() != null) {
                predicates.add(criteriaBuilder.equal(root.get("user").get("id"), filter.user().getId()));
            }

            if (StringUtils.hasText(filter.ra())) {
                predicates.add(criteriaBuilder.like(root.get("ra"), filter.ra()));
            }

            if (StringUtils.hasText(filter.course())) {
                predicates.add(criteriaBuilder.like(root.get("course"), "%" + filter.course() + "%"));
            }

            if (filter.period() != null) {
                predicates.add(criteriaBuilder.equal(root.get("period"), filter.period()));
            }

            if (filter.instituteId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("institute"), filter.instituteId()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
