package edu.handong.sugang.dto;

import edu.handong.sugang.domain.SugangDomain.*;
import edu.handong.sugang.dto.RequestDto.TimeDto;

import java.time.LocalDateTime;
import java.util.List;

public class ResponseDto {

    public record UserDto(Long id, String name, String email, String role, String major) {
    }

    public record LectureDto(
            Long id,
            String subjectName,
            int classNum,
            int credit,
            String profName,
            int maxCount,
            int nowCount,
            List<TimeDto> times
    ) {
        public static LectureDto from(Lecture l) {
            List<TimeDto> times = l.getTimes().stream()
                    .map(t -> new TimeDto(t.getDay(), t.getPeriod()))
                    .toList();
            return new LectureDto(l.getId(), l.getSubject().getName(), l.getClassNum(), l.getSubject().getCredit(),
                    l.getProfessor().getName(), l.getMaxCount(), l.getNowCount(), times);
        }
    }

    public record RegisterDto(Long id, LectureDto lecture, LocalDateTime createdAt) {
        public static RegisterDto from(Registration r) {
            return new RegisterDto(r.getId(), LectureDto.from(r.getLecture()), r.getCreatedAt());
        }
    }

    public record MyRegisterDto(List<RegisterDto> list, int totalCredit, boolean confirmed) {
    }

    public record TimetableDto(Long lectureId, Day day, int period, String subjectName, int classNum) {
    }

    public record StudentDto(Long id, String studentNum, String name) {
        public static StudentDto from(Student s) {
            return new StudentDto(s.getId(), s.getStudentNum(), s.getName());
        }
    }

    public record SubjectDto(Long id, String name, int credit) {
        public static SubjectDto from(Subject s) {
            return new SubjectDto(s.getId(), s.getName(), s.getCredit());
        }
    }

    public record EnterDto(boolean ok, String serverTime, String message, double delaySec,
                           String levelLabel, int limitSec, List<LectureDto> priorities) {
    }

    public record RecordDto(String level, int count, boolean success, double elapsedSec, double delaySec,
                            LocalDateTime createdAt) {
        public static RecordDto from(PracticeRecord p) {
            return new RecordDto(p.getLevel().getLabel(), p.getSuccessCount(), p.isSuccess(),
                    p.getElapsedMs() / 1000.0, p.getDelayMs() / 1000.0, p.getCreatedAt());
        }
    }

    public record RecordsDto(RecordDto recent, RecordDto easy, RecordDto normal, RecordDto hard) {
    }
}
