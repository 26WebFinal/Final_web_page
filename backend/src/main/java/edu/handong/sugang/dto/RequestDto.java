package edu.handong.sugang.dto;

import edu.handong.sugang.domain.SugangDomain.Day;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import edu.handong.sugang.domain.SugangDomain.Level;

import java.util.List;

public class RequestDto {

    public record RegisterReq(@NotNull Long lectureId) {
    }
    public record EnterReq(@NotNull Level level) {
    }

    public record TimeDto(@NotNull Day day, @Min(1) @Max(9) int period) {
    }

    public record LectureReq(
            @NotBlank String subjectName,
            @NotNull @Min(1) @Max(6) Integer credit,
            @NotNull @Min(1) Integer classNum,
            @NotNull @Min(1) Integer maxCount,
            @NotEmpty List<@Valid TimeDto> times
    ) {
    }

    public record LectureUpdateReq(
            @NotNull @Min(1) Integer maxCount,
            @NotEmpty List<@Valid TimeDto> times
    ) {
    }
}
