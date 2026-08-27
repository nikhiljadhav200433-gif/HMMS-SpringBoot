package com.hmms.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "tbltemp")
@Data
public class BodyTemperature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "MemberID")
    private Long memberId;

    @Column(name = "BodyTemparture")
    private Integer bodyTemperature;

    @CreationTimestamp
    @Column(name = "EnterDate", updatable = false)
    private LocalDateTime enterDate;
}
