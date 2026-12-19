package com.skulk.cms.infrastructure.persistence.entity;

import com.skulk.cms.infrastructure.persistence.entity.group.GroupEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Instant;

@Entity
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Table(name = "file")
public class FileEntity {
    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "path", nullable = false)
    private String path;

    @Column(name = "version", nullable = false, length = 50, columnDefinition = "1")
    private Integer version = 1;

    @ManyToOne
    @JoinColumn(name = "group_id")
    private GroupEntity group;

    @ManyToOne
    @JoinColumn(name = "receiver_id")
    private UserEntity receiver;

    @ManyToOne
    @JoinColumn(name = "author_id", nullable = false)
    private UserEntity author;

    @Column(name = "upload_date", nullable = false, updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private Instant uploadDate;

    @Column(name = "code", nullable = false, updatable = false)
    private String code;

    @Column(name = "hash", length = 64)
    private String hash;

    @PrePersist
    protected void onCreate() {
        this.uploadDate = Instant.now();
        if (this.version == null) {
            this.version = 1;
        }
    }

}
