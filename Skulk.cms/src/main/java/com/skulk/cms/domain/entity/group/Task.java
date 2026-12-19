package com.skulk.cms.domain.entity.group;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.util.enums.TaskStatus;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalTime;

@Builder(toBuilder = true, setterPrefix = "set")
@EqualsAndHashCode
@Getter
@ToString
public class Task {
    private final Long id;
    private final String task;
    private LocalDate createDate;
    private LocalTime createTime;
    private final User user;
    private final Group group;
    private final String groupCode;
    private TaskStatus status;

    @JsonCreator
    public Task(
            @JsonProperty("id") Long id,
            @JsonProperty("task") String task,
            @JsonProperty("createDate") LocalDate createDate,
            @JsonProperty("createTime") LocalTime createTime,
            @JsonProperty("user") User user,
            @JsonProperty("group") Group group,
            @JsonProperty("groupCode") String groupCode,
            @JsonProperty("status") TaskStatus status
    ) {
        this.id = id;
        this.task = task;
        this.createDate = createDate;
        this.createTime = createTime;
        this.user = user;
        this.group = group;
        this.groupCode = groupCode;
        this.status = status;
    }

    public void prePersist() {
        this.createDate = LocalDate.now();
        this.createTime = LocalTime.now();
        this.status = TaskStatus.UNMARKED;
    }
}
