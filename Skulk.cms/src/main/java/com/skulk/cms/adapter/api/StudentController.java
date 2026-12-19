package com.skulk.cms.adapter.api;

import com.skulk.cms.application.dto.userType.student.StudentFilterDto;
import com.skulk.cms.application.dto.userType.student.StudentRegisterDto;
import com.skulk.cms.application.dto.userType.student.StudentUpdateDto;
import com.skulk.cms.application.usecase.userType.StudentUsecase;
import com.skulk.cms.domain.entity.userType.Student;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
public class StudentController {
    private final StudentUsecase usecase;

    @GetMapping("/{id}")
    public ResponseEntity<@NonNull Student> searchById(@PathVariable Long id) {
        return ResponseEntity.ok(usecase.searchOrFail(id));
    }

    @GetMapping("/ra/{ra}")
    public ResponseEntity<@NonNull Student> searchByRa(@PathVariable String ra) {
        return ResponseEntity.ok(usecase.searchByRa(ra));
    }

    @GetMapping("/user/byId/{userId}")
    public ResponseEntity<@NonNull Student> searchByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(usecase.searchByUserId(userId));
    }

    @GetMapping("/user/{url}")
    public ResponseEntity<Student> searchByUrl(@PathVariable String url) {
        return ResponseEntity.ok(usecase.searchByUserUrl(url));
    }

    @GetMapping
    public ResponseEntity<@NonNull Page<@NonNull Student>> searchWithFilter(StudentFilterDto filterDto) {
        return ResponseEntity.ok(usecase.searchWithFilter(filterDto));
    }

    @PostMapping
    public ResponseEntity<@NonNull Student> create(@RequestBody @Valid StudentRegisterDto registerDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usecase.save(registerDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<@NonNull Student> update(@PathVariable Long id, @RequestBody @Valid StudentUpdateDto updateDto) {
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
