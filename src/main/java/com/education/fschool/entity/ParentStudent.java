package com.education.fschool.entity;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;

@Entity
@Table(name = "parent_student")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParentStudent {

    @EmbeddedId
    private ParentStudentId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("parentId")
    @JoinColumn(name = "parent_id")
    private Parent parent;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("studentId")
    @JoinColumn(name = "student_id")
    private Student student;

    @Column(length = 50)
    private String relationship;

    @Column(name = "is_primary")
    private Boolean isPrimary = true;

    @Embeddable
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class ParentStudentId implements Serializable {
        @Column(name = "parent_id")
        private Long parentId;

        @Column(name = "student_id")
        private Long studentId;
    }
}
