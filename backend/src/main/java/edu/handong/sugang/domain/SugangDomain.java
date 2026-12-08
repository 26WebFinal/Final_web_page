package edu.handong.sugang.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.time.ZoneId;
import java.util.Arrays;

public class SugangDomain {

    public enum Day {
        MON, TUE, WED, THU, FRI
    }

    public enum RegisterStatus {
        APPLIED, CONFIRMED
    }

    public enum Level {
        EASY("쉬움", 10), NORMAL("보통", 7), HARD("어려움", 5);

        private final String label;
        private final int seconds;

        Level(String label, int seconds) {
            this.label = label;
            this.seconds = seconds;
        }

        public String getLabel() { return label; }
        public int getSeconds() { return seconds; }
    }

    @Entity(name = "Student")
    @Table(name = "student")
    public static class Student {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(nullable = false, unique = true)
        private String studentNum;

        @Column(nullable = false)
        private String name;

        @Column(nullable = false, unique = true)
        private String email;

        private String major;

        protected Student() {
        }

        public Student(String studentNum, String name, String email, String major) {
            this.studentNum = studentNum;
            this.name = name;
            this.email = email;
            this.major = major;
        }

        public Long getId() { return id; }
        public String getStudentNum() { return studentNum; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getMajor() { return major; }
    }

    @Entity(name = "Professor")
    @Table(name = "professor")
    public static class Professor {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(nullable = false)
        private String name;

        @Column(nullable = false, unique = true)
        private String email;

        private String major;

        protected Professor() {
        }

        public Professor(String name, String email, String major) {
            this.name = name;
            this.email = email;
            this.major = major;
        }

        public Long getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getMajor() { return major; }
    }

    @Entity(name = "Subject")
    @Table(name = "subject")
    public static class Subject {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(nullable = false, unique = true)
        private String name;

        @Column(nullable = false)
        private int credit;

        private String major;

        protected Subject() {
        }

        public Subject(String name, int credit, String major) {
            this.name = name;
            this.credit = credit;
            this.major = major;
        }

        public Long getId() { return id; }
        public String getName() { return name; }
        public int getCredit() { return credit; }
        public String getMajor() { return major; }
    }

    @Entity(name = "Lecture")
    @Table(name = "lecture", uniqueConstraints = @UniqueConstraint(columnNames = {"subject_id", "class_num"}))
    public static class Lecture {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "subject_id", nullable = false)
        private Subject subject;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "professor_id", nullable = false)
        private Professor professor;

        @Column(name = "class_num", nullable = false)
        private int classNum;

        @Column(nullable = false)
        private int maxCount;

        @Column(nullable = false)
        private int nowCount;

        @OneToMany(mappedBy = "lecture", cascade = CascadeType.ALL, orphanRemoval = true)
        private List<LectureTime> times = new ArrayList<>();

        protected Lecture() {
        }

        public Lecture(Subject subject, Professor professor, int classNum, int maxCount) {
            this.subject = subject;
            this.professor = professor;
            this.classNum = classNum;
            this.maxCount = maxCount;
            this.nowCount = 0;
        }

        public void addTime(Day day, int period) {
            times.add(new LectureTime(this, day, period));
        }

        public void replaceTimes(List<LectureTime> newTimes) {
            times.clear();
            for (LectureTime t : newTimes) {
                addTime(t.getDay(), t.getPeriod());
            }
        }

        public void changeMaxCount(int maxCount) {
            this.maxCount = maxCount;
        }

        public boolean isFull() {
            return nowCount >= maxCount;
        }

        public void increaseCount() {
            nowCount++;
        }

        public void decreaseCount() {
            if (nowCount > 0) {
                nowCount--;
            }
        }

        public boolean overlaps(List<LectureTime> others) {
            for (LectureTime a : times) {
                for (LectureTime b : others) {
                    if (a.sameSlot(b)) {
                        return true;
                    }
                }
            }
            return false;
        }

        public Long getId() { return id; }
        public Subject getSubject() { return subject; }
        public Professor getProfessor() { return professor; }
        public int getClassNum() { return classNum; }
        public int getMaxCount() { return maxCount; }
        public int getNowCount() { return nowCount; }
        public List<LectureTime> getTimes() { return times; }
    }

    @Entity(name = "LectureTime")
    @Table(name = "lecture_time", uniqueConstraints = @UniqueConstraint(columnNames = {"lecture_id", "week_day", "period"}))
    public static class LectureTime {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "lecture_id", nullable = false)
        private Lecture lecture;

        @Enumerated(EnumType.STRING)
        @Column(name = "week_day", nullable = false, length = 3)
        private Day day;

        @Column(nullable = false)
        private int period;

        protected LectureTime() {
        }

        public LectureTime(Lecture lecture, Day day, int period) {
            this.lecture = lecture;
            this.day = day;
            this.period = period;
        }

        public boolean sameSlot(LectureTime other) {
            return day == other.day && period == other.period;
        }

        public Long getId() { return id; }
        public Lecture getLecture() { return lecture; }
        public Day getDay() { return day; }
        public int getPeriod() { return period; }
    }

    @Entity(name = "Registration")
    @Table(name = "registration", uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "lecture_id"}))
    public static class Registration {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "student_id", nullable = false)
        private Student student;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "lecture_id", nullable = false)
        private Lecture lecture;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false, length = 10)
        private RegisterStatus status;

        @Column(nullable = false)
        private LocalDateTime createdAt;

        protected Registration() {
        }

        public Registration(Student student, Lecture lecture) {
            this.student = student;
            this.lecture = lecture;
            this.status = RegisterStatus.APPLIED;
            this.createdAt = LocalDateTime.now();
        }

        public void confirm() {
            this.status = RegisterStatus.CONFIRMED;
        }

        public Long getId() { return id; }
        public Student getStudent() { return student; }
        public Lecture getLecture() { return lecture; }
        public RegisterStatus getStatus() { return status; }
        public LocalDateTime getCreatedAt() { return createdAt; }
    }

    @Entity(name = "PracticeRecord")
    @Table(name = "practice_record")
    public static class PracticeRecord {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "student_id", nullable = false)
        private Student student;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false, length = 10)
        private Level level;

        @Column(nullable = false)
        private String priorityIds;

        @Column(nullable = false)
        private long startMs;

        @Column(nullable = false)
        private long delayMs;

        @Column(nullable = false)
        private boolean finished;

        private int successCount;

        private boolean success;

        private long elapsedMs;

        @Column(nullable = false)
        private LocalDateTime createdAt;

        protected PracticeRecord() {
        }

        public PracticeRecord(Student student, Level level, String priorityIds, long startMs, long delayMs) {
            this.student = student;
            this.level = level;
            this.priorityIds = priorityIds;
            this.startMs = startMs;
            this.delayMs = delayMs;
            this.finished = false;
            this.createdAt = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
        }

        public void finish(int successCount, long elapsedMs) {
            this.finished = true;
            this.successCount = successCount;
            this.success = successCount >= 8;
            this.elapsedMs = elapsedMs;
        }

        public List<Long> getPriorityList() {
            return Arrays.stream(priorityIds.split(",")).map(Long::valueOf).toList();
        }

        public Long getId() { return id; }
        public Student getStudent() { return student; }
        public Level getLevel() { return level; }
        public long getStartMs() { return startMs; }
        public long getDelayMs() { return delayMs; }
        public boolean isFinished() { return finished; }
        public int getSuccessCount() { return successCount; }
        public boolean isSuccess() { return success; }
        public long getElapsedMs() { return elapsedMs; }
        public LocalDateTime getCreatedAt() { return createdAt; }
    }
}
