package edu.handong.sugang.config;

import edu.handong.sugang.domain.*;
import edu.handong.sugang.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// 테이블이 비어 있을 때만 시연용 seed 데이터를 넣는다
@Component
public class DataInitializer implements CommandLineRunner {

    private final ProfessorRepository professorRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final LectureRepository lectureRepository;

    public DataInitializer(ProfessorRepository professorRepository, StudentRepository studentRepository,
                           SubjectRepository subjectRepository, LectureRepository lectureRepository) {
        this.professorRepository = professorRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.lectureRepository = lectureRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (professorRepository.count() > 0) {
            return;
        }
        Professor kim = professorRepository.save(new Professor("김교수", "kim@handong.ac.kr", "컴퓨터공학"));
        Professor lee = professorRepository.save(new Professor("이교수", "lee@handong.ac.kr", "컴퓨터공학"));
        Professor park = professorRepository.save(new Professor("박교수", "park@handong.ac.kr", "컴퓨터공학"));
        Professor choi = professorRepository.save(new Professor("최교수", "choi@handong.ac.kr", "수학"));
        Professor jung = professorRepository.save(new Professor("정교수", "jung@handong.ac.kr", "교양"));

        studentRepository.save(new Student("22500001", "홍길동", "student@handong.ac.kr", "컴퓨터공학"));
        studentRepository.save(new Student("22500002", "김한동", "student2@handong.ac.kr", "컴퓨터공학"));

        Subject ds = subjectRepository.save(new Subject("자료구조", 3, "컴퓨터공학"));
        Subject web = subjectRepository.save(new Subject("웹서비스개발", 3, "컴퓨터공학"));
        Subject arch = subjectRepository.save(new Subject("컴퓨터구조", 3, "컴퓨터공학"));
        Subject db = subjectRepository.save(new Subject("데이터베이스", 3, "컴퓨터공학"));
        Subject la = subjectRepository.save(new Subject("선형대수", 3, "수학"));
        Subject eng = subjectRepository.save(new Subject("영어회화", 2, "교양"));

        lecture(ds, kim, 1, 30, Day.MON, 1, Day.WED, 1);
        lecture(ds, lee, 2, 30, Day.TUE, 3, Day.THU, 3);
        lecture(web, park, 1, 40, Day.MON, 3, Day.MON, 4);
        lecture(arch, kim, 1, 35, Day.TUE, 5, Day.FRI, 5);
        lecture(db, lee, 1, 30, Day.WED, 2, Day.FRI, 2);
        lecture(la, choi, 1, 50, Day.THU, 6, Day.THU, 7);
        lecture(eng, jung, 1, 25, Day.FRI, 8, null, 0);
    }

    private void lecture(Subject s, Professor p, int classNum, int max, Day d1, int p1, Day d2, int p2) {
        Lecture l = new Lecture(s, p, classNum, max);
        l.addTime(d1, p1);
        if (d2 != null) {
            l.addTime(d2, p2);
        }
        lectureRepository.save(l);
    }
}
