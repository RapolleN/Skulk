package com.skulk.cms.infrastructure.persistence.entity;

import com.skulk.cms.infrastructure.persistence.entity.group.GroupEntity;
import com.skulk.cms.infrastructure.persistence.entity.group.NoteEntity;
import com.skulk.cms.infrastructure.persistence.entity.group.TaskEntity;
import com.skulk.cms.domain.util.enums.UserType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Table(name = "user")
public class UserEntity {
    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "email_encrypted",  nullable = false, unique = true)
    @EqualsAndHashCode.Include
    private String emailEncrypted;

    @Column(name = "email_hash", nullable = false, unique = true, length = 64)
    @EqualsAndHashCode.Include
    private String emailHash;

    @Column(name = "password_hash", nullable = false, length = 60)
    private String passwordHash;

    @Column(name = "user_type", nullable = false, length = 25)
    @Enumerated(EnumType.STRING)
    private UserType userType;

    @Column(name = "image_path", length = 512, unique = true)
    private String imagePath;

    @Column(name = "url", length = 300, unique = true, nullable = false)
    private String url;

    @ManyToMany(mappedBy = "members")
    private List<GroupEntity> groups;

    @OneToMany(mappedBy = "sender")
    @ToString.Exclude
    List<MessageEntity> messageSend;

    @OneToMany(mappedBy = "recipient")
    @ToString.Exclude
    List<MessageEntity> messageReceive;

    @OneToMany(mappedBy = "author")
    @ToString.Exclude
    List<FileEntity> fileAuthor;

    @OneToMany(mappedBy = "user")
    @ToString.Exclude
    private List<TaskEntity> tasks;

    @OneToMany(mappedBy = "user")
    @ToString.Exclude
    private List<NoteEntity> notes;
}
