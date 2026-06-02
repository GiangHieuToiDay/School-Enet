package com.education.fschool.service.impl;

import com.education.fschool.dto.request.BatchMarkRequest;
import com.education.fschool.dto.request.MarkRequest;
import com.education.fschool.dto.response.AcademicPerformanceResponse;
import com.education.fschool.dto.response.GpaResponse;
import com.education.fschool.dto.response.MarkResponse;
import com.education.fschool.entity.*;
import com.education.fschool.exception.AppException;
import com.education.fschool.exception.ErrorCode;
import com.education.fschool.mapper.MarkMapper;
import com.education.fschool.repository.*;
import com.education.fschool.service.MarkService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MarkServiceImpl implements MarkService {

    MarkRepository repository;
    StudentRepository studentRepository;
    SubjectRepository subjectRepository;
    TeacherRepository teacherRepository;
    AcademicYearRepository academicYearRepository;
    ClazzRepository clazzRepository;
    ClassSubscriptionRepository classSubscriptionRepository;
    TeacherClassSubjectRepository teacherClassSubjectRepository;
    MarkMapper mapper;

    @Override
    @Transactional
    public MarkResponse create(MarkRequest request) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new AppException(ErrorCode.STUDENT_NOT_FOUND));
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new AppException(ErrorCode.SUBJECT_NOT_FOUND));
        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new AppException(ErrorCode.TEACHER_NOT_FOUND));
        AcademicYear academicYear = academicYearRepository.findById(request.getAcademicYearId())
                .orElseThrow(() -> new AppException(ErrorCode.ACADEMIC_YEAR_NOT_FOUND));
        Clazz clazz = clazzRepository.findById(request.getClassId())
                .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND));
        validateMarkRequest(request, academicYear);
        Mark entity = buildMarkEntity(request, student, subject, teacher, academicYear, clazz);
        return mapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public List<MarkResponse> createBatch(BatchMarkRequest request) {
        List<MarkResponse> results = new ArrayList<>();
        for (BatchMarkRequest.StudentScoreItem item : request.getScores()) {
            MarkRequest singleRequest = MarkRequest.builder()
                    .studentId(item.getStudentId())
                    .subjectId(request.getSubjectId())
                    .teacherId(request.getTeacherId())
                    .academicYearId(request.getAcademicYearId())
                    .classId(request.getClassId())
                    .semester(request.getSemester())
                    .markType(request.getMarkType())
                    .score(item.getScore())
                    .build();
            results.add(create(singleRequest));
        }
        return results;
    }

    @Override
    public MarkResponse getById(Long id) {
        return mapper.toResponse(repository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.MARK_NOT_FOUND)));
    }

    @Override
    public List<MarkResponse> getByStudentId(Long studentId) {
        return repository.findByStudentId(studentId).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MarkResponse> getByStudentAndSubject(Long studentId, Long subjectId) {
        return repository.findByStudentIdAndSubjectId(studentId, subjectId).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MarkResponse> getByClassAndSubjectAndSemester(Long classId, Long subjectId, Integer semester) {
        return repository.findByClazzIdAndSubjectIdAndSemester(classId, subjectId, semester).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public MarkResponse update(Long id, MarkRequest request) {
        Mark existing = repository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.MARK_NOT_FOUND));
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new AppException(ErrorCode.STUDENT_NOT_FOUND));
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new AppException(ErrorCode.SUBJECT_NOT_FOUND));
        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new AppException(ErrorCode.TEACHER_NOT_FOUND));
        AcademicYear academicYear = academicYearRepository.findById(request.getAcademicYearId())
                .orElseThrow(() -> new AppException(ErrorCode.ACADEMIC_YEAR_NOT_FOUND));
        Clazz clazz = clazzRepository.findById(request.getClassId())
                .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND));
        validateMarkRequest(request, academicYear);
        Mark entity = buildMarkEntity(request, student, subject, teacher, academicYear, clazz);
        entity.setId(id);
        entity.setCreatedAt(existing.getCreatedAt());
        return mapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Mark entity = repository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.MARK_NOT_FOUND));
        repository.delete(entity);
    }

    @Override
    public GpaResponse calculateGpa(Long studentId, Long academicYearId, Integer semester) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new AppException(ErrorCode.STUDENT_NOT_FOUND));
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
                .orElseThrow(() -> new AppException(ErrorCode.ACADEMIC_YEAR_NOT_FOUND));

        List<Mark> marks = repository.findByStudentIdAndAcademicYearIdAndSemester(studentId, academicYearId, semester);

        Map<Long, List<Mark>> marksBySubject = marks.stream()
                .collect(Collectors.groupingBy(m -> m.getSubject().getId()));

        List<GpaResponse.SubjectGpa> subjectGpas = new ArrayList<>();
        BigDecimal totalWeighted = BigDecimal.ZERO;
        BigDecimal totalWeight = BigDecimal.ZERO;

        for (Map.Entry<Long, List<Mark>> entry : marksBySubject.entrySet()) {
            Subject subject = entry.getValue().get(0).getSubject();
            BigDecimal weightedSum = BigDecimal.ZERO;
            BigDecimal weightSum = BigDecimal.ZERO;

            for (Mark mark : entry.getValue()) {
                BigDecimal weight = BigDecimal.valueOf(mark.getMultiplier());
                weightedSum = weightedSum.add(mark.getScore().multiply(weight));
                weightSum = weightSum.add(weight);
            }

            BigDecimal subjectGpa = weightSum.compareTo(BigDecimal.ZERO) > 0
                    ? weightedSum.divide(weightSum, 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            subjectGpas.add(GpaResponse.SubjectGpa.builder()
                    .subjectId(subject.getId())
                    .subjectName(subject.getName())
                    .gpa(subjectGpa)
                    .build());

            totalWeighted = totalWeighted.add(subjectGpa);
            totalWeight = totalWeight.add(BigDecimal.ONE);
        }

        BigDecimal overallGpa = totalWeight.compareTo(BigDecimal.ZERO) > 0
                ? totalWeighted.divide(totalWeight, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return GpaResponse.builder()
                .studentId(studentId)
                .studentName(student.getFullName())
                .academicYearId(academicYearId)
                .academicYearName(academicYear.getYearName())
                .semester(semester)
                .subjects(subjectGpas)
                .overallGpa(overallGpa)
                .build();
    }

    @Override
    public GpaResponse calculateYearGpa(Long studentId, Long academicYearId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new AppException(ErrorCode.STUDENT_NOT_FOUND));
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
                .orElseThrow(() -> new AppException(ErrorCode.ACADEMIC_YEAR_NOT_FOUND));

        List<Mark> marks = repository.findByStudentIdAndAcademicYearId(studentId, academicYearId);

        Map<Long, List<Mark>> marksBySubject = marks.stream()
                .collect(Collectors.groupingBy(m -> m.getSubject().getId()));

        List<GpaResponse.SubjectGpa> subjectGpas = new ArrayList<>();
        BigDecimal totalWeighted = BigDecimal.ZERO;
        BigDecimal totalWeight = BigDecimal.ZERO;

        for (Map.Entry<Long, List<Mark>> entry : marksBySubject.entrySet()) {
            Subject subject = entry.getValue().get(0).getSubject();

            Map<Integer, List<Mark>> bySemester = entry.getValue().stream()
                    .collect(Collectors.groupingBy(Mark::getSemester));

            List<Mark> sem1Marks = bySemester.get(1);
            List<Mark> sem2Marks = bySemester.get(2);
            boolean hasSem1 = sem1Marks != null && !sem1Marks.isEmpty();
            boolean hasSem2 = sem2Marks != null && !sem2Marks.isEmpty();

            BigDecimal yearGpa;
            if (hasSem1 && hasSem2) {
                BigDecimal semester1Gpa = calculateSemesterGpa(sem1Marks);
                BigDecimal semester2Gpa = calculateSemesterGpa(sem2Marks);
                // ĐTBmcn = (ĐTBmhk1 + ĐTBmhk2 * 2) / 3
                yearGpa = (semester1Gpa.add(semester2Gpa.multiply(BigDecimal.valueOf(2))))
                        .divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);
            } else if (hasSem1) {
                yearGpa = calculateSemesterGpa(sem1Marks);
            } else if (hasSem2) {
                yearGpa = calculateSemesterGpa(sem2Marks);
            } else {
                yearGpa = BigDecimal.ZERO;
            }

            subjectGpas.add(GpaResponse.SubjectGpa.builder()
                    .subjectId(subject.getId())
                    .subjectName(subject.getName())
                    .gpa(yearGpa)
                    .build());

            totalWeighted = totalWeighted.add(yearGpa);
            totalWeight = totalWeight.add(BigDecimal.ONE);
        }

        BigDecimal overallGpa = totalWeight.compareTo(BigDecimal.ZERO) > 0
                ? totalWeighted.divide(totalWeight, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return GpaResponse.builder()
                .studentId(studentId)
                .studentName(student.getFullName())
                .academicYearId(academicYearId)
                .academicYearName(academicYear.getYearName())
                .semester(null)
                .subjects(subjectGpas)
                .overallGpa(overallGpa)
                .build();
    }

    @Override
    public AcademicPerformanceResponse classifySemesterPerformance(Long studentId, Long academicYearId, Integer semester) {
        GpaResponse gpa = calculateGpa(studentId, academicYearId, semester);
        return buildPerformanceResponse(gpa, studentId, academicYearId, semester);
    }

    @Override
    public AcademicPerformanceResponse classifyYearPerformance(Long studentId, Long academicYearId) {
        GpaResponse gpa = calculateYearGpa(studentId, academicYearId);
        return buildPerformanceResponse(gpa, studentId, academicYearId, null);
    }

    private AcademicPerformanceResponse buildPerformanceResponse(GpaResponse gpa, Long studentId, Long academicYearId, Integer semester) {
        String rank = classifyAcademicRank(gpa);
        List<AcademicPerformanceResponse.SubjectPerformance> subjectPerformances = gpa.getSubjects().stream()
                .map(s -> AcademicPerformanceResponse.SubjectPerformance.builder()
                        .subjectId(s.getSubjectId())
                        .subjectName(s.getSubjectName())
                        .gpa(s.getGpa())
                        .build())
                .collect(Collectors.toList());

        return AcademicPerformanceResponse.builder()
                .studentId(studentId)
                .studentName(gpa.getStudentName())
                .academicYearId(academicYearId)
                .academicYearName(gpa.getAcademicYearName())
                .semester(semester)
                .overallGpa(gpa.getOverallGpa())
                .academicRank(rank)
                .subjects(subjectPerformances)
                .build();
    }

    private String classifyAcademicRank(GpaResponse gpa) {
        BigDecimal overallGpa = gpa.getOverallGpa();

        if (overallGpa.compareTo(BigDecimal.valueOf(8.0)) >= 0) {
            return "TỐT";
        }
        if (overallGpa.compareTo(BigDecimal.valueOf(6.5)) >= 0) {
            return "KHÁ";
        }
        if (overallGpa.compareTo(BigDecimal.valueOf(5.0)) >= 0) {
            return "ĐẠT";
        }
        return "CHƯA ĐẠT";
    }

    private BigDecimal calculateSemesterGpa(List<Mark> marks) {
        if (marks == null || marks.isEmpty()) return BigDecimal.ZERO;

        BigDecimal weightedSum = BigDecimal.ZERO;
        BigDecimal weightSum = BigDecimal.ZERO;

        for (Mark mark : marks) {
            BigDecimal weight = BigDecimal.valueOf(mark.getMultiplier());
            weightedSum = weightedSum.add(mark.getScore().multiply(weight));
            weightSum = weightSum.add(weight);
        }

        return weightSum.compareTo(BigDecimal.ZERO) > 0
                ? weightedSum.divide(weightSum, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
    }

    private void validateMarkRequest(MarkRequest request, AcademicYear academicYear) {
        if (!classSubscriptionRepository.existsByStudentIdAndClazzId(request.getStudentId(), request.getClassId())) {
            throw new AppException(ErrorCode.STUDENT_NOT_IN_CLASS);
        }
        if (!teacherClassSubjectRepository.existsByTeacherIdAndClazzIdAndSubjectId(
                request.getTeacherId(), request.getClassId(), request.getSubjectId())) {
            throw new AppException(ErrorCode.TEACHER_NOT_ASSIGNED_TO_SUBJECT);
        }
        if (request.getScore().compareTo(BigDecimal.ZERO) < 0 || request.getScore().compareTo(BigDecimal.valueOf(10.0)) > 0) {
            throw new AppException(ErrorCode.INVALID_SCORE);
        }

        String markType = request.getMarkType();
        Set<String> validTypes = Set.of("ORAL", "FIFTEEN_MIN", "ONE_PERIOD", "MID_TERM", "FINAL_TERM");
        if (!validTypes.contains(markType)) {
            throw new AppException(ErrorCode.INVALID_MARK_TYPE);
        }
        if (request.getSemester() != 1 && request.getSemester() != 2) {
            throw new AppException(ErrorCode.INVALID_SEMESTER);
        }

        if (academicYear.getStartYear() != null && academicYear.getStartYear() > java.time.LocalDate.now().getYear()) {
            throw new AppException(ErrorCode.CANNOT_ENTER_MARK_FUTURE_YEAR);
        }

        if ("FINAL_TERM".equals(markType) && repository.existsByStudentIdAndSubjectIdAndSemesterAndAcademicYearIdAndMarkType(
                request.getStudentId(), request.getSubjectId(), request.getSemester(), request.getAcademicYearId(), "FINAL_TERM")) {
            throw new AppException(ErrorCode.FINAL_MARK_ALREADY_EXISTS);
        }
    }

    private Mark buildMarkEntity(MarkRequest request, Student student, Subject subject,
                                  Teacher teacher, AcademicYear academicYear, Clazz clazz) {
        return Mark.builder()
                .student(student)
                .subject(subject)
                .teacher(teacher)
                .academicYear(academicYear)
                .clazz(clazz)
                .semester(request.getSemester())
                .markType(request.getMarkType())
                .score(request.getScore())
                .multiplier(resolveMultiplier(request.getMarkType()))
                .build();
    }

    private int resolveMultiplier(String markType) {
        return switch (markType) {
            case "ORAL", "FIFTEEN_MIN" -> 1;
            case "ONE_PERIOD", "MID_TERM" -> 2;
            case "FINAL_TERM" -> 3;
            default -> 1;
        };
    }
}
