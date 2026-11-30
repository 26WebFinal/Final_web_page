package edu.handong.sugang.dto;

import edu.handong.sugang.domain.Day;

public record TimetableDto(Long lectureId, Day day, int period, String subjectName, int classNum) {
}
