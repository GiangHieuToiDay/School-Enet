package com.education.fschool.repository;

import com.education.fschool.entity.School;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SchoolRepository extends JpaRepository<School, Long> {
    boolean existsByNameAndAddress(String name, String address);
}