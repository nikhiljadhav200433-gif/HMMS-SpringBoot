package com.hmms.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "tbluser")
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "FullName")
    private String fullName;

    @Column(name = "MobileNumber")
    private Long mobileNumber;

    @Column(name = "Email", unique = true)
    private String email;

    @Column(name = "Password")
    private String password;

    @CreationTimestamp
    @Column(name = "RegDate", updatable = false)
    private LocalDateTime regDate;
}
