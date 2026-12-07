package com.institute;
import jakarta.persistence.*; import jakarta.validation.constraints.*;
@Entity public class Trainer { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@NotBlank @Column(nullable=false,unique=true) public String trainerCode;
@NotBlank @Column(nullable=false) public String fullName;
@NotBlank @Email @Column(nullable=false) public String email;
@NotBlank @Pattern(regexp="[+0-9 ()-]{7,20}") @Column(nullable=false) public String phone;
public String expertise; @NotNull @Column(nullable=false) public Boolean active; }
