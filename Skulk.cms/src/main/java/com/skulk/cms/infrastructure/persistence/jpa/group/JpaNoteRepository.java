package com.skulk.cms.infrastructure.persistence.jpa.group;

import com.skulk.cms.infrastructure.persistence.entity.group.NoteEntity;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaNoteRepository extends JpaRepository<@NonNull NoteEntity, @NonNull Long>, JpaSpecificationExecutor<@NonNull NoteEntity> {
	@NonNull
	public List<NoteEntity> findAllByGroupCode(String groupCode);
}
