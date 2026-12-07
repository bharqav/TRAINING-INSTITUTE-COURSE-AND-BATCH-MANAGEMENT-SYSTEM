package com.institute;
import jakarta.persistence.*; import jakarta.validation.constraints.*; import java.math.BigDecimal;
@Entity public class Course { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@NotBlank @Column(nullable=false,unique=true) public String courseCode;
@NotBlank @Column(nullable=false) public String title;
@NotBlank @Column(nullable=false) public String category;
@NotNull @Min(1) @Column(nullable=false) public Integer durationHours;
@NotNull @DecimalMin("0") @Column(nullable=false,precision=12,scale=2) public BigDecimal fee;
@Column(length=2000) public String description; @NotNull @Column(nullable=false) public Boolean active; }
