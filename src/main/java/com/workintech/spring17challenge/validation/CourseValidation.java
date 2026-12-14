package com.workintech.spring17challenge.validation;

import com.workintech.spring17challenge.entity.Course;
import com.workintech.spring17challenge.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class CourseValidation {

    public static void validateCourse(Course course) {
        if (course.getId() == null || course.getName() == null || course.getCredit() == null || course.getGrade() == null) {
            throw new ApiException("Ders bilgileri eksik", HttpStatus.BAD_REQUEST);
        }
        if (course.getCredit() < 0 || course.getCredit() > 4) {
            throw new ApiException("Kredi 0 ile 4 arasında olmalı: " + course.getCredit(), HttpStatus.BAD_REQUEST);
        }
    }

    public static void checkCourseFound(Course course, String info) {
        if (course == null) {
            throw new ApiException("Ders bulunmadı: " + info, HttpStatus.NOT_FOUND);
        }
    }
}
