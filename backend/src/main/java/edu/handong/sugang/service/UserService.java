package edu.handong.sugang.service;

import edu.handong.sugang.domain.Professor;
import edu.handong.sugang.domain.Student;
import edu.handong.sugang.dto.UserDto;
import edu.handong.sugang.exception.ApiException;
import edu.handong.sugang.repository.ProfessorRepository;
import edu.handong.sugang.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final StudentRepository studentRepository;
    private final ProfessorRepository professorRepository;

    public UserService(StudentRepository studentRepository, ProfessorRepository professorRepository) {
        this.studentRepository = studentRepository;
        this.professorRepository = professorRepository;
    }

    public Student getStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "등록된 학생이 아닙니다."));
    }

    public Professor getProfessor(Long id) {
        return professorRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "교수만 사용할 수 있습니다."));
    }

    public UserDto me(String role, Long id) {
        if ("PROFESSOR".equals(role)) {
            Professor p = getProfessor(id);
            return new UserDto(p.getId(), p.getName(), p.getEmail(), "PROFESSOR", p.getMajor());
        }
        Student s = getStudent(id);
        return new UserDto(s.getId(), s.getName(), s.getEmail(), "STUDENT", s.getMajor());
    }
}
