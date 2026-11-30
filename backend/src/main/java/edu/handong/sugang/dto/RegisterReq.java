package edu.handong.sugang.dto;

import jakarta.validation.constraints.NotNull;

public record RegisterReq(@NotNull Long lectureId) {
}
