package com.skulk.cms.infrastructure.persistence;

import com.skulk.cms.infrastructure.persistence.entity.group.TaskEntity;
import com.skulk.cms.infrastructure.persistence.jpa.group.JpaTaskRepository;
import com.skulk.cms.infrastructure.persistence.mapper.group.TaskPersistenceMapper;
import com.skulk.cms.domain.entity.group.Task;
import com.skulk.cms.domain.repository.group.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TaskPersistenceAdapter implements TaskRepository {
    private final JpaTaskRepository jpaRepository;
    private final TaskPersistenceMapper mapper;

    @Override
    @Transactional
    public Task save(Task task) {
        TaskEntity entity = mapper.toEntity(task);
        TaskEntity savedEntity = jpaRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Task> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

	@Override
	@Transactional(readOnly = true)
	public List<Task> findAllByGroupCode(String groupCode) {
		return mapper.toDomainList(jpaRepository.findAllByGroupCode(groupCode));
	}

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
