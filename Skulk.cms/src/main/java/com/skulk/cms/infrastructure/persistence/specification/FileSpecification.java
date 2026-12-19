package com.skulk.cms.infrastructure.persistence.specification;

import com.skulk.cms.infrastructure.persistence.entity.FileEntity;
import com.skulk.cms.application.dto.file.FileFilterDto;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.NonNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class FileSpecification {
    public static Specification<@NonNull FileEntity> withFilter(FileFilterDto filter) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(filter.fileName())) {
                predicates.add(criteriaBuilder.like(root.get("fileName"), "%" + filter.fileName() + "%"));
            }

            if (StringUtils.hasText(filter.path())) {
                predicates.add(criteriaBuilder.like(root.get("path"), "%" + filter.path() + "%"));
            }

            if (StringUtils.hasText(filter.version())) {
                predicates.add(criteriaBuilder.like(root.get("version"), filter.version()));
            }

            if (StringUtils.hasText(filter.tccUrl())) {
                predicates.add(criteriaBuilder.equal(root.get("group").get("tccUrl"), filter.tccUrl()));
            }

            if (StringUtils.hasText(filter.userUrl())) {
                predicates.add(criteriaBuilder.equal(root.get("author").get("url"), filter.userUrl()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<FileEntity> withUserFiles(Long loggedUserId, Long targetUserId) {
        return (root, query, criteriaBuilder) -> {
            Predicate sentByMe = criteriaBuilder.and(
                    criteriaBuilder.equal(root.get("author").get("id"), loggedUserId),
                    criteriaBuilder.equal(root.get("receiver").get("id"), targetUserId)
            );

            Predicate sentToMe = criteriaBuilder.and(
                    criteriaBuilder.equal(root.get("author").get("id"), targetUserId),
                    criteriaBuilder.equal(root.get("receiver").get("id"), loggedUserId)
            );

            return criteriaBuilder.or(sentByMe, sentToMe);
        };
    }

    public  static Specification<FileEntity> isLatestVersion() {
        return ((root, query, criteriaBuilder) -> {
            Subquery<Integer> subquery = query.subquery(Integer.class);
            Root<FileEntity> subRoot = subquery.from(FileEntity.class);

            subquery.select(criteriaBuilder.max(subRoot.get("version")))
                    .where(criteriaBuilder.equal(subRoot.get("code"), root.get("code")));

            return criteriaBuilder.equal(root.get("version"), subquery);
        });
    }
}
