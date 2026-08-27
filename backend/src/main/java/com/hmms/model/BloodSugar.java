package com.hmms.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "tblsugar")
@Data
public class BloodSugar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "MemberID")
    private Long memberId;

    @Column(name = "Typeoftest")
    private String typeoftest;

    @Column(name = "BloodSugar")
    private Integer bloodSugar;

    @CreationTimestamp
    @Column(name = "EnterDate", updatable = false)
    private LocalDateTime enterDate;
}
