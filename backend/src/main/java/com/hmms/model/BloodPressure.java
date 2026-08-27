package com.hmms.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "tblbp")
@Data
public class BloodPressure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "MemberID")
    private Long memberId;

    @Column(name = "SYS")
    private Integer sys;

    @Column(name = "DIA")
    private Integer dia;

    @Column(name = "Pulses")
    private Integer pulses;

    @CreationTimestamp
    @Column(name = "EnterDate", updatable = false)
    private LocalDateTime enterDate;
}
