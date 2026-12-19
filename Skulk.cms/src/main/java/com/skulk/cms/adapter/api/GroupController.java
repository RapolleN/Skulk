package com.skulk.cms.adapter.api;

import com.skulk.cms.application.dto.group.*;
import com.skulk.cms.application.usecase.group.*;
import com.skulk.cms.domain.entity.User;
import com.skulk.cms.domain.entity.group.Group;
import com.skulk.cms.domain.entity.group.GroupInvite;
import com.skulk.cms.domain.entity.group.Note;
import com.skulk.cms.domain.entity.group.Task;
import com.skulk.cms.domain.exceptions.IllegalArgumentException;
import com.skulk.cms.domain.util.enums.NoteColors;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/groups")
@RequiredArgsConstructor
public class GroupController {
    private final GroupUsecase usecase;
    private final UpdateGroupPictureUseCase pictureUsecase;
    private final GroupInviteUsecase inviteUsecase;
    private final TaskUsecase taskUsecase;
    private final NoteUsecase noteUsecase;

    @GetMapping("/id/{id}")
    public ResponseEntity<@NonNull Group> searchById(@PathVariable Long id) {
        return ResponseEntity.ok(usecase.searchOrFail(id));
    }

    @GetMapping("/contacts")
    public ResponseEntity<@NonNull List<GroupMembersResponse>> searchContacts(@RequestParam("userUrl") String userUrl) {
        return ResponseEntity.ok(usecase.searchContactsByUserUrl(userUrl));
    }

    @GetMapping("/user")
    public ResponseEntity<@NonNull List<Group>> searchByUserUrl(@RequestParam("url") String userUrl) {
        return ResponseEntity.ok(usecase.searchByUserUrl(userUrl));
    }

    @GetMapping("/{code}")
    public ResponseEntity<@NonNull Group> searchByCode(@PathVariable("code") String code) {
        return ResponseEntity.ok(usecase.searchByCode(code));
    }

    @GetMapping("/tcc")
    public ResponseEntity<@NonNull Optional<Group>> searchByTccUrl(@RequestParam("url") String url, @RequestParam(name = "userUrl") String userUrl) {
        return ResponseEntity.ok(usecase.searchByTccUrl(url, userUrl));
    }

    @GetMapping("/{code}/members")
    public ResponseEntity<@NonNull List<GroupMembersResponse>> searchGroupMember(@PathVariable("code") String code) {
        return ResponseEntity.ok(usecase.searchMembersByGroupCode(code));
    }

    @GetMapping
    public ResponseEntity<@NonNull Page<@NonNull Group>> searchWithFilter(GroupFilterDto filterDto) {
        return ResponseEntity.ok(usecase.searchWithFilter(filterDto));
    }

    @GetMapping("/search")
    public ResponseEntity<@NonNull List<@NonNull Group>> searchWithUserUrlAndSearchText(@RequestParam(name = "userUrl") String userUrl, @RequestParam(name = "search") String search) {
        return ResponseEntity.ok(usecase.searchWithUserUrlAndSearchText(userUrl, search));
    }

    @GetMapping("/leader")
    public ResponseEntity<User> searchLeader(@RequestParam(name = "code") String code) {
        return ResponseEntity.ok(usecase.searchLeader(code));
    }

    @GetMapping("/isLeader")
    public ResponseEntity<Boolean> isUserLeader(@RequestParam(name = "userUrl") String userUrl, @RequestParam(name = "groupCode") String groupCode) {
        return ResponseEntity.ok(usecase.isUserLeader(userUrl, groupCode));
    }

    @GetMapping("/isMember")
    public ResponseEntity<Boolean> isUserMember(@RequestParam(name = "userUrl") String userUrl, @RequestParam(name = "groupCode") String groupCode) {
        return ResponseEntity.ok(usecase.isUserMember(userUrl, groupCode));
    }

    @PostMapping
    public ResponseEntity<@NonNull Group> create(@RequestBody @Valid GroupRegisterDto registerDto, @RequestParam("userUrl") String userUrl) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usecase.save(registerDto, userUrl));
    }

    @PutMapping("/{code}/picture")
    public ResponseEntity<@NonNull GroupPictureResponse> uploadPicture(
            @PathVariable("code") String code,
            @RequestParam("file") MultipartFile file,
            @RequestParam(name = "userUrl") String url) throws IOException {

        GroupPictureResponse response = pictureUsecase.execute(code, file, url);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<@NonNull Group> update(@PathVariable Long id, @RequestBody @Valid GroupUpdateDto updateDto) {
        if (!id.equals(updateDto.id())) {
            throw new IllegalArgumentException("Path id does not match body id.");
        }
        return ResponseEntity.ok(usecase.update(updateDto));
    }


    @PutMapping("/join")
    public  ResponseEntity<@NonNull Group> joinGroup(@RequestParam("code") String code, @RequestBody @Valid GroupJoinDto joinDto) {
        if (!code.equals(joinDto.code())) {
            throw new IllegalArgumentException("Code param does not match with body code.");
        }

        return ResponseEntity.ok(usecase.join(joinDto));
    }

    @DeleteMapping("/exit")
    public ResponseEntity<@NonNull Group> exitGroup(@RequestParam("code") String code, @RequestBody @Valid GroupExitDto exitDto) {
        if (!code.equals(exitDto.code())) {
            throw new IllegalArgumentException("Code param does not match with body code.");
        }

        return ResponseEntity.ok(usecase.exit(exitDto));
    }

    @DeleteMapping("/removeMember")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(@RequestParam(name = "code") String code, @RequestBody @Valid LeaderRemoveMember removeDto) {
        if (!code.equals(removeDto.code())) throw new IllegalArgumentException("Code param does not match with body code.");

        usecase.removeMember(removeDto);
    }

    @DeleteMapping("/delete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestParam(name = "code") String code, @RequestParam(name = "userUrl") String userUrl) {
        usecase.deleteByCode(code, userUrl);
    }

    // --------
    //  INVITE
    // --------
    @GetMapping("/invite/{id}")
    public ResponseEntity<@NonNull GroupInvite> searchInviteById(@PathVariable Long id) {
        return ResponseEntity.ok(inviteUsecase.searchOrFail(id));
    }

    @GetMapping("/invite")
    public ResponseEntity<Page<@NonNull GroupInvite>> searchInviteWithFilter(InviteFilterDto filterDto) {
        return ResponseEntity.ok(inviteUsecase.searchWithFilter(filterDto));
    }

    @GetMapping("/invite/pending")
    public ResponseEntity<List<GroupInvite>> searchAllPendingInvitesByUserUrl(@RequestParam(name = "userUrl") String url) {
        return ResponseEntity.ok(inviteUsecase.searchUserPendingInvites(url));
    }

    @PostMapping("/invite/send")
    public ResponseEntity<Void> sendInvite(@RequestBody @Valid SendInviteDto inviteDto) {
        inviteUsecase.sendInvite(inviteDto.groupCode(), inviteDto.userUrl());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/invite/respond")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void respondInvite(@RequestParam(name = "id") Long id, @RequestParam(name = "accepted") boolean accept) {
        inviteUsecase.respondInvite(id, accept);
    }

    // ------
    //  TASK
    // ------
    @GetMapping("/task/{id}")
    public ResponseEntity<Task> searchTaskById(@PathVariable Long id) {
        return ResponseEntity.ok(taskUsecase.searchOrFail(id));
    }

    @GetMapping("/task/{id}/canEdit")
    public ResponseEntity<Boolean> canUserEdit(@PathVariable Long id, @RequestParam(name = "editor") String userUrl) {
        return ResponseEntity.ok(taskUsecase.canUserEdit(id, userUrl));
    }

	@GetMapping("/tasks")
	public ResponseEntity<List<Task>> searchAllTasksByGroupCode(@RequestParam(name = "code") String code, @RequestParam(name = "userUrl") String userUrl) {
		return ResponseEntity.ok(taskUsecase.searchAllTasksByGroupCode(code, userUrl));
	}

    @DeleteMapping("/task/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTaskById(@PathVariable Long id, @RequestParam(name = "code") String code, @RequestParam(name = "userUrl") String userUrl) {
        taskUsecase.deleteById(id, code, userUrl);
    }

    @PostMapping("/task")
    public ResponseEntity<Task> create(@RequestBody @Valid TaskRegisterDto registerDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskUsecase.save(registerDto));
    }

    @PutMapping("/task/{id}")
	public ResponseEntity<@NonNull Task> taskUpdate(@RequestBody @Valid TaskUpdateDto updateDto, @PathVariable Long id, @RequestParam(name = "userUrl") String userUrl) {
        if (!id.equals(updateDto.id())) {
            throw new IllegalArgumentException("Id param does not match with body Id.");
        }
		return ResponseEntity.ok(taskUsecase.update(updateDto, userUrl));
	}

    @PutMapping("/task/{id}/modifyStatus")
    public ResponseEntity<Boolean> taskStatusUpdate(@RequestBody @Valid TaskStatusDto statusDto, @PathVariable Long id) {
        if (!id.equals(statusDto.id())) throw new IllegalArgumentException("Id param does not match with body Id.");

        return ResponseEntity.ok(taskUsecase.updateStatus(statusDto));
    }

    // ------
    //  NOTE
    // ------
    @GetMapping("/note/{id}")
    public ResponseEntity<Note> searchNoteById(@PathVariable Long id) {
        return ResponseEntity.ok(noteUsecase.searchOrFail(id));
    }

	@GetMapping("/notes")
	public ResponseEntity<List<Note>> searchAllNotesByGroupCode(@RequestParam(name = "code") String code, @RequestParam(name = "userUrl") String userUrl) {
		return ResponseEntity.ok(noteUsecase.searchAllNotesByGroupCode(code, userUrl));
	}

    @GetMapping("/note/{id}/canDelete")
    public ResponseEntity<Boolean> canDeleteNote(@PathVariable Long id, @RequestParam(name = "editor") String userUrl) {
        return ResponseEntity.ok(noteUsecase.canDeleteNote(id, userUrl));
    }

    @DeleteMapping("/note/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNoteById(@PathVariable Long id, @RequestParam(name = "code") String code, @RequestParam(name = "userUrl") String userUrl) {
        noteUsecase.deleteById(id, code, userUrl);
    }

    @PutMapping("/note/{id}")
    public ResponseEntity<Note> changeColor(@PathVariable Long id, @RequestParam(name = "color") NoteColors color, @RequestParam(name = "userUrl") String url) {
        return ResponseEntity.ok(noteUsecase.changeColor(id, color, url));
    }

    @PostMapping("/note")
    public ResponseEntity<Note> create(@RequestBody @Valid NoteRegisterDto registerDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(noteUsecase.save(registerDto));
    }
}
