package edu.handong.sugang.domain;

import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"lecture_id", "week_day", "period"}))
public class LectureTime {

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
