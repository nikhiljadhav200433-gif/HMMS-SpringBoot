package com.hmms.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "tblrange")
@Data
public class Range {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "TestName")
    private String testName;

    @Column(name = "Description", columnDefinition = "MEDIUMTEXT")
    private String description;

    @CreationTimestamp
    @Column(name = "CreationDate", updatable = false)
    private LocalDateTime creationDate;
}
