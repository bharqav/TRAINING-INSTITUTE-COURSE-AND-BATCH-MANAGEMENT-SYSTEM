package com.institute;
import jakarta.persistence.*; import jakarta.validation.constraints.*; import java.time.LocalDate;
@Entity public class Student { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@NotBlank @Column(nullable=false,unique=true) public String studentCode;
@NotBlank @Column(nullable=false) public String fullName;
@NotBlank @Email @Column(nullable=false) public String email;
@NotBlank @Pattern(regexp="[+0-9 ()-]{7,20}") @Column(nullable=false) public String phone;
public String qualification; @NotNull @Column(nullable=false) public LocalDate registrationDate;
@NotBlank @Column(nullable=false) public String status; }
