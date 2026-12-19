package com.skulk.cms.application.usecase;

import com.skulk.cms.infrastructure.persistence.entity.MessageEntity;
import com.skulk.cms.infrastructure.persistence.entity.UserEntity;
import com.skulk.cms.infrastructure.persistence.entity.group.GroupEntity;
import com.skulk.cms.application.dto.chat.ChatConversationDto;
import com.skulk.cms.application.dto.chat.ChatMessageDto;
import com.skulk.cms.domain.exceptions.EntityNotFoundException;
import com.skulk.cms.domain.exceptions.IllegalArgumentException;
import com.skulk.cms.domain.util.enums.ChannelType;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Private and group chat.
 * Rules: a private conversation is only allowed between users who share at least one group;
 * a group conversation is only allowed for members of that group.
 *
 * Group membership = being in GroupEntity.members (group_user table) OR being the GroupEntity.leader.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatUsecase {
    private static final int MAX_CONTENT_LENGTH = 2000;
    private static final int HISTORY_LIMIT = 200;
    private static final int CONVERSATIONS_SCAN_LIMIT = 1000;

    private final EntityManager entityManager;

    @Transactional
    public ChatMessageDto send(String senderUrl, String recipientUrl, String content) {
        if (recipientUrl == null || recipientUrl.isBlank()) {
            throw new IllegalArgumentException("Recipient is required.");
        }
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Message content is required.");
        }
        if (content.length() > MAX_CONTENT_LENGTH) {
            throw new IllegalArgumentException("Message is too long.");
        }
        if (senderUrl.equals(recipientUrl)) {
            throw new IllegalArgumentException("You cannot send a message to yourself.");
        }
        requireSharedGroup(senderUrl, recipientUrl);

        MessageEntity message = new MessageEntity();
        message.setSender(findUser(senderUrl));       // TODO: nome do campo
        message.setRecipient(findUser(recipientUrl)); // TODO: nome do campo
        message.setContent(content.trim());           // TODO: nome do campo
        message.setSentAt(Instant.now());             // TODO: nome/tipo do campo
        entityManager.persist(message);

        return toDto(message);
    }

    // ---------------------------------------------------------------------
    // Group chat
    // ---------------------------------------------------------------------

    @Transactional
    public ChatMessageDto sendToGroup(String senderUrl, String groupCode, String content) {
        if (groupCode == null || groupCode.isBlank()) {
            throw new IllegalArgumentException("Group is required.");
        }
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Message content is required.");
        }
        if (content.length() > MAX_CONTENT_LENGTH) {
            throw new IllegalArgumentException("Message is too long.");
        }
        requireMember(senderUrl, groupCode);

        MessageEntity message = new MessageEntity();
        message.setSender(findUser(senderUrl));
        message.setGroup(findGroup(groupCode));
        message.setChannelType(ChannelType.GROUP);
        message.setContent(content.trim());
        message.setSentAt(Instant.now());
        entityManager.persist(message);

        return toDto(message);
    }

    @Transactional(readOnly = true)
    public List<ChatMessageDto> searchGroupMessages(String myUrl, String groupCode) {
        requireMember(myUrl, groupCode);

        List<MessageEntity> messages = entityManager.createQuery("""
                        select m from MessageEntity m
                        join fetch m.sender
                        join fetch m.group g
                        where g.code = :code
                        order by m.sentAt desc
                        """, MessageEntity.class)
                .setParameter("code", groupCode)
                .setMaxResults(HISTORY_LIMIT)
                .getResultList();

        List<ChatMessageDto> result = new ArrayList<>(messages.stream().map(this::toDto).toList());
        Collections.reverse(result);
        return result;
    }

    /**
     * Urls of every group member (the recipients of group messages).
     * Includes the members (group_user) and the leader (leader_id), who may not be in members.
     */
    @Transactional(readOnly = true)
    public List<String> groupMemberUrls(String groupCode) {
        Set<String> urls = new LinkedHashSet<>(entityManager.createQuery("""
                        select distinct u.url from GroupEntity g
                        join g.members u
                        where g.code = :code
                        """, String.class)
                .setParameter("code", groupCode)
                .getResultList());

        // The leader lives in a separate column (leader_id) and may not be in group_user.
        urls.addAll(entityManager.createQuery("""
                        select l.url from GroupEntity g
                        join g.leader l
                        where g.code = :code
                        """, String.class)
                .setParameter("code", groupCode)
                .getResultList());

        return new ArrayList<>(urls);
    }

    private boolean isMember(String userUrl, String groupCode) {
        return groupMemberUrls(groupCode).contains(userUrl);
    }

    /** Codes of every group the user belongs to, as a member or as the leader. */
    private List<String> groupCodesOf(String userUrl) {
        Set<String> codes = new LinkedHashSet<>(entityManager.createQuery("""
                        select distinct g.code from GroupEntity g
                        join g.members u
                        where u.url = :url
                        """, String.class)
                .setParameter("url", userUrl)
                .getResultList());

        codes.addAll(entityManager.createQuery("""
                        select g.code from GroupEntity g
                        join g.leader l
                        where l.url = :url
                        """, String.class)
                .setParameter("url", userUrl)
                .getResultList());

        return new ArrayList<>(codes);
    }

    /** Urls of every user (members and leaders) of the given groups. */
    private Set<String> contactUrlsOf(List<String> groupCodes) {
        Set<String> urls = new LinkedHashSet<>();
        if (groupCodes.isEmpty()) {
            return urls;
        }
        urls.addAll(entityManager.createQuery("""
                        select distinct u.url from GroupEntity g
                        join g.members u
                        where g.code in :codes
                        """, String.class)
                .setParameter("codes", groupCodes)
                .getResultList());
        urls.addAll(entityManager.createQuery("""
                        select l.url from GroupEntity g
                        join g.leader l
                        where g.code in :codes
                        """, String.class)
                .setParameter("codes", groupCodes)
                .getResultList());
        return urls;
    }

    private void requireMember(String userUrl, String groupCode) {
        findGroup(groupCode); // not found if the group does not exist
        if (!isMember(userUrl, groupCode)) {
            throw new IllegalArgumentException("You are not a member of this group.");
        }
    }

    /** Private chat is only allowed between users who share at least one group. */
    private void requireSharedGroup(String urlA, String urlB) {
        List<String> groupsA = groupCodesOf(urlA);
        List<String> groupsB = groupCodesOf(urlB);
        if (Collections.disjoint(groupsA, groupsB)) {
            log.warn("No shared group: '{}' belongs to {} | '{}' belongs to {}", urlA, groupsA, urlB, groupsB);
            throw new IllegalArgumentException("You can only chat with members of your groups.");
        }
    }

    private GroupEntity findGroup(String code) {
        return entityManager.createQuery("select g from GroupEntity g where g.code = :code", GroupEntity.class)
                .setParameter("code", code)
                .getResultStream()
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Group was not found with this code!"));
    }

    // ---------------------------------------------------------------------
    // Private chat
    // ---------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<ChatMessageDto> searchMessages(String myUrl, String otherUrl) {
        requireSharedGroup(myUrl, otherUrl);

        List<MessageEntity> messages = entityManager.createQuery("""
                        select m from MessageEntity m
                        where (m.sender.url = :me and m.recipient.url = :other)
                           or (m.sender.url = :other and m.recipient.url = :me)
                        order by m.sentAt desc
                        """, MessageEntity.class)
                .setParameter("me", myUrl)
                .setParameter("other", otherUrl)
                .setMaxResults(HISTORY_LIMIT)
                .getResultList();

        List<ChatMessageDto> result = new ArrayList<>(messages.stream().map(this::toDto).toList());
        Collections.reverse(result);
        return result;
    }

    /** Private conversations only, and only with users who still share a group. Groups are listed separately by the client. */
    @Transactional(readOnly = true)
    public List<ChatConversationDto> searchConversations(String myUrl) {
        record Entry(Instant at, ChatConversationDto dto) {}
        Map<String, Entry> entries = new LinkedHashMap<>();

        Set<String> contactUrls = contactUrlsOf(groupCodesOf(myUrl));

        // Private (recipient is not null), only with users who still share a group
        List<MessageEntity> privateMessages = entityManager.createQuery("""
                        select m from MessageEntity m
                        join fetch m.sender s
                        join fetch m.recipient r
                        where s.url = :me or r.url = :me
                        order by m.sentAt desc
                        """, MessageEntity.class)
                .setParameter("me", myUrl)
                .setMaxResults(CONVERSATIONS_SCAN_LIMIT)
                .getResultList();

        for (MessageEntity message : privateMessages) {
            UserEntity other = message.getSender().getUrl().equals(myUrl)
                    ? message.getRecipient()
                    : message.getSender();

            if (!contactUrls.contains(other.getUrl())) {
                continue;
            }

            entries.computeIfAbsent("U:" + other.getUrl(), key -> new Entry(
                    message.getSentAt(),
                    new ChatConversationDto(
                            "PRIVATE",
                            other.getUrl(),
                            null,
                            other.getName(),
                            other.getImagePath(),
                            message.getContent(),
                            message.getSentAt().toString(),
                            message.getSender().getUrl()
                    )));
        }

        return entries.values().stream()
                .sorted(Comparator.comparing(Entry::at).reversed())
                .map(Entry::dto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ChatConversationDto searchContact(String myUrl, String userUrl) {
        requireSharedGroup(myUrl, userUrl);
        UserEntity user = findUser(userUrl);
        return new ChatConversationDto(
                "PRIVATE", user.getUrl(), null, user.getName(), user.getImagePath(), null, null, null);
    }

    private UserEntity findUser(String url) {
        return entityManager.createQuery("select u from UserEntity u where u.url = :url", UserEntity.class)
                .setParameter("url", url)
                .getResultStream()
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("User was not found with this url!"));
    }

    private ChatMessageDto toDto(MessageEntity message) {
        return new ChatMessageDto(
                message.getId(),
                message.getSender().getUrl(),
                message.getRecipient() != null ? message.getRecipient().getUrl() : null,
                message.getContent(),
                message.getSentAt().toString(),
                message.getGroup() != null ? message.getGroup().getCode() : null,
                message.getSender().getName()
        );
    }
}