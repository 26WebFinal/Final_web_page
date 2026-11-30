package edu.handong.sugang.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

// 분반 수정 요청. 과목과 분반 번호는 바꾸지 않는다.
public record LectureUpdateReq(
        @NotNull @Min(1) Integer maxCount,
        @NotEmpty List<@Valid TimeDto> times
) {
}
