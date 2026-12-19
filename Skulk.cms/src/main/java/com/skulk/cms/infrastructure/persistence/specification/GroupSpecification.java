package com.skulk.cms.infrastructure.persistence.specification;

import com.skulk.cms.infrastructure.persistence.entity.group.GroupEntity;
import com.skulk.cms.application.dto.group.GroupFilterDto;
import jakarta.persistence.criteria.Predicate;
import lombok.NonNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class GroupSpecification {
    public static Specification<@NonNull GroupEntity> withFilter(GroupFilterDto filter) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(filter.tccName())) {
                predicates.add(criteriaBuilder.like(root.get("tccName"), "%" + filter.tccName() + "%"));
            }

            if (StringUtils.hasText(filter.code())) {
                predicates.add(criteriaBuilder.like(root.get("code"), filter.code()));
            }

            if (StringUtils.hasText(filter.themeTCC())) {
                predicates.add(criteriaBuilder.like(root.get("themeTcc"), "%" + filter.themeTCC() + "%"));
            }

            if (StringUtils.hasText(filter.summary())) {
                predicates.add(criteriaBuilder.like(root.get("summary"), "%" + filter.summary() + "%"));
            }

            if (filter.formationDate() != null) {
                predicates.add(criteriaBuilder.equal(root.get("formationDate"), filter.formationDate()));
            }

            if (filter.membersNum() != null) {
                predicates.add(criteriaBuilder.equal(root.get("membersNum"), filter.membersNum()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<@NonNull GroupEntity> searchFilter(String userUrl, String search) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(criteriaBuilder.equal(
                    root.join("members").get("url"), userUrl
            ));

            if (StringUtils.hasText(search)) {
                String searchPattern = "%" + search.toLowerCase() + "%";

                Predicate tccNameLike = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("tccName")),
                        searchPattern
                );

                Predicate themeTccLike = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("themeTcc")),
                        searchPattern
                );

                predicates.add(criteriaBuilder.or(tccNameLike, themeTccLike));
            }

            query.distinct(true);

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
