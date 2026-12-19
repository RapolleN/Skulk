package com.skulk.cms.domain.entity.group;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.skulk.cms.domain.entity.File;
import com.skulk.cms.domain.entity.User;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.List;

@Builder(toBuilder = true, setterPrefix = "set")
@Value
public class Group {
    Long id;
    String code;
    String tccName;
    String themeTCC;
    String summary;
    String imagePath;
    Integer membersNum;
    LocalDate formationDate;
    String tccUrl;
    User leader;
    List<User> members;
    List<Task> tasks;
    List<Note> notes;
    List<File> files;

    @JsonCreator
    public  Group(
            @JsonProperty("id") Long id,
            @JsonProperty("code") String code,
            @JsonProperty("tccName") String tccName,
            @JsonProperty("themeTCC") String themeTCC,
            @JsonProperty("summary") String summary,
            @JsonProperty("imagePath") String imagePath,
            @JsonProperty("membersNum") Integer membersNum,
            @JsonProperty("formationDate") LocalDate formationDated,
            @JsonProperty("tccUrl") String tccUrl,
            @JsonProperty("leader") User leader,
            @JsonProperty("members") List<User> members,
            @JsonProperty("tasks") List<Task> tasks,
            @JsonProperty("notes") List<Note> notes,
            @JsonProperty("files") List<File> files
    ) {
        this.id = id;
        this.code =code;
        this.tccName = tccName;
        this.themeTCC = themeTCC;
        this.summary = summary;
        this.imagePath = imagePath;
        this.membersNum = membersNum;
        this.formationDate = formationDated;
        this.tccUrl = tccUrl;
        this.leader = leader;
        this.members = members;
        this.tasks = tasks;
        this.notes = notes;
        this.files = files;
    }
}
