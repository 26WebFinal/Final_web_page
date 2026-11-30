package edu.handong.sugang.dto;

import edu.handong.sugang.domain.Registration;

import java.time.LocalDateTime;

public record RegisterDto(Long id, LectureDto lecture, LocalDateTime createdAt) {
    public static RegisterDto from(Registration r) {
        return new RegisterDto(r.getId(), LectureDto.from(r.getLecture()), r.getCreatedAt());
    }
}
