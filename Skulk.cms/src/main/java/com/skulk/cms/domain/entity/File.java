package com.skulk.cms.domain.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.skulk.cms.domain.entity.group.Group;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.time.Instant;

@Builder(toBuilder = true, setterPrefix = "set")
@EqualsAndHashCode
@Getter
@ToString
public class File {
    Long id;
    String fileName;
    String path;
    Integer version;
    Group group;
    User user;
    User receiver;
    Instant uploadDate;
    String code;
    String hash;

    @JsonCreator
    public File(
            @JsonProperty("id") Long id,
            @JsonProperty("fileName") String fileName,
            @JsonProperty("path") String path,
            @JsonProperty("version") Integer version,
            @JsonProperty("group") Group group,
            @JsonProperty("user") User user,
            @JsonProperty("receiver") User receiver,
            @JsonProperty("uploadData") Instant uploadDate,
            @JsonProperty("code") String code,
            @JsonProperty("hash") String hash
    ) {
        this.id = id;
        this.fileName = fileName;
        this.path = path;
        this.version = version;
        this.group = group;
        this.user = user;
        this.receiver = receiver;
        this.uploadDate = uploadDate;
        this.code = code;
        this.hash = hash;
    }

    public void prePersist() {
        this.uploadDate = Instant.now();
        if (this.version == null) {
            this.version = 1;
        }
    }
}
