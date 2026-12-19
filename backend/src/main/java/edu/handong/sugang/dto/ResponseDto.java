package edu.handong.sugang.dto;

import edu.handong.sugang.domain.SugangDomain.*;
import edu.handong.sugang.dto.RequestDto.TimeDto;

import java.time.LocalDateTime;
import java.util.List;

public class ResponseDto {

    public record UserDto(Long id, String name) {
        public static UserDto from(Student s) {
            return new UserDto(s.getId(), s.getName());
        }
    }

    public record LoginDto(Long id, String name, String token) {
    }

    public record LectureDto(Long id, String subjectName, int classNum, int credit, String profName, List<TimeDto> times) {
        public static LectureDto from(Lecture l) {
            List<TimeDto> times = l.getTimes().stream()
                    .map(t -> new TimeDto(t.getDay(), t.getPeriod()))
                    .toList();
            return new LectureDto(l.getId(), l.getSubject().getName(), l.getClassNum(), l.getSubject().getCredit(),
                    l.getProfessor().getName(), times);
        }
    }

    public record EnterDto(boolean ok, String serverTime, String message, double delaySec,
                           String levelLabel, int limitSec, List<LectureDto> priorities, List<LectureDto> lectures) {
    }

    public record RecordDto(String level, int count, int target, boolean success, double elapsedSec, double delaySec,
                            LocalDateTime createdAt) {
        public static RecordDto from(PracticeRecord p) {
            return new RecordDto(p.getLevel().getLabel(), p.getSuccessCount(), p.getTargetCount(), p.isSuccess(),
                    p.getElapsedMs() / 1000.0, p.getDelayMs() / 1000.0, p.getCreatedAt());
        }
    }

    public record RecordsDto(RecordDto recent, RecordDto easy, RecordDto normal, RecordDto hard) {
    }
}
