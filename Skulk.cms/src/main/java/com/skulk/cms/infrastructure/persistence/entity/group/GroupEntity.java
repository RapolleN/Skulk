package com.skulk.cms.infrastructure.persistence.entity.group;

import com.skulk.cms.infrastructure.persistence.entity.FileEntity;
import com.skulk.cms.infrastructure.persistence.entity.UserEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Data
@Table(name = "group_tcc")
public class GroupEntity implements Serializable {
    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 8)
    @EqualsAndHashCode.Include
    @Pattern(regexp = "^([A-Z0-9]{6}|[A-Z0-9]{8})$", message = "Code must have 6 or 8 characters")
    private String code;

    @Column(name = "tcc_name", nullable = false)
    private String tccName;

    @Column(name = "theme_tcc")
    private String themeTcc;

    @Column(name = "summary")
    @Lob
    private String summary;

    @Future(message = "The formation date must be in future.")
    @Column(name = "formation_date")
    private LocalDate formationDate;

    @Column(name = "image_path", length = 512, unique = true)
    private String imagePath;

    @Column(name = "members_num")
    private Integer membersNum;

    @Column(name = "tcc_url", length = 300, unique = true, nullable = false)
    private String tccUrl;

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private List<FileEntity> fileGroup;

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private List<TaskEntity> tasks;

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private List<NoteEntity> notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leader_id")
    private UserEntity leader;

    @ManyToMany
    @JoinTable(
            name = "group_user",
            joinColumns = @JoinColumn(name = "group_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<UserEntity> members = new ArrayList<>();

    public void addFile(FileEntity file) {
        if (fileGroup == null) {
            fileGroup = new java.util.ArrayList<>();
        }
        fileGroup.add(file);
        file.setGroup(this);
    }

    public void addTask(TaskEntity task) {
        tasks.add(task);
        task.setGroup(this);
    }

    public void removeTask(TaskEntity task) {
        tasks.remove(task);
        task.setGroup(null);
    }
}
