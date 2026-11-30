package edu.handong.sugang.repository;

import edu.handong.sugang.domain.Lecture;
import edu.handong.sugang.domain.Professor;
import edu.handong.sugang.domain.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LectureRepository extends JpaRepository<Lecture, Long> {

    // 과목명 또는 교수명으로 검색
    List<Lecture> findBySubject_NameContainingOrProfessor_NameContaining(String subjectName, String professorName);

    List<Lecture> findByProfessor(Professor professor);

    boolean existsBySubjectAndClassNum(Subject subject, int classNum);
}
