package com.skulk.cms.application.usecase.group;

import com.skulk.cms.infrastructure.persistence.GroupPersistenceAdapter;
import com.skulk.cms.infrastructure.persistence.TaskPersistenceAdapter;
import com.skulk.cms.infrastructure.persistence.UserPersistenceAdapter;
import com.skulk.cms.application.dto.group.GroupMembersResponse;
import com.skulk.cms.application.dto.group.TaskRegisterDto;
import com.skulk.cms.application.dto.group.TaskStatusDto;
import com.skulk.cms.application.dto.group.TaskUpdateDto;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.entity.group.Group;
import com.skulk.cms.domain.entity.group.Task;
import com.skulk.cms.domain.exceptions.AccessDeniedException;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import com.skulk.cms.domain.exceptions.IllegalArgumentException;
import com.skulk.cms.domain.util.enums.TaskStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskUsecase {
    private final TaskPersistenceAdapter adapter;
    private final UserPersistenceAdapter userAdapter;
    private final GroupPersistenceAdapter groupAdapter;

    @Transactional(readOnly = true)
    public Task searchOrFail(Long id) {
        return adapter.findById(id).orElseThrow(() -> new EntityNotFoundException("Task was not found with this id!"));
    }

	@Transactional(readOnly = true)
    public List<Task> searchAllTasksByGroupCode(String groupCode, String userUrl) {
        User currentUser = userAdapter.findByUrl(userUrl).orElseThrow(() -> new EntityNotFoundException("User was not found with this url: " + userUrl));
        List<GroupMembersResponse> members = groupAdapter.findMemberByGroupCode(groupCode);

        boolean isMember = members.stream()
                .anyMatch(member -> member.url().equals(currentUser.getUrl()));

        if (!isMember) {
            throw new AccessDeniedException("O usuário não possui permissão para acessar este grupo.");
        }
        return adapter.findAllByGroupCode(groupCode);
    }

    @Transactional(readOnly = true)
    public Boolean canUserEdit(Long id, String userUrl) {
        Task task = adapter.findById(id).orElseThrow(() -> new EntityNotFoundException("Task was not found with this id: " + id));

        boolean isLeader = groupAdapter.isUserLeader(userUrl, task.getGroupCode());

        boolean isOwner = task.getUser() != null && userUrl.equals(task.getUser().getUrl());

        return isLeader || isOwner;
    }

    @Transactional
    public Task save(TaskRegisterDto registerDto) {
        User creator = userAdapter.findByUrl(registerDto.userUrl()).orElseThrow(() -> new EntityNotFoundException("User was not found with this URL: " + registerDto.userUrl()));
        Group group = groupAdapter.findByCode(registerDto.groupCode()).orElseThrow(() -> new EntityNotFoundException("Group was not found with this CODE: " + registerDto.groupCode()));

        Task task = Task.builder()
                .setTask(registerDto.task())
                .setGroup(group)
                .setGroupCode(group.getCode())
                .setUser(creator)
                .setStatus(TaskStatus.UNMARKED)
                .build();

        return adapter.save(task);
    }

    @Transactional
    public void deleteById(Long id, String code, String userUrl) {
        Task task = adapter.findById(id).orElseThrow(() -> new EntityNotFoundException("Task was not found with this id!"));

		boolean isTheLeader = groupAdapter.isUserLeader(userUrl, code);

		if (!isTheLeader && !task.getUser().getUrl().equals(userUrl)) {
			throw new AccessDeniedException("The User doesn't have permission!");
		}
        adapter.deleteById(id);
    }

	@Transactional
	public Task update(TaskUpdateDto updateDto, String userUrl) {
		Task task = adapter.findById(updateDto.id()).orElseThrow(() -> new EntityNotFoundException("Task was not found with this id: " + updateDto.id()));

        boolean isTheLeader = groupAdapter.isUserLeader(task.getUser().getUrl(), task.getGroupCode());

        if (!isTheLeader && !task.getUser().getUrl().equals(userUrl)) throw new AccessDeniedException("The User doesn't have permission!");

        if (!StringUtils.hasText(updateDto.task())) throw new IllegalArgumentException("Task cant be null or blank.");

        Task updatedTask = task.toBuilder().setTask(updateDto.task()).build();

		return adapter.save(updatedTask);
	}

    public Boolean updateStatus(@Valid TaskStatusDto statusDto) {
        Task task = adapter.findById(statusDto.id()).orElseThrow(() -> new EntityNotFoundException("Task was not found with this id: " + statusDto.id()));

        Task updatedTask = task.toBuilder()
                .setStatus(statusDto.newStatus())
                .build();

        Task savedTask = adapter.save(updatedTask);
        return savedTask != null;
    }
}
