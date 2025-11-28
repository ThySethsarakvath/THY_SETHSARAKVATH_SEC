package com.example;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.regex.Pattern;

/**
 * StudentViewModel class that acts as the ViewModel in the MVVM pattern.
 * This class exposes properties that the View can bind to and handles
 * the presentation logic.
 */
public class StudentViewModel {
    private final StringProperty firstName = new SimpleStringProperty("");
    private final StringProperty lastName = new SimpleStringProperty("");
    private final StringProperty email = new SimpleStringProperty("");
    private final ObjectProperty<LocalDate> birthDate = new SimpleObjectProperty<>(null);
    private final ObservableList<Student> students = FXCollections.observableArrayList();
    
    // Search property
    private final StringProperty searchQuery = new SimpleStringProperty("");
    
    // Sort properties
    private final ObjectProperty<SortCriteria> sortCriteria = new SimpleObjectProperty<>(SortCriteria.NAME);
    private final ObjectProperty<Boolean> ascendingOrder = new SimpleObjectProperty<>(true);
    
    // Filtered and sorted lists
    private final FilteredList<Student> filteredStudents;
    private final SortedList<Student> sortedStudents;

    // Email validation pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    // Age constraints
    private static final int MINIMUM_AGE = 5;  // Students must be at least 5 years old
    private static final int MAXIMUM_AGE = 120; // Maximum reasonable age

    // Date formatter for search
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Sort criteria enum
    public enum SortCriteria {
        NAME("Name"),
        EMAIL("Email"),
        BIRTHDATE("Birth Date");

        private final String displayName;

        SortCriteria(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    public StudentViewModel() {
        // Initialize filtered list with search predicate
        this.filteredStudents = new FilteredList<>(students);
        this.filteredStudents.setPredicate(this::matchesSearchQuery);
        
        // Initialize sorted list
        this.sortedStudents = new SortedList<>(filteredStudents);
        
        // Set up sorting comparator
        updateSortComparator();
        
        // Listen for sort criteria changes
        sortCriteria.addListener((observable, oldValue, newValue) -> updateSortComparator());
        ascendingOrder.addListener((observable, oldValue, newValue) -> updateSortComparator());
        
        // Listen for search query changes
        searchQuery.addListener((observable, oldValue, newValue) -> applySearchFilter());
    }

    public void IPGroups() {
    // Clear existing students
    students.clear();
    students.add(new Student("Chea", "Panharith", "chea.rith@university.edu", LocalDate.of(2000, 5, 15)));
    students.add(new Student("Hout", "Sitha", "hout.sitha@university.edu", LocalDate.of(2001, 8, 22)));
    students.add(new Student("Kheang", "Ann", "kheang.ann@outlook.com", LocalDate.of(1999, 12, 3)));
    students.add(new Student("Sam", "Sokleap", "sam.leap@outlook.com", LocalDate.of(2000, 3, 30)));
    students.add(new Student("Do", "Davin", "do.davin@gmail.com", LocalDate.of(2001, 7, 18)));
    students.add(new Student("Tat", "Chansereyvong", "tat.vong@gmail.com", LocalDate.of(2005, 6, 20)));
    students.add(new Student("Thy", "Sethasarakvath", "thy.vath@yahoo.com", LocalDate.of(2005, 1, 02)));
    students.add(new Student("Try", "Khemchhun", "try.chhun@yahoo.com", LocalDate.of(2006, 2, 18)));
    students.add(new Student("Virak", "Rith", "virak.rith@university.edu", LocalDate.of(2004, 8, 29)));
}

    /**
     * Applies the search filter to the filtered list.
     */
    private void applySearchFilter() {
        filteredStudents.setPredicate(this::matchesSearchQuery);
    }

    /**
     * Determines if a student matches the current search query.
     */
    private boolean matchesSearchQuery(Student student) {
        String query = searchQuery.get();
        
        // If search query is empty, show all students
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        
        query = query.toLowerCase().trim();
        
        // Check if any field contains the search query
        return (student.getFirstName() != null && student.getFirstName().toLowerCase().contains(query)) ||
               (student.getLastName() != null && student.getLastName().toLowerCase().contains(query)) ||
               (student.getEmail() != null && student.getEmail().toLowerCase().contains(query)) ||
               (student.getBirthDate() != null && DATE_FORMATTER.format(student.getBirthDate()).contains(query)) ||
               (student.getFullName() != null && student.getFullName().toLowerCase().contains(query));
    }

    /**
     * Updates the comparator for the sorted list based on current sort criteria and order.
     */
    private void updateSortComparator() {
        Comparator<Student> comparator = getComparatorForCriteria(sortCriteria.get());
        
        if (!ascendingOrder.get()) {
            comparator = comparator.reversed();
        }
        
        sortedStudents.setComparator(comparator);
    }

    /**
     * Gets the appropriate comparator for the given sort criteria.
     */
    private Comparator<Student> getComparatorForCriteria(SortCriteria criteria) {
        switch (criteria) {
            case EMAIL:
                return Comparator.comparing(student -> {
                    String email = student.getEmail();
                    return email != null ? email : "";
                }, String.CASE_INSENSITIVE_ORDER);
                
            case BIRTHDATE:
                return Comparator.comparing(student -> {
                    LocalDate birthDate = student.getBirthDate();
                    return birthDate != null ? birthDate : LocalDate.MIN;
                });
                
            case NAME:
            default:
                return Comparator.comparing(student -> {
                    String fullName = student.getFullName();
                    return fullName != null ? fullName : "";
                }, String.CASE_INSENSITIVE_ORDER);
        }
    }

    // Property accessors for data binding
    public StringProperty firstNameProperty() {
        return firstName;
    }

    public StringProperty lastNameProperty() {
        return lastName;
    }

    public StringProperty emailProperty() {
        return email;
    }

    public ObjectProperty<LocalDate> birthDateProperty() {
        return birthDate;
    }

    public ObservableList<Student> getStudents() {
        return students;
    }
    
    public SortedList<Student> getSortedStudents() {
        return sortedStudents;
    }
    
    // Search property
    public StringProperty searchQueryProperty() {
        return searchQuery;
    }
    
    public String getSearchQuery() {
        return searchQuery.get();
    }
    
    public void setSearchQuery(String query) {
        searchQuery.set(query);
    }
    
    // Sort properties
    public ObjectProperty<SortCriteria> sortCriteriaProperty() {
        return sortCriteria;
    }
    
    public ObjectProperty<Boolean> ascendingOrderProperty() {
        return ascendingOrder;
    }
    
    public SortCriteria getSortCriteria() {
        return sortCriteria.get();
    }
    
    public void setSortCriteria(SortCriteria criteria) {
        sortCriteria.set(criteria);
    }
    
    public boolean isAscendingOrder() {
        return ascendingOrder.get();
    }
    
    public void setAscendingOrder(boolean ascending) {
        ascendingOrder.set(ascending);
    }

    // Getter and setter methods for convenience
    public String getFirstName() {
        return firstName.get();
    }

    public void setFirstName(String firstName) {
        this.firstName.set(firstName);
    }

    public String getLastName() {
        return lastName.get();
    }

    public void setLastName(String lastName) {
        this.lastName.set(lastName);
    }

    public String getEmail() {
        return email.get();
    }

    public void setEmail(String email) {
        this.email.set(email);
    }

    public LocalDate getBirthDate() {
        return birthDate.get();
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate.set(birthDate);
    }

    /**
     * Computed property that returns the full name by combining first and last name.
     * This is called whenever the first or last name changes.
     */
    public String getFullName() {
        String first = firstName.get();
        String last = lastName.get();
        
        if (first == null) first = "";
        if (last == null) last = "";
        
        return (first + " " + last).trim();
    }

    /**
     * Validates email format.
     * @return true if email is valid or empty, false otherwise
     */
    public boolean isValidEmail() {
        String emailValue = getEmail();
        // Email is optional, so empty is valid
        if (emailValue == null || emailValue.trim().isEmpty()) {
            return true;
        }
        return EMAIL_PATTERN.matcher(emailValue.trim()).matches();
    }

    /**
     * Validates birth date.
     * @return true if birth date is valid or null, false otherwise
     */
    public boolean isValidBirthDate() {
        LocalDate date = getBirthDate();
        // Birth date is optional, so null is valid
        if (date == null) {
            return true;
        }
        
        LocalDate now = LocalDate.now();
        LocalDate minDate = now.minusYears(MAXIMUM_AGE); // Maximum age
        LocalDate maxDate = now.minusYears(MINIMUM_AGE); // Minimum age
        
        // Birth date cannot be in the future
        if (date.isAfter(now)) {
            return false;
        }
        
        // Birth date cannot be too recent (student must be at least MINIMUM_AGE years old)
        if (date.isAfter(maxDate)) {
            return false;
        }
        
        // Birth date cannot be more than MAXIMUM_AGE years ago
        if (date.isBefore(minDate)) {
            return false;
        }
        
        return true;
    }

    /**
     * Gets validation error message for email.
     * @return error message or null if valid
     */
    public String getEmailValidationError() {
        String emailValue = getEmail();
        if (emailValue == null || emailValue.trim().isEmpty()) {
            return null; // Email is optional
        }
        
        if (!isValidEmail()) {
            return "Invalid email format. Please enter a valid email address (e.g., example@domain.com)";
        }
        
        return null;
    }

    /**
     * Gets validation error message for birth date.
     * @return error message or null if valid
     */
    public String getBirthDateValidationError() {
        LocalDate date = getBirthDate();
        if (date == null) {
            return null; // Birth date is optional
        }
        
        LocalDate now = LocalDate.now();
        LocalDate minDate = now.minusYears(MAXIMUM_AGE);
        LocalDate maxDate = now.minusYears(MINIMUM_AGE);
        
        if (date.isAfter(now)) {
            return "Birth date cannot be in the future!";
        }
        
        if (date.isAfter(maxDate)) {
            return "Student must be at least " + MINIMUM_AGE + " years old!\n" +
                   "Birth date must be before " + maxDate + ".";
        }
        
        if (date.isBefore(minDate)) {
            return "Birth date cannot be more than " + MAXIMUM_AGE + " years ago!";
        }
        
        return null;
    }

    /**
     * Adds a new student to the collection based on current form values.
     */
    public void addStudent() {
        if (isValidStudent()) {
            Student newStudent = new Student(
                getFirstName(), 
                getLastName(), 
                getEmail(), 
                getBirthDate()
            );
            students.add(newStudent);
            clearForm();
        }
    }

    /**
     * Removes a student from the collection.
     */
    public void removeStudent(Student student) {
        if (student != null) {
            students.remove(student);
        }
    }

    /**
     * Clears the form by resetting all properties.
     */
    public void clearForm() {
        setFirstName("");
        setLastName("");
        setEmail("");
        setBirthDate(null);
    }

    /**
     * Validates if the current form data forms a valid student.
     * Email and birthDate are optional, but first and last name are required.
     */
    public boolean isValidStudent() {
        String first = getFirstName();
        String last = getLastName();
        return first != null && !first.trim().isEmpty() && 
               last != null && !last.trim().isEmpty();
    }

    /**
     * Gets the count of students in the collection.
     * This returns the count of filtered students (matching search).
     */
    public int getStudentCount() {
        return filteredStudents.size();
    }
}