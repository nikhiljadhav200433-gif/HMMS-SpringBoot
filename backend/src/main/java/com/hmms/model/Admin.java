package com.hmms.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "tbladmin")
@Data
public class Admin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "AdminName")
    private String adminName;

    @Column(name = "UserName", unique = true)
    private String userName;

    @Column(name = "MobileNumber")
    private Long mobileNumber;

    @Column(name = "Email")
    private String email;

    @Column(name = "Password")
    private String password;

    @CreationTimestamp
    @Column(name = "AdminRegdate", updatable = false)
    private LocalDateTime adminRegdate;
}
