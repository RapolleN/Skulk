package com.skulk.cms.application.dto.group;

import com.skulk.cms.domain.util.enums.TaskStatus;
import lombok.NonNull;

public record TaskUpdateDto(
		@NonNull Long id,
		String task
) {}