package com.skulk.cms.application.usecase.group;

import com.skulk.cms.infrastructure.persistence.GroupPersistenceAdapter;
import com.skulk.cms.infrastructure.persistence.UserPersistenceAdapter;
import com.skulk.cms.application.dto.group.*;
import com.skulk.cms.domain.entity.group.Group;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.exceptions.AccessDeniedException;
import com.skulk.cms.domain.exceptions.BadParamsException;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import com.skulk.cms.domain.exceptions.IllegalArgumentException;
import com.skulk.cms.domain.util.CodeGeneratorUtil;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class GroupUsecase {
    private final GroupPersistenceAdapter adapter;
    private final UserPersistenceAdapter userAdapter;

    @Transactional(readOnly = true)
    public Group searchOrFail(Long id) {
        return adapter.findById(id).orElseThrow(() -> new EntityNotFoundException("Group was not found with this id!"));
    }

    @Transactional(readOnly = true)
    public Page<@NonNull Group> searchWithFilter(GroupFilterDto filterDto) {
        return adapter.findAll(filterDto);
    }

    @Transactional(readOnly = true)
    public Group searchByCode(String code) {
        return adapter.findByCode(code).orElseThrow(() -> new EntityNotFoundException("Group was not found with this code!"));
    }

    @Transactional(readOnly = true)
    public List<Group> searchByUserUrl(String url) {
        return adapter.findAllByUserUrl(url);
    }

    @Transactional(readOnly = true)
    public Optional<List<Group>> searchAllByUserUrlAndCanBeEmpty(String url) {
        return adapter.findAllByUserUrlAndCanBeEmpty(url);
    }

    @Transactional(readOnly = true)
    public Optional<@NonNull Group> searchByTccUrl(String tccUrl, String userUrl) {
        User currentUser = userAdapter.findByUrl(userUrl).orElseThrow(() -> new EntityNotFoundException("User was not found with this url: " + userUrl));
        Group group = adapter.findByTccUrl(tccUrl).orElseThrow(() -> new EntityNotFoundException("Grup was not found with this URL: " + tccUrl));
        List<GroupMembersResponse> members = adapter.findMemberByGroupCode(group.getCode());

        boolean isMember = members.stream()
                .anyMatch(member -> member.url().equals(currentUser.getUrl()));

        if (!isMember) {
            throw new AccessDeniedException("O usuário não possui permissão para acessar este grupo.");
        }
        return Optional.of(group);
    }

    @Transactional(readOnly = true)
    public List<GroupMembersResponse> searchMembersByGroupCode(String code) {
        return adapter.findMemberByGroupCode(code);
    }

    @Transactional(readOnly = true)
    public User searchLeader(String code) {
        Group group = adapter.findByCode(code)
                .orElseThrow(() -> new EntityNotFoundException("Group was not found with this code: " + code));

        User leader = group.getLeader();
        if (leader == null) {
            throw new EntityNotFoundException("Group " + code + " doesn't have a leader.");
        }

        return leader;
    }

    @Transactional(readOnly = true)
    public boolean isUserLeader(String userUrl, String groupCode) {
        return adapter.isUserLeader(userUrl, groupCode);
    }

    @Transactional(readOnly = true)
    public boolean isUserMember(String userUrl, String groupCode) {
        return adapter.isUserMember(userUrl, groupCode);
    }

    @Transactional(readOnly = true)
    public List<GroupMembersResponse> searchContactsByUserUrl(String userUrl) {
        List<Group> groups = adapter.findAllByUserUrlAndCanBeEmpty(userUrl).orElse(List.of());

        return groups.stream()
                .flatMap(group -> group.getMembers() != null ? group.getMembers().stream() : Stream.<User>empty())
                .filter(member -> !member.getUrl().equals(userUrl))
                .collect(Collectors.toMap(User::getUrl, member -> member, (first, duplicate) -> first, LinkedHashMap::new))
                .values().stream()
                .map(member -> new GroupMembersResponse(
                        member.getId(),
                        member.getName(),
                        member.getUrl(),
                        member.getImagePath(),
                        member.getUserType()))
                .toList();
    }

    @Transactional
    public Group save(GroupRegisterDto registerDto, String userUrl) {
        String uniqueCode = generateUniqueGroupCode();
        String uniqueUrl = generateUniqueTccUrl(registerDto.tccName(), uniqueCode);

        User creator = userAdapter.findByUrl(userUrl).orElseThrow(() -> new EntityNotFoundException("User was not found with this url."));

        Group group = Group.builder()
                .setTccName(registerDto.tccName())
                .setThemeTCC(registerDto.themeTcc())
                .setSummary(registerDto.summary())
                .setFormationDate(registerDto.formationDate())
                .setCode(uniqueCode)
                .setTccUrl(uniqueUrl)
                .setLeader(creator)
                .setMembers(List.of(creator))
                .setMembersNum(1)
                .build();

        return adapter.save(group);
    }

    private String generateUniqueTccUrl(String tccName, String code) {
        String cleanTccName = tccName.replaceAll("\\s+", "-").toLowerCase();
        return cleanTccName + "_" + code;
    }

    private String generateUniqueGroupCode() {
        int maxAttempts = 10;

        for (int i = 0; i < maxAttempts; i++) {
            String code = CodeGeneratorUtil.generateCode(6);
            if (adapter.existsByCode(code)) {
                return code;
            }
        }

        while (true) {
            String code = CodeGeneratorUtil.generateCode(8);
            if (adapter.existsByCode(code)) {
                return code;
            }
        }
    }

    @Transactional
    public Group update(GroupUpdateDto updateDto) {
        Group group = adapter.findById(updateDto.id()).orElseThrow(() -> new EntityNotFoundException("Group was not found with this id!"));

        Group.GroupBuilder groupBuilder = group.toBuilder();

        if (StringUtils.hasText(updateDto.tccName())) {
            String updatedUrl = generateUniqueTccUrl(updateDto.tccName(), group.getCode());
            groupBuilder
                    .setTccName(updateDto.tccName())
                    .setTccUrl(updatedUrl);
        }

        if (StringUtils.hasText(updateDto.themeTCC())) {
            groupBuilder.setThemeTCC(updateDto.themeTCC());
        }

        if (StringUtils.hasText(updateDto.summary())) {
            groupBuilder.setSummary(updateDto.summary());
        }

        if (updateDto.formationDate() != null) {
            groupBuilder.setFormationDate(updateDto.formationDate());
        }

        return adapter.save(groupBuilder.build());
    }

    @Transactional
    public @NonNull Group join(@Valid GroupJoinDto joinDto) {
        User user = userAdapter.findByUrl(joinDto.userUrl()).orElseThrow(() -> new EntityNotFoundException("User to join group was not found: " + joinDto.userUrl()));

        Group group = adapter.findByCode(joinDto.code()).orElseThrow(() -> new EntityNotFoundException("Group was not found with this id: " + joinDto.code()));

        List<User> updatedMembers = new ArrayList<>(
                group.getMembers() != null ? group.getMembers() : Collections.emptyList()
        );

        boolean isAlreadyMember = updatedMembers.stream()
                .anyMatch(member -> member.getId().equals(user.getId()));

        if (!isAlreadyMember) {
            updatedMembers.add(user);
        }

        Group updatedGroup = group.toBuilder()
                .setMembers(updatedMembers)
                .setMembersNum(group.getMembersNum() + 1)
                .build();

        return adapter.save(updatedGroup);
    }

    @Transactional
    public @NonNull Group exit(@Valid GroupExitDto exitDto) {
        User user = userAdapter.findByUrl(exitDto.userUrl()).orElseThrow(() -> new EntityNotFoundException("User with this url was not found."));

        Group group = adapter.findByCode(exitDto.code()).orElseThrow(() -> new EntityNotFoundException("Group was not found with this code."));

        List<User> updatedMembers = group.getMembers() != null
                ? group.getMembers().stream()
                .filter(member -> !member.getId().equals(user.getId()))
                .toList()
                : Collections.emptyList();

        Group updatedGroup = group.toBuilder()
                .setMembers(updatedMembers)
                .setMembersNum(group.getMembersNum() - 1)
                .build();

        return adapter.save(updatedGroup);
    }

    @Transactional
    public void deleteByCode(String code, String userUrl) {
        boolean isLeader = adapter.isUserLeader(userUrl, code);

        if (!isLeader) throw new AccessDeniedException("This user cannot delete the group!");

        Optional<Group> group = adapter.findByCode(code);

        if (group.isEmpty()) {
            throw new EntityNotFoundException("Group was not found with this code: " + code);
        }
        adapter.deleteById(group.get().getId());
    }

    @Transactional
    public void removeMember(@Valid LeaderRemoveMember removeDto) {
        boolean isLeader = adapter.isUserLeader(removeDto.useUrl(), removeDto.code());
        if (!isLeader) throw new AccessDeniedException("User cannot remove members.");

        Group group = adapter.findByCode(removeDto.code()).orElseThrow(() -> new EntityNotFoundException("Group was found with this code: " + removeDto.code()));

        if (group.getLeader() != null && group.getLeader().getUrl().equals(removeDto.removeUserUrl())) throw new IllegalArgumentException("Leader cannot remove it self.");

        List<User> updatedMembers = group.getMembers() != null
                ? group.getMembers().stream()
                .filter(member -> !member.getUrl().equals(removeDto.removeUserUrl()))
                .toList()
                : Collections.emptyList();

        Group updatedGroup = group.toBuilder()
                .setMembers(updatedMembers)
                .setMembersNum(Math.max(0, group.getMembersNum() - 1))
                .build();

        adapter.save(updatedGroup);
    }

    @Transactional
    public List<Group> searchWithUserUrlAndSearchText(String userUrl, String search) {
        if (userUrl == null) throw new BadParamsException("User URL can't be null!!");
        return adapter.findWithUserUrlAndSearchText(userUrl, search);
    }
}
