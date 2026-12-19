package com.skulk.cms.adapter.api;

import com.skulk.cms.application.dto.userType.institute.InstituteFilterDto;
import com.skulk.cms.application.dto.userType.institute.InstituteRegisterDto;
import com.skulk.cms.application.dto.userType.institute.InstituteUpdateDto;
import com.skulk.cms.application.usecase.userType.InstituteUsecase;
import com.skulk.cms.domain.entity.userType.Institute;
import jakarta.persistence.NamedEntityGraph;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/institutes")
@RequiredArgsConstructor
public class InstituteController {
    private final InstituteUsecase usecase;

    // GET /api/v1/institutes/name?name=
    @GetMapping("/name")
    public ResponseEntity<List<Institute>> searchAllByName(@RequestParam(name = "name") String name) {
        if (name == null || name.isBlank()) {
            return ResponseEntity.ok(List.of());
        }
        return ResponseEntity.ok(usecase.searchAllByName(name));
    }

    @GetMapping("/{id}")
    public ResponseEntity<@NonNull Institute> searchById(@PathVariable Long id) {
        return ResponseEntity.ok(usecase.searchOrFail(id));
    }

    @GetMapping("/cnpj/{cnpj}")
    public ResponseEntity<@NonNull Institute> searchByCnpj(@PathVariable String cnpj) {
        return ResponseEntity.ok(usecase.searchByCnpj(cnpj));
    }

    @GetMapping("/user/byId/{userId}")
    public ResponseEntity<@NonNull Institute> searchByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(usecase.searchByUserId(userId));
    }

    @GetMapping("/user/{url}")
    public ResponseEntity<@NonNull Institute> searchByUserUrl(@PathVariable String url) {
        return ResponseEntity.ok(usecase.searchByUserUrl(url));
    }

    @GetMapping
    public ResponseEntity<@NonNull Page<@NonNull Institute>> searchWithFilter(InstituteFilterDto filterDto) {
        return ResponseEntity.ok(usecase.searchWithFilter(filterDto));
    }

    @PostMapping
    public ResponseEntity<@NonNull Institute> create(@RequestBody @Valid InstituteRegisterDto registerDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usecase.save(registerDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<@NonNull Institute> update(@PathVariable Long id, @RequestBody @Valid InstituteUpdateDto updateDto) {
        if (!id.equals(updateDto.id())) {
            throw new IllegalArgumentException("Path id does not match body id.");
        }
        return ResponseEntity.ok(usecase.update(updateDto));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        usecase.deleteById(id);
    }
}
