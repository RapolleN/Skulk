package com.skulk.cms.infrastructure.persistence.mapper.userType;

import com.skulk.cms.infrastructure.persistence.entity.userType.TeacherEntity;
import com.skulk.cms.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.skulk.cms.domain.entity.userType.Teacher;
import com.skulk.cms.domain.exceptions.DomainNotFoundException;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TeacherPersistenceMapper {
    private final UserPersistenceMapper userMapper;
    private final InstitutePersistenceMapper instituteMapper;

    public TeacherEntity toEntity(Teacher domain) {
        if (domain == null) throw new DomainNotFoundException("Domain from Teacher was not found!");

        TeacherEntity entity = new TeacherEntity();
        if (domain.getId() != null && domain.getId() > 0) {
            entity.setId(domain.getId());
        }
        entity.setArea(domain.getArea());
        entity.setRegistration(domain.getRegistration());
        entity.setUser(userMapper.toEntityReference(domain.getUserId()));

        if (domain.getInstitute() != null && domain.getInstitute().getId() != null) {
            entity.setInstitute(instituteMapper.toEntityReference(domain.getInstitute()));
        } else {
            entity.setInstitute(null);
        }

        return entity;
    }

    public Teacher toDomain(TeacherEntity entity) {
        if (entity == null) throw new EntityNotFoundException("Entity from Teacher was not found!");

        return Teacher.builder()
                .setId(entity.getId())
                .setArea(entity.getArea())
                .setRegistration(entity.getRegistration())
                .setUserId(userMapper.toDomain(entity.getUser()))
                .setInstitute(entity.getInstitute() != null
                        ? instituteMapper.toDomain(entity.getInstitute())
                        : null)
                .build();
    }
}
