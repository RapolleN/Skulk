package com.skulk.cms.domain.repository.group;

import com.skulk.cms.domain.entity.group.Note;

import java.util.Optional;
import java.util.List;

public interface NoteRepository {
    Note save(Note note);
    Optional<Note> findById(Long id);
    void deleteById(Long id);
	List<Note> findAllByGroupCode(String groupCode);
}
