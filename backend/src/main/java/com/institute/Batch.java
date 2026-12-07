package com.institute;
import jakarta.persistence.*; import jakarta.validation.constraints.*; import java.time.LocalDate;
@Entity public class Batch { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@NotBlank @Column(nullable=false,unique=true) public String batchCode;
@NotNull @ManyToOne(optional=false) @JoinColumn(name="course_id",nullable=false) public Course course;
@NotNull @ManyToOne(optional=false) @JoinColumn(name="trainer_id",nullable=false) public Trainer trainer;
@NotNull @Column(nullable=false) public LocalDate startDate;
@NotNull @Column(nullable=false) public LocalDate endDate;
@NotBlank @Column(nullable=false) public String mode;
@NotNull @Min(1) @Column(nullable=false) public Integer capacity;
@NotBlank @Column(nullable=false) public String status; }
