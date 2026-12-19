package com.skulk.cms.infrastructure.persistence.specification.userType;

import com.skulk.cms.infrastructure.persistence.entity.userType.TeacherEntity;
import com.skulk.cms.application.dto.userType.teacher.TeacherFilterDto;
import jakarta.persistence.criteria.Predicate;
import lombok.NonNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class TeacherSpecification {
    public static Specification<@NonNull TeacherEntity> withFilter(TeacherFilterDto filter) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.user() != null) {
                predicates.add(criteriaBuilder.equal(root.get("user").get("id"), filter.user().getId()));
            }

            if (StringUtils.hasText(filter.registration())) {
                predicates.add(criteriaBuilder.like(root.get("registration"), filter.registration()));
            }

            if (StringUtils.hasText(filter.area())) {
                predicates.add(criteriaBuilder.like(root.get("area"), "%" + filter.area() + "%"));
            }

            if (filter.instituteId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("institute"), filter.instituteId()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
