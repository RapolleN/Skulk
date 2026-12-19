package com.skulk.cms.infrastructure.persistence.mapper.userType;

import com.skulk.cms.infrastructure.persistence.entity.userType.StudentEntity;
import com.skulk.cms.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.skulk.cms.domain.entity.userType.Student;
import com.skulk.cms.domain.exceptions.DomainNotFoundException;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StudentPersistenceMapper {
    private final UserPersistenceMapper userMapper;
    private final InstitutePersistenceMapper instituteMapper;

    public StudentEntity toEntity(Student domain) {
        if (domain == null) throw new DomainNotFoundException("Domain from Student was not found!");

        StudentEntity entity = new StudentEntity();
        if (domain.getId() != null && domain.getId() > 0) {
            entity.setId(domain.getId());
        }
        entity.setRa(domain.getRa());
        entity.setUser(userMapper.toEntityReference(domain.getUserId()));
        entity.setCourse(domain.getCourse());
        entity.setPeriod(domain.getPeriod());

        if (domain.getInstitute() != null && domain.getInstitute().getId() != null) {
            entity.setInstituteEntity(instituteMapper.toEntityReference(domain.getInstitute()));
        } else {
            entity.setInstituteEntity(null);
        }

        return entity;
    }

    public Student toDomain(StudentEntity entity) {
        if (entity == null) throw new EntityNotFoundException("Entity from Student was not found!");

        return Student.builder()
                .setId(entity.getId())
                .setRa(entity.getRa())
                .setUserId(userMapper.toDomain(entity.getUser()))
                .setCourse(entity.getCourse())
                .setPeriod(entity.getPeriod())
                .setInstitute(entity.getInstituteEntity() != null
                        ? instituteMapper.toDomain(entity.getInstituteEntity())
                        : null)
                .build();
    }
}
