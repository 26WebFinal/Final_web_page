package edu.handong.sugang.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

// 분반 개설 요청. 과목이 없으면 과목도 같이 만든다.
public record LectureReq(
        @NotBlank String subjectName,
        @NotNull @Min(1) @Max(6) Integer credit,
        @NotNull @Min(1) Integer classNum,
        @NotNull @Min(1) Integer maxCount,
        @NotEmpty List<@Valid TimeDto> times
) {
}
