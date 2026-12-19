package com.skulk.cms.infrastructure.persistence.jpa.group;

import com.skulk.cms.infrastructure.persistence.entity.group.TaskEntity;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaTaskRepository extends JpaRepository<@NonNull TaskEntity, @NonNull Long>, JpaSpecificationExecutor<@NonNull TaskEntity> {
	@NonNull
	List<TaskEntity> findAllByGroupCode(String groupCode);
}
