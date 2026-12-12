package edu.handong.sugang.repository;

import edu.handong.sugang.domain.SugangDomain.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SugangRepository {

    interface StudentRepository extends JpaRepository<Student, Long> {
        Optional<Student> findByEmail(String email);
    }

    interface ProfessorRepository extends JpaRepository<Professor, Long> {
        Optional<Professor> findFirstByName(String name);
    }

    interface SubjectRepository extends JpaRepository<Subject, Long> {
        @Query("select s from Subject s where replace(s.name, ' ', '') = :key order by s.id")
        List<Subject> findByNameIgnoringSpaces(@Param("key") String key);
    }

    interface LectureRepository extends JpaRepository<Lecture, Long> {
        List<Lecture> findByCreator(Student creator);

        List<Lecture> findBySubject(Subject subject);

        boolean existsByProfessor(Professor professor);

        @Modifying
        @Query("update Lecture l set l.nowCount = l.nowCount + 1 where l.id = :id and l.nowCount < l.maxCount")
        int increaseIfNotFull(@Param("id") Long id);

        @Modifying
        @Query("update Lecture l set l.nowCount = l.nowCount - 1 where l.id = :id and l.nowCount > 0")
        int decrease(@Param("id") Long id);

        @Modifying
        @Query("update Lecture l set l.nowCount = l.nowCount - 1 where l.nowCount > 0"
                + " and l.id in (select r.lecture.id from Registration r where r.student = :student)")
        int decreaseAllOf(@Param("student") Student student);
    }

    interface RegistrationRepository extends JpaRepository<Registration, Long> {
        List<Registration> findByStudent(Student student);

        List<Registration> findByLecture(Lecture lecture);

        boolean existsByStudentAndLecture(Student student, Lecture lecture);

        Optional<Registration> findByStudentAndLecture(Student student, Lecture lecture);

        boolean existsByStudentAndLecture_Subject(Student student, Subject subject);

        long countByStudent(Student student);

        @Query("select r.lecture.id from Registration r where r.student = :student")
        List<Long> findLectureIds(@Param("student") Student student);

        @Modifying
        @Query("delete from Registration r where r.student = :student")
        int deleteAllOf(@Param("student") Student student);
    }

    interface PracticeRecordRepository extends JpaRepository<PracticeRecord, Long> {
        Optional<PracticeRecord> findFirstByStudentAndFinishedFalseOrderByIdDesc(Student student);

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        Optional<PracticeRecord> findTopByStudentAndFinishedFalseOrderByIdDesc(Student student);

        Optional<PracticeRecord> findFirstByStudentAndFinishedTrueOrderByIdDesc(Student student);

        List<PracticeRecord> findByStudentAndLevelAndFinishedTrue(Student student, Level level);
    }
}
