package com.skulk.cms.application.usecase.group;

import com.skulk.cms.infrastructure.persistence.GroupPersistenceAdapter;
import com.skulk.cms.infrastructure.persistence.NotePersistenceAdapter;
import com.skulk.cms.infrastructure.persistence.UserPersistenceAdapter;
import com.skulk.cms.application.dto.group.GroupMembersResponse;
import com.skulk.cms.application.dto.group.NoteRegisterDto;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.entity.group.Group;
import com.skulk.cms.domain.entity.group.Note;
import com.skulk.cms.domain.exceptions.AccessDeniedException;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import com.skulk.cms.domain.util.enums.NoteColors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NoteUsecase {
    private final NotePersistenceAdapter adapter;
    private final UserPersistenceAdapter userAdapter;
    private final GroupPersistenceAdapter groupAdapter;

    @Transactional(readOnly = true)
    public Note searchOrFail(Long id) {
        return adapter.findById(id).orElseThrow(() -> new EntityNotFoundException("Note was not found with this id!"));
    }

	@Transactional(readOnly = true)
	public List<Note> searchAllNotesByGroupCode(String code, String userUrl) {
        List<GroupMembersResponse> members = groupAdapter.findMemberByGroupCode(code);

        boolean isMember = members.stream()
                .anyMatch(member -> member.url().equals(userUrl));

        if (!isMember) {
            throw new AccessDeniedException("O usuário não possui permissão para acessar este grupo.");
        }
        return adapter.findAllByGroupCode(code);
    }

    @Transactional
    public Note save(NoteRegisterDto registerDto) {
        User creator = userAdapter.findByUrl(registerDto.userUrl()).orElseThrow(() -> new EntityNotFoundException("User was not found with this URL: " + registerDto.userUrl()));
        Group group = groupAdapter.findByCode(registerDto.groupCode()).orElseThrow(() -> new EntityNotFoundException("Group was not found with this CODE: " + registerDto.groupCode()));

        Note note = Note.builder()
                .setMessage(registerDto.message())
                .setColor(registerDto.color())
                .setUser(creator)
                .setGroupCode(group.getCode())
                .setGroup(group)
                .build();

        return adapter.save(note);
    }

    @Transactional
    public void deleteById(Long id, String code, String userUrl) {
        Note note = adapter.findById(id).orElseThrow(() -> new EntityNotFoundException("Note was not found with this id!"));


		boolean isTheLeader = groupAdapter.isUserLeader(userUrl, code);

		if (!isTheLeader && !note.getUser().getUrl().equals(userUrl)) {
			throw new AccessDeniedException("O usuário não possui permissão de líder para acessar este grupo.");
		}
        adapter.deleteById(id);
    }

    public Boolean canDeleteNote(Long id, String userUrl) {
        Note note = adapter.findById(id).orElseThrow(() -> new EntityNotFoundException("Note was not found with this id: " + id));

        boolean isLeader = groupAdapter.isUserLeader(userUrl, note.getGroupCode());
        boolean isOwner = note.getUser() != null && userUrl.equals(note.getUser().getUrl());

        return isLeader || isOwner;
    }

    public Note changeColor(Long id, NoteColors color, String url) {
        Note note = adapter.findById(id).orElseThrow(() -> new EntityNotFoundException("Note was not found with this id: " + id));

        boolean isLeader = groupAdapter.isUserLeader(url, note.getGroupCode());
        boolean isOwner = note.getUser() != null && note.getUser().getUrl().equals(url);

        if (!isLeader && !isOwner) throw new AccessDeniedException("This user cannot change the note color!");

        Note savedNote = note.toBuilder().setColor(color).build();
        return adapter.save(savedNote);
    }
}
