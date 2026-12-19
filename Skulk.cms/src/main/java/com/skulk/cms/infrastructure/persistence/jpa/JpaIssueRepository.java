package com.skulk.cms.infrastructure.persistence.jpa;

import com.skulk.cms.infrastructure.persistence.entity.IssueEntity;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface JpaIssueRepository extends JpaRepository<@NonNull IssueEntity, @NonNull Long>, JpaSpecificationExecutor<@NonNull IssueEntity> {
    @Override
    @NonNull
    Page<@NonNull IssueEntity> findAll(@NonNull Pageable pageable);

    List<IssueEntity> findByAuthor_Id(Long authorId);

    List<IssueEntity> findByGroup_Id(Long groupId);

    @Query("""
            select i from IssueEntity i
            left join i.group g
            left join g.leader l
            where i.limitDate >= :from
              and i.limitDate < :to
              and (
                    (g is null and i.author.url = :userUrl)
                 or (g is not null and (
                        l.url = :userUrl
                        or exists (select 1 from g.members m where m.url = :userUrl)
                    ))
              )
            order by i.limitDate asc
            """)
    List<IssueEntity> findCalendarEvents(@Param("userUrl") String userUrl,
                                         @Param("from") Instant from,
                                         @Param("to") Instant to);
}
