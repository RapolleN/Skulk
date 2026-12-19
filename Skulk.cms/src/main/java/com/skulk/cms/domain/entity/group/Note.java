package com.skulk.cms.domain.entity.group;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.util.enums.NoteColors;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Builder(toBuilder = true, setterPrefix = "set")
@EqualsAndHashCode
@Getter
@ToString
public class Note {
    private final Long id;
    private final String message;
    private final NoteColors color;
    private LocalDate createDate;
    private LocalTime createTime;
    private final User user;
    private final Group group;
    private final String groupCode;

    @JsonCreator
    public Note (
            @JsonProperty("id") Long id,
            @JsonProperty("message") String message,
            @JsonProperty("color") NoteColors color,
            @JsonProperty("createDate") LocalDate createDate,
            @JsonProperty("createTime") LocalTime createTime,
            @JsonProperty("user") User user,
            @JsonProperty("group") Group group,
            @JsonProperty("groupCode") String groupCode
    ) {
        this.id = id;
        this.message = message;
        this.color = color;
        this.createDate = createDate;
        this.createTime = createTime;
        this.user = user;
        this.group = group;
        this.groupCode = groupCode;
    }

    public void prePersist() {
        this.createDate = LocalDate.now();
        this.createTime = LocalTime.now();
    }
}
