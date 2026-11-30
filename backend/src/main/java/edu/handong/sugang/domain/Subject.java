package edu.handong.sugang.domain;

import jakarta.persistence.*;

@Entity
public class Subject {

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
