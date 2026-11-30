package edu.handong.sugang.dto;

import edu.handong.sugang.domain.Subject;

public record SubjectDto(Long id, String name, int credit) {
    public static SubjectDto from(Subject s) {
        return new SubjectDto(s.getId(), s.getName(), s.getCredit());
    }
}
