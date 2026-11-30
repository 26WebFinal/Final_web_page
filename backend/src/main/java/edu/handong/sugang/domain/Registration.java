package edu.handong.sugang.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// 수강신청 (학생 N : M 분반을 풀어낸 엔티티)
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "lecture_id"}))
public class Registration {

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
