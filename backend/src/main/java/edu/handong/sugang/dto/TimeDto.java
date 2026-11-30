package edu.handong.sugang.dto;

import edu.handong.sugang.domain.Day;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record TimeDto(
        @NotNull Day day,
        @Min(1) @Max(9) int period
) {
}
