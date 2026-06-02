package com.education.fschool.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "academic_years")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcademicYear {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "year_name", nullable = false, length = 20)
    private String yearName; // e.g., 2023-2024

    @Column(name = "start_year")
    private Integer startYear;

    @Column(name = "end_year")
    private Integer endYear;

    @Column(length = 20)
    private String status;


    @PrePersist
    public void setStatus() {
        this.status = "ACTIVE";
    }
}
