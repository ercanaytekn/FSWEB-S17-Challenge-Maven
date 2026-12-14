package com.workintech.spring17challenge.controller;

import com.workintech.spring17challenge.entity.*;
import com.workintech.spring17challenge.validation.CourseValidation;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/courses")
@CrossOrigin(origins = "*")
public class CourseController {

    private List<Course> courses;

    private LowCourseGpa lowCourseGpa;
    private MediumCourseGpa mediumCourseGpa;
    private HighCourseGpa highCourseGpa;

    @Autowired
    public CourseController(LowCourseGpa lowCourseGpa, MediumCourseGpa mediumCourseGpa, HighCourseGpa highCourseGpa) {
        this.lowCourseGpa = lowCourseGpa;
        this.mediumCourseGpa = mediumCourseGpa;
        this.highCourseGpa = highCourseGpa;
    }

    @PostConstruct
    public void init() {
        courses = new ArrayList<>();
    }

    @GetMapping
    public List<Course> getAll() {
        return courses;
    }

    @GetMapping("/{name}")
    public Course getByName(@PathVariable String name) {
        Course found = findByName(name);
        CourseValidation.checkCourseFound(found, name);
        return found;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse save(@RequestBody Course course) {
        CourseValidation.validateCourse(course);

        Course existing = findByName(course.getName());
        if (existing != null) {
            return new CourseResponse(existing, calculateTotalGpa(existing));
        }

        courses.add(course);
        return new CourseResponse(course, calculateTotalGpa(course));
    }

    @PutMapping("/{id}")
    public CourseResponse update(@PathVariable Integer id, @RequestBody Course course) {
        CourseValidation.validateCourse(course);

        Course existing = findById(id);
        CourseValidation.checkCourseFound(existing, "id " + id);

        course.setId(id);
        courses.set(courses.indexOf(existing), course);
        return new CourseResponse(course, calculateTotalGpa(course));
    }

    @DeleteMapping("/{id}")
    public Course delete(@PathVariable Integer id) {
        Course existing = findById(id);
        CourseValidation.checkCourseFound(existing, "id " + id);

        courses.remove(existing);
        return existing;
    }

    private Course findByName(String name) {
        for (Course course : courses) {
            if (course.getName().equalsIgnoreCase(name)) {
                return course;
            }
        }
        return null;
    }

    private Course findById(Integer id) {
        for (Course course : courses) {
            if (course.getId().equals(id)) {
                return course;
            }
        }
        return null;
    }

    private Integer calculateTotalGpa(Course course) {
        int coefficient = course.getGrade().getCoefficient();
        int credit = course.getCredit();

        if (credit <= 2) {
            return coefficient * credit * lowCourseGpa.getGpa();
        } else if (credit == 3) {
            return coefficient * credit * mediumCourseGpa.getGpa();
        } else {
            return coefficient * credit * highCourseGpa.getGpa();
        }
    }
}