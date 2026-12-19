package com.skulk.cms.domain.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.skulk.cms.domain.entity.group.Group;
import com.skulk.cms.domain.entity.group.Note;
import com.skulk.cms.domain.entity.group.Task;
import com.skulk.cms.domain.util.enums.UserType;
import jakarta.persistence.JoinColumn;
import lombok.Builder;
import lombok.Value;

import java.util.List;

@Builder(toBuilder = true, setterPrefix = "set")
@Value
public class User {
    Long id;
    String name;
    String emailEncrypted;
    String emailHash;
    String passwordHash;
    UserType userType;
    String imagePath;
    String url;

    List<Message> messageSend;
    List<Message> messageReceive;
    List<Group> groups;
    List<Task> tasks;
    List<Note> notes;

    @JsonCreator
    public User(
            @JsonProperty("id") Long id,
            @JsonProperty("name") String name,
            @JsonProperty("email") String email,
            @JsonProperty("emailHash") String emailHash,
            @JsonProperty("password") String password,
            @JsonProperty("userType") UserType userType,
            @JsonProperty("imagePath") String imagePath,
            @JsonProperty("url") String url,
            @JsonProperty("messageSend") List<Message> messageSend,
            @JsonProperty("messageReceive") List<Message> messageReceive,
            @JsonProperty("groups") List<Group> groups,
            @JsonProperty("tasks") List<Task> tasks,
            @JsonProperty("notes") List<Note> notes
    ) {
        this.id = id;
        this.name = name;
        this.emailEncrypted = email;
        this.emailHash = emailHash;
        this.passwordHash = password;
        this.userType = userType;
        this.imagePath = imagePath;
        this.url = url;
        this.messageSend = messageSend;
        this.messageReceive = messageReceive;
        this.groups = groups;
        this.tasks = tasks;
        this.notes = notes;
    }
}
