package com.skulk.cms.adapter.security;

import com.skulk.cms.application.usecase.UserUsecase;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import com.skulk.cms.domain.util.enums.UserType;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserUsecase userUsecase;

    @Override
    @NullMarked
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return loadUserByUsername(email, false);
    }

    @NullMarked
    public UserDetails loadUserByUsername(String email, boolean onlyAdmin) throws UsernameNotFoundException {
        try {
            User user = userUsecase.searchByEmail(email);

            if (onlyAdmin && user.getUserType() != UserType.ADMIN) {
                throw new UsernameNotFoundException("Usuário não possui privilégios de administrador: " + email);
            }

            return buildUserDetails(user);
        } catch (EntityNotFoundException e) {
            throw new UsernameNotFoundException("Usuário não encontrado com o e-mail: " + email);
        }
    }

    public UserDetails loadUserByUrl(String url) throws UsernameNotFoundException {
        try {
            User user = userUsecase.searchByUrl(url);

            return org.springframework.security.core.userdetails.User
                    .builder()
                    .username(user.getUrl())
                    .password(user.getPasswordHash())
                    .authorities(Collections.emptyList())
                    .build();
        } catch (EntityNotFoundException e) {
            throw new UsernameNotFoundException("Usuário não encontrado com a URL: " + url);
        }
    }

    private UserDetails buildUserDetails(User user) {
        return org.springframework.security.core.userdetails.User
                .builder()
                .username(user.getUrl())
                .password(user.getPasswordHash())
                .authorities(Collections.emptyList())
                .build();
    }
}