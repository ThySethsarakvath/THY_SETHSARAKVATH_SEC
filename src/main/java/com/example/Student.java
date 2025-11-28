package com.example;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Student model class representing a student entity.
 * This is the Model in the MVVM pattern.
 * Uses Lombok annotations to reduce boilerplate code.
 */
@Data
@NoArgsConstructor
public class Student {
    private String firstName;
    private String lastName;
    private String email;
    private LocalDate birthDate;
    
    // Constructor for backward compatibility (firstName, lastName only)
    public Student(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = "";
        this.birthDate = null;
    }
    
    // Full constructor (manually added instead of @AllArgsConstructor to avoid conflict)
    public Student(String firstName, String lastName, String email, LocalDate birthDate) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.birthDate = birthDate;
    }
    
    // Getters and Setters for IDE support
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public LocalDate getBirthDate() {
        return birthDate;
    }
    
    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }
    
    /**
     * Returns the full name by combining first and last name.
     * @return Full name of the student
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    @Override
    public String toString() {
        return getFullName();
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Student student = (Student) obj;
        return firstName.equals(student.firstName) && 
               lastName.equals(student.lastName) &&
               (email != null ? email.equals(student.email) : student.email == null) &&
               (birthDate != null ? birthDate.equals(student.birthDate) : student.birthDate == null);
    }
    
    @Override
    public int hashCode() {
        int result = firstName.hashCode() + lastName.hashCode();
        result = 31 * result + (email != null ? email.hashCode() : 0);
        result = 31 * result + (birthDate != null ? birthDate.hashCode() : 0);
        return result;
    }
}