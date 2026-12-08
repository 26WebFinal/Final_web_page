package edu.handong.sugang.repository;

import edu.handong.sugang.domain.SugangDomain.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SugangRepository {

    interface StudentRepository extends JpaRepository<Student, Long> {
        Optional<Student> findByEmail(String email);
    }

    interface ProfessorRepository extends JpaRepository<Professor, Long> {
    }

    interface SubjectRepository extends JpaRepository<Subject, Long> {
        Optional<Subject> findByName(String name);
    }

    interface LectureRepository extends JpaRepository<Lecture, Long> {
        List<Lecture> findBySubject_NameContainingOrProfessor_NameContaining(String subjectName, String professorName);

        List<Lecture> findByProfessor(Professor professor);

        boolean existsBySubjectAndClassNum(Subject subject, int classNum);
    }

    interface RegistrationRepository extends JpaRepository<Registration, Long> {
        List<Registration> findByStudent(Student student);

        List<Registration> findByLecture(Lecture lecture);

        boolean existsByStudentAndStatus(Student student, RegisterStatus status);

        boolean existsByStudentAndLecture(Student student, Lecture lecture);

        boolean existsByStudentAndLecture_Subject(Student student, Subject subject);

        boolean existsByLecture(Lecture lecture);
    }

    interface PracticeRecordRepository extends JpaRepository<PracticeRecord, Long> {
        Optional<PracticeRecord> findFirstByStudentAndFinishedFalseOrderByIdDesc(Student student);

        Optional<PracticeRecord> findFirstByStudentAndFinishedTrueOrderByIdDesc(Student student);

        List<PracticeRecord> findByStudentAndLevelAndFinishedTrue(Student student, Level level);
    }
}
