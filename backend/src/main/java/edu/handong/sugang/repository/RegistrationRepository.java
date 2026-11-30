package edu.handong.sugang.repository;

import edu.handong.sugang.domain.Lecture;
import edu.handong.sugang.domain.RegisterStatus;
import edu.handong.sugang.domain.Registration;
import edu.handong.sugang.domain.Student;
import edu.handong.sugang.domain.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    List<Registration> findByStudent(Student student);

    List<Registration> findByLecture(Lecture lecture);

    boolean existsByStudentAndStatus(Student student, RegisterStatus status);

    boolean existsByStudentAndLecture(Student student, Lecture lecture);

    boolean existsByStudentAndLecture_Subject(Student student, Subject subject);

    boolean existsByLecture(Lecture lecture);
}
