package com.skulk.cms.infrastructure.persistence;

import com.skulk.cms.infrastructure.persistence.entity.group.NoteEntity;
import com.skulk.cms.infrastructure.persistence.jpa.group.JpaNoteRepository;
import com.skulk.cms.infrastructure.persistence.mapper.group.NotePersistenceMapper;
import com.skulk.cms.domain.entity.group.Note;
import com.skulk.cms.domain.repository.group.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.List;

@Component
@RequiredArgsConstructor
public class NotePersistenceAdapter implements NoteRepository {
    private final JpaNoteRepository jpaRepository;
    private final NotePersistenceMapper mapper;

    @Override
    @Transactional
    public Note save(Note note) {
        NoteEntity entity = mapper.toEntity(note);
        NoteEntity savedEntity = jpaRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

	@Override
	@Transactional(readOnly = true)
	public List<Note> findAllByGroupCode(String code) {
		return mapper.toDomainList(jpaRepository.findAllByGroupCode(code));
	}

    @Override
    @Transactional(readOnly = true)
    public Optional<Note> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
