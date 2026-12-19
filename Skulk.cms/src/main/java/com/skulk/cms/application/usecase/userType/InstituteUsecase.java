package com.skulk.cms.application.usecase.userType;

import com.skulk.cms.infrastructure.persistence.InstitutePersistenceAdapter;
import com.skulk.cms.application.dto.userType.institute.InstituteFilterDto;
import com.skulk.cms.application.dto.userType.institute.InstituteRegisterDto;
import com.skulk.cms.application.dto.userType.institute.InstituteUpdateDto;
import com.skulk.cms.domain.entity.userType.Institute;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InstituteUsecase {
    private final InstitutePersistenceAdapter adapter;

    @Transactional(readOnly = true)
    public Institute searchOrFail(Long id) {
        return adapter.findById(id).orElseThrow(() -> new EntityNotFoundException("Institute not found with this id!"));
    }

    @Transactional(readOnly = true)
    public Optional<Institute> searchByName(String name) {
        return adapter.findByName(name);
    }

    @Transactional(readOnly = true)
    public List<Institute> searchAllByName(String name) {
        return adapter.findAllByName(name);
    }

    @Transactional(readOnly = true)
    public Institute searchByCnpj(String cnpj) {
        return adapter.findByCnpj(cnpj).orElseThrow(() -> new EntityNotFoundException("Institute not found with this CNPJ!"));
    }

    @Transactional(readOnly = true)
    public Institute searchByUserId(Long userId) {
        return adapter.findByUserId(userId).orElseThrow(() -> new EntityNotFoundException("Institute not found with this User!"));
    }

    @Transactional(readOnly = true)
    public Institute searchByUserUrl(String url) {
        return adapter.findByUserUrl(url).orElseThrow(() -> new EntityNotFoundException("Institute not found with this url!"));
    }

    @Transactional(readOnly = true)
    public Page<@NonNull Institute> searchWithFilter(InstituteFilterDto filterDto) {
        return adapter.findAll(filterDto);
    }

    @Transactional
    public Institute save(InstituteRegisterDto inputDto) {
        Institute institute = Institute.builder()
                .setOfficialAddress(inputDto.officialAddress())
                .setCnpj(inputDto.cnpj())
                .setName(inputDto.unitName())
                .setUserId(inputDto.user())
                .build();

        return adapter.save(institute);
    }

    @Transactional
    public Institute update(InstituteUpdateDto updateDto) {
        Institute institute = adapter.findById(updateDto.id()).orElseThrow(() -> new EntityNotFoundException("Institute not found with this id!"));

        Institute.InstituteBuilder instituteBuilder = institute.toBuilder();

        if (StringUtils.hasText(updateDto.cnpj())) {
            instituteBuilder.setCnpj(updateDto.cnpj());
        }

        if (StringUtils.hasText(updateDto.unitName())) {
            instituteBuilder.setName(updateDto.unitName());
        }

        if (StringUtils.hasText(updateDto.officialAddress())) {
            instituteBuilder.setOfficialAddress(updateDto.officialAddress());
        }

        return adapter.save(instituteBuilder.build());
    }

    @Transactional
    public void deleteById(Long id) {
        if (adapter.findById(id).isEmpty()) {
            throw new EntityNotFoundException("Institute not found with this id!");
        }
        adapter.deleteById(id);
    }
}
