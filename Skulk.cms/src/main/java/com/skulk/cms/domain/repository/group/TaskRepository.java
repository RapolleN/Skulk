package com.skulk.cms.domain.repository.group;

import com.skulk.cms.domain.entity.group.Task;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    Task save(Task task);

    Optional<Task> findById(Long id);

	List<Task> findAllByGroupCode(String groupCode);


    void deleteById(Long id);
}
