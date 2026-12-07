package com.institute;
import jakarta.persistence.*; import jakarta.validation.constraints.*; import java.time.LocalDate; import java.math.BigDecimal;
@Entity public class Enrolment { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@NotNull @ManyToOne(optional=false) @JoinColumn(name="student_id",nullable=false) public Student student;
@NotNull @ManyToOne(optional=false) @JoinColumn(name="batch_id",nullable=false) public Batch batch;
@NotNull @Column(nullable=false) public LocalDate enrolmentDate;
@NotBlank @Column(nullable=false) public String status;
@Column(precision=5,scale=2) public BigDecimal attendancePercentage;
@Column(length=2000) public String remarks; @Column(columnDefinition="TEXT") public String attendance; }
