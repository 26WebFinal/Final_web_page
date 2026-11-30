package edu.handong.sugang.domain;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

// 분반
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"subject_id", "class_num"}))
public class Lecture {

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
