package com.skulk.cms.adapter.api;

import com.skulk.cms.application.dto.userType.teacher.TeacherFilterDto;
import com.skulk.cms.application.dto.userType.teacher.TeacherRegisterDto;
import com.skulk.cms.application.dto.userType.teacher.TeacherUpdateDto;
import com.skulk.cms.application.usecase.userType.TeacherUsecase;
import com.skulk.cms.domain.entity.userType.Teacher;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/teachers")
@RequiredArgsConstructor
public class TeacherController {
    private final TeacherUsecase usecase;

    @GetMapping("/{id}")
    public ResponseEntity<@NonNull Teacher> searchById(@PathVariable Long id) {
        return ResponseEntity.ok(usecase.searchOrFail(id));
    }

    @GetMapping("/registration/{registration}")
    public ResponseEntity<@NonNull Teacher> searchByRegistration(@PathVariable String registration) {
        return ResponseEntity.ok(usecase.searchByRegistration(registration));
    }

    @GetMapping("/user/byId/{userId}")
    public ResponseEntity<@NonNull Teacher> searchByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(usecase.searchByUserId(userId));
    }

    @GetMapping("/user/{url}")
    public ResponseEntity<Teacher> searchByUserUrl(@PathVariable String url) {
        return ResponseEntity.ok(usecase.searchByUserUrl(url));
    }

    @GetMapping
    public ResponseEntity<@NonNull Page<@NonNull Teacher>> searchWithFilter(TeacherFilterDto filterDto) {
        return ResponseEntity.ok(usecase.searchWithFilter(filterDto));
    }

    @PostMapping
    public ResponseEntity<@NonNull Teacher> create(@RequestBody @Valid TeacherRegisterDto registerDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usecase.save(registerDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<@NonNull Teacher> update(@PathVariable Long id, @RequestBody @Valid TeacherUpdateDto updateDto) {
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
