package edu.handong.sugang.dto;

import edu.handong.sugang.domain.Lecture;

import java.util.List;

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
