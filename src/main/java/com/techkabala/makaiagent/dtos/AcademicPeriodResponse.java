package com.techkabala.makaiagent.dtos;


public record AcademicPeriodResponse(
        String academicYear,
        String semester,
        String studyYear,
        String enrollmentStatus,
        boolean enrolled
) {}
