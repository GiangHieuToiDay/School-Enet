package com.education.fschool.repository;

import com.education.fschool.entity.ParentStudent;
import com.education.fschool.entity.ParentStudent.ParentStudentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ParentStudentRepository extends JpaRepository<ParentStudent, ParentStudentId> {

}