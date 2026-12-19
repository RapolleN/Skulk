package com.skulk.cms.adapter.api;

import com.skulk.cms.adapter.security.EncryptorService;
import com.skulk.cms.application.dto.user.*;
import com.skulk.cms.application.usecase.UpdateProfilePictureUseCase;
import com.skulk.cms.application.usecase.UserUsecase;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping(value = "/api/v1/users")
@RequiredArgsConstructor
public class UserController {
    private final UserUsecase usecase;
    private final EncryptorService encryptor;
    private final UpdateProfilePictureUseCase profileUsecase;

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getName())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuário não autenticado.");
        }

        try {
            String userUrl = authentication.getName();
            User user = usecase.searchByUrl(userUrl);

            return ResponseEntity.ok(toResponse(user));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erro interno: " + e.getMessage());
        }
    }

    @GetMapping("/byId/{id}")
    public ResponseEntity<@NonNull UserResponseDto> searchById(@PathVariable Long id) {
        return ResponseEntity.ok(toResponse(usecase.searchOrFail(id)));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<@NonNull UserResponseDto> searchByEmail(@PathVariable String email) {
        return ResponseEntity.ok(toResponse(usecase.searchByEmail(email)));
    }

    @GetMapping("/{url}")
    public ResponseEntity<UserResponseDto> searchByUrl(@PathVariable String url) {
        return ResponseEntity.ok(toResponse(usecase.searchByUrl(url)));
    }

    @PostMapping
    public ResponseEntity<@NonNull UserResponseDto> create(@RequestBody @Valid UserRegisterDto user) {
        User savedUser = usecase.save(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(savedUser));
    }

    @PostMapping("/{url}/picture")
    public ResponseEntity<ProfilePictureResponse> uploadPicture(
            @PathVariable("url") String url,
            @RequestParam("file") MultipartFile file) throws IOException {

        ProfilePictureResponse response = profileUsecase.execute(url, file);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{url}")
    public ResponseEntity<@NonNull UserResponseDto> update(
            @PathVariable String url,
            @RequestBody @Valid UserUpdateDto updateDto,
            Authentication authentication
    ) {
        String authenticatedUrl = authentication.getName();
        User userLoged = usecase.searchByUrl(authenticatedUrl);

        if (!userLoged.getUrl().equals(url)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        User userUpdated = usecase.update(updateDto);
        return ResponseEntity.ok(toResponse(userUpdated));
    }

    @DeleteMapping("/{url}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String url) {
        usecase.deleteByUrl(url);
    }

    @GetMapping
    public ResponseEntity<@NonNull Page<@NonNull UserResponseDto>> searchWithFilter(UserFilterDto filterDto) {
        Page<@NonNull User> userPage = usecase.searchWithFilter(filterDto);
        return ResponseEntity.ok(userPage.map(this::toResponse));
    }

    private UserResponseDto toResponse(User user) {
        String rawEmail = encryptor.decryptEmail(user.getEmailEncrypted());

        return new UserResponseDto(
                user.getId(),
                user.getName(),
                rawEmail,
                user.getImagePath(),
                user.getUserType(),
                user.getUrl()
        );
    }
}