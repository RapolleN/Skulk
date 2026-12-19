package com.skulk.cms.application.usecase;

import com.skulk.cms.infrastructure.persistence.UserPersistenceAdapter;
import com.skulk.cms.adapter.security.EncryptorService;
import com.skulk.cms.application.dto.user.UserFilterDto;
import com.skulk.cms.application.dto.user.UserRegisterDto;
import com.skulk.cms.application.dto.user.UserUpdateDto;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import com.skulk.cms.domain.util.enums.UserType;
import jakarta.validation.constraints.NotBlank;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserUsecase {
    private final UserPersistenceAdapter adapter;
    private final PasswordEncoder passwordEncoder;
    private final EncryptorService encryptor;

    @Transactional(readOnly = true)
    public User searchOrFail(Long id) {
        return adapter.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with this id!"));
    }

    @Transactional(readOnly = true)
    public User searchByUrl(String url) {
        return adapter.findByUrl(url)
                .orElseThrow(() -> new EntityNotFoundException("User not found with this url!"));
    }

    @Transactional(readOnly = true)
    public User searchByEmail(String rawEmail) {
        String emailHash = encryptor.hashEmail(rawEmail.trim().toLowerCase());

        return adapter.findByEmailHash(emailHash)
                .orElseThrow(() -> new EntityNotFoundException("User not found with this email!"));
    }

    @Transactional(readOnly = true)
    public User searchAdminByEmailHash(
            @NotBlank(message = "An email address must be entered.") String rawEmail) {

        String emailHash = encryptor.hashEmail(rawEmail.trim().toLowerCase());

        return adapter.searchAdminByEmailHash(emailHash, UserType.ADMIN)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User with admin permissions not found with this email!"
                ));
    }

    @Transactional(readOnly = true)
    public Page<@NonNull User> searchWithFilter(UserFilterDto filterDto) {
        return adapter.findAll(filterDto);
    }

    @Transactional
    public User save(UserRegisterDto inputDto) {
        String normalizedEmail = inputDto.email().trim().toLowerCase();
        String encryptedEmail = encryptor.encryptEmail(normalizedEmail);
        String emailHash = encryptor.hashEmail(normalizedEmail);
        String encryptedPrefixUrl = encryptedEmail.substring(0, Math.min(encryptedEmail.length(), 3));

        String cleanName = inputDto.name().replaceAll("\\s+", "-").toLowerCase();
        String url = cleanName + "_" + encryptedPrefixUrl;

        User user = User.builder()
                .setName(inputDto.name())
                .setEmailEncrypted(encryptedEmail)
                .setEmailHash(emailHash)
                .setPasswordHash(passwordEncoder.encode(inputDto.password()))
                .setUserType(inputDto.userType())
                .setUrl(url)
                .build();

        return adapter.save(user);
    }

    @Transactional
    public User update(UserUpdateDto updateDto) {
        User user = searchByUrl(updateDto.url());

        User.UserBuilder userBuilder = user.toBuilder();

        if (StringUtils.hasText(updateDto.name())) {
            String fullUrl = user.getUrl();
            int atIndex = fullUrl.indexOf("_");

            String cleanNewName = updateDto.name().replaceAll("\\s+", "-").toLowerCase();
            String suffix = atIndex != -1 ? fullUrl.substring(atIndex) : "";
            String updatedUrl = cleanNewName + suffix;

            userBuilder.setName(updateDto.name());
            userBuilder.setUrl(updatedUrl);
        }

        if (StringUtils.hasText(updateDto.email())) {
            String normalizedEmail = updateDto.email().trim().toLowerCase();
            String newEncryptedEmail = encryptor.encryptEmail(normalizedEmail);
            String newEmailHash = encryptor.hashEmail(normalizedEmail);

            userBuilder.setEmailEncrypted(newEncryptedEmail);
            userBuilder.setEmailHash(newEmailHash);
        }

        if (StringUtils.hasText(updateDto.password())) {
            userBuilder.setPasswordHash(passwordEncoder.encode(updateDto.password()));
        }

        return adapter.save(userBuilder.build());
    }

    @Transactional
    public void deleteByUrl(String url) {
        User user = searchByUrl(url);
        adapter.deleteById(user.getId());
    }

    @Transactional
    public void deleteById(Long id) {
        if (adapter.findById(id).isEmpty()) {
            throw new EntityNotFoundException("User not found with this id!");
        }
        adapter.deleteById(id);
    }
}