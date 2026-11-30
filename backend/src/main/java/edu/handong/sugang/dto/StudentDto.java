package edu.handong.sugang.dto;

import edu.handong.sugang.domain.Student;

public record StudentDto(Long id, String studentNum, String name) {
    public static StudentDto from(Student s) {
        return new StudentDto(s.getId(), s.getStudentNum(), s.getName());
    }
}
