package com.example;

import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ResourceBundle;

/**
 * StudentController class that acts as the Controller in the MVVM pattern. This
 * class handles the interaction between the View (FXML) and the ViewModel.
 */
public class StudentController implements Initializable {

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private TextField emailField;

    @FXML
    private DatePicker birthDatePicker;

    @FXML
    private Label fullNameLabel;

    @FXML
    private Button saveButton;

    @FXML
    private Button clearButton;

    @FXML
    private ListView<Student> studentListView;

    @FXML
    private Button deleteButton;

    @FXML
    private Label studentCountLabel;

    @FXML
    private ComboBox<StudentViewModel.SortCriteria> sortComboBox;

    @FXML
    private CheckBox ascendingCheckBox;

    @FXML
    private TextField searchField;

    private StudentViewModel viewModel;
    private boolean isDatePickerValid = true;

    public StudentController() {
        this.viewModel = new StudentViewModel();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupDataBinding();
        setupEventHandlers();
        setupListView();
        setupValidation();
        setupDatePickerConverter();
        setupSortControls();
        setupSearchField();
        setupCustomListCells();

        viewModel.IPGroups();
    }

    /**
     * Sets up a custom converter for the DatePicker to handle invalid input.
     */
    private void setupDatePickerConverter() {
        // Custom date format
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        birthDatePicker.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate date) {
                if (date != null) {
                    return dateFormatter.format(date);
                } else {
                    return "";
                }
            }

            @Override
            public LocalDate fromString(String string) {
                if (string != null && !string.trim().isEmpty()) {
                    try {
                        LocalDate date = LocalDate.parse(string, dateFormatter);
                        isDatePickerValid = true;
                        birthDatePicker.setStyle(""); // Reset style
                        return date;
                    } catch (DateTimeParseException e) {
                        isDatePickerValid = false;
                        birthDatePicker.setStyle("-fx-border-color: red; -fx-border-width: 2px;");
                        System.out.println("Invalid date format: " + string);
                        return null;
                    }
                } else {
                    isDatePickerValid = true;
                    birthDatePicker.setStyle(""); // Reset style
                    return null;
                }
            }
        });

        // Add listener to validate when editor text changes
        birthDatePicker.getEditor().textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.trim().isEmpty()) {
                try {
                    LocalDate.parse(newValue, dateFormatter);
                    isDatePickerValid = true;
                    birthDatePicker.setStyle("");
                } catch (DateTimeParseException e) {
                    isDatePickerValid = false;
                    birthDatePicker.setStyle("-fx-border-color: red; -fx-border-width: 2px;");
                }
            } else {
                isDatePickerValid = true;
                birthDatePicker.setStyle("");
            }
        });
    }

    /**
     * Sets up the search field.
     */
    private void setupSearchField() {
        // Bind search field to ViewModel
        searchField.textProperty().bindBidirectional(viewModel.searchQueryProperty());

        // Optional: Add a listener for real-time search feedback
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            System.out.println("Search query: " + newValue);
            System.out.println("Filtered students count: " + viewModel.getStudentCount());
        });
    }

    /**
     * Sets up the data binding between View controls and ViewModel properties.
     * This is the key aspect of the MVVM pattern in JavaFX.
     */
    private void setupDataBinding() {
        // Bidirectional binding for text fields
        firstNameField.textProperty().bindBidirectional(viewModel.firstNameProperty());
        lastNameField.textProperty().bindBidirectional(viewModel.lastNameProperty());
        emailField.textProperty().bindBidirectional(viewModel.emailProperty());

        // Bidirectional binding for date picker
        birthDatePicker.valueProperty().bindBidirectional(viewModel.birthDateProperty());

        // Bind full name label to computed property from ViewModel
        fullNameLabel.textProperty().bind(Bindings.createStringBinding(
                () -> {
                    String fullName = viewModel.getFullName();
                    return fullName.isEmpty() ? "Full Name: " : "Full Name: " + fullName;
                },
                viewModel.firstNameProperty(),
                viewModel.lastNameProperty()
        ));

        // Bind save button enabled state to form validation
        saveButton.disableProperty().bind(Bindings.createBooleanBinding(
                () -> !viewModel.isValidStudent(),
                viewModel.firstNameProperty(),
                viewModel.lastNameProperty()
        ));

        // Bind delete button enabled state to list selection
        deleteButton.disableProperty().bind(
                studentListView.getSelectionModel().selectedItemProperty().isNull()
        );

        // Bind student count label
        studentCountLabel.textProperty().bind(Bindings.createStringBinding(
                () -> "Total Students: " + viewModel.getStudentCount(),
                viewModel.getStudents()
        ));
    }

    /**
     * Sets up the sort controls (ComboBox and CheckBox).
     */
    private void setupSortControls() {
        // Initialize ComboBox with sort criteria
        sortComboBox.setItems(FXCollections.observableArrayList(
                StudentViewModel.SortCriteria.NAME,
                StudentViewModel.SortCriteria.EMAIL,
                StudentViewModel.SortCriteria.BIRTHDATE
        ));

        // Set default value
        sortComboBox.setValue(StudentViewModel.SortCriteria.NAME);

        // Bind ComboBox to ViewModel
        sortComboBox.valueProperty().bindBidirectional(viewModel.sortCriteriaProperty());

        // Bind CheckBox to ViewModel
        ascendingCheckBox.selectedProperty().bindBidirectional(viewModel.ascendingOrderProperty());
    }

    /**
     * Sets up real-time validation for email and birth date fields.
     */
    private void setupValidation() {
        // Add visual feedback for email validation
        emailField.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue) { // When focus is lost
                validateEmailField();
            }
        });

        // Add visual feedback for birth date validation
        birthDatePicker.valueProperty().addListener((observable, oldValue, newValue) -> {
            validateBirthDateField();
        });
    }

    // Add this method to the StudentController class
/**
 * Sets up custom cell factory for the ListView to display multiple student properties.
 */
private void setupCustomListCells() {
    studentListView.setCellFactory(listView -> new ListCell<Student>() {
        @Override
        protected void updateItem(Student student, boolean empty) {
            super.updateItem(student, empty);
            
            if (empty || student == null) {
                setText(null);
                setGraphic(null);
            } else {
                // Create an HBox for horizontal layout
                HBox hbox = new HBox(10); // 10px spacing between elements
                hbox.setAlignment(Pos.CENTER_LEFT);
                
                // Name (bold)
                Label nameLabel = new Label(student.getFullName());
                nameLabel.setStyle("-fx-font-weight: bold;");
                nameLabel.setMinWidth(120);
                
                // Email
                String email = student.getEmail() != null && !student.getEmail().isEmpty() ? 
                    student.getEmail() : "No email";
                Label emailLabel = new Label(email);
                emailLabel.setStyle("-fx-text-fill: #666;");
                emailLabel.setMinWidth(150);
                
                // Birth Date
                String birthDate = student.getBirthDate() != null ? 
                    student.getBirthDate().toString() : "Not specified";
                Label birthDateLabel = new Label(birthDate);
                birthDateLabel.setStyle("-fx-text-fill: #666;");
                birthDateLabel.setMinWidth(100);
                
                hbox.getChildren().addAll(nameLabel, emailLabel, birthDateLabel);
                setGraphic(hbox);
            }
        }
    });
}

    /**
     * Validates the email field and shows visual feedback.
     */
    private void validateEmailField() {
        if (!viewModel.isValidEmail()) {
            emailField.setStyle("-fx-border-color: red; -fx-border-width: 2px;");
        } else {
            emailField.setStyle(""); // Reset to default
        }
    }

    /**
     * Validates the birth date field and shows visual feedback.
     */
    private void validateBirthDateField() {
        if (!viewModel.isValidBirthDate()) {
            birthDatePicker.setStyle("-fx-border-color: red; -fx-border-width: 2px;");
        } else {
            birthDatePicker.setStyle(""); // Reset to default
        }
    }

    /**
     * Sets up event handlers for buttons and other controls.
     */
    private void setupEventHandlers() {
        // Save button handler
        saveButton.setOnAction(event -> handleSaveStudent());

        // Clear button handler
        clearButton.setOnAction(event -> handleClearForm());

        // Delete button handler
        deleteButton.setOnAction(event -> handleDeleteStudent());

        // Double-click on list item to edit
        studentListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Student selectedStudent = studentListView.getSelectionModel().getSelectedItem();
                if (selectedStudent != null) {
                    handleEditStudent(selectedStudent);
                }
            }
        });
    }

    /**
     * Sets up the ListView to display students from the ViewModel.
     */
    private void setupListView() {
        // Use sorted students instead of raw students
        studentListView.setItems(viewModel.getSortedStudents());

        // Add listener to update UI when list changes
        viewModel.getStudents().addListener((ListChangeListener<Student>) change -> {
            // This will trigger the binding update for student count
        });
    }

    /**
     * Handles the Save Student button action. This method is referenced in the
     * FXML file.
     */
    @FXML
    private void handleSaveStudent() {
        // Validate all fields before saving
        if (!validateAllFields()) {
            return; // Don't save if validation fails
        }

        if (viewModel.isValidStudent()) {
            viewModel.addStudent();
            System.out.println("Student Saved: " + viewModel.getFullName());
            System.out.println("Email: " + viewModel.getEmail());
            System.out.println("Birth Date: " + viewModel.getBirthDate());

            // Reset field styles
            emailField.setStyle("");
            birthDatePicker.setStyle("");
            isDatePickerValid = true;

            // Show success message
            showSuccessMessage("Student saved successfully!");
        }
    }

    /**
     * Validates all fields and shows error alerts if validation fails.
     *
     * @return true if all fields are valid, false otherwise
     */
    private boolean validateAllFields() {
        // Check if DatePicker text is invalid (random letters)
        String dateText = birthDatePicker.getEditor().getText();
        if (dateText != null && !dateText.trim().isEmpty() && !isDatePickerValid) {
            showErrorAlert("Invalid Birth Date Format",
                    "Please enter a valid date in format YYYY-MM-DD (e.g., 2000-01-15), or use the date picker.");
            birthDatePicker.requestFocus();
            return false;
        }

        // Validate email
        String emailError = viewModel.getEmailValidationError();
        if (emailError != null) {
            showErrorAlert("Invalid Email", emailError);
            emailField.requestFocus();
            return false;
        }

        // Validate birth date
        String birthDateError = viewModel.getBirthDateValidationError();
        if (birthDateError != null) {
            showErrorAlert("Invalid Birth Date", birthDateError);
            birthDatePicker.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Shows an error alert dialog.
     */
    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Handles the Clear Form button action.
     */
    @FXML
    private void handleClearForm() {
        viewModel.clearForm();
        studentListView.getSelectionModel().clearSelection();

        // Reset field styles
        emailField.setStyle("");
        birthDatePicker.setStyle("");
        isDatePickerValid = true;

        System.out.println("Form cleared");
    }

    /**
     * Handles the Delete Student button action.
     */
    @FXML
    private void handleDeleteStudent() {
        Student selectedStudent = studentListView.getSelectionModel().getSelectedItem();
        if (selectedStudent != null) {
            viewModel.removeStudent(selectedStudent);
            System.out.println("Student deleted: " + selectedStudent.getFullName());
            showSuccessMessage("Student deleted successfully!");
        }
    }

    /**
     * Handles editing a student by populating the form with their data.
     */
    private void handleEditStudent(Student student) {
        if (student != null) {
            viewModel.setFirstName(student.getFirstName());
            viewModel.setLastName(student.getLastName());
            viewModel.setEmail(student.getEmail());
            viewModel.setBirthDate(student.getBirthDate());

            // Remove the student from the list so it can be re-added when saved
            viewModel.removeStudent(student);

            System.out.println("Editing student: " + student.getFullName());
        }
    }

    /**
     * Shows a success message (in a real application, this might show a toast
     * or status bar message).
     */
    private void showSuccessMessage(String message) {
        // In a real application, you might show this in a status bar, toast, or dialog
        System.out.println("Success: " + message);

        // Optional: Show success alert
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Gets the ViewModel instance (useful for testing or external access).
     */
    public StudentViewModel getViewModel() {
        return viewModel;
    }

    /**
     * Sets a custom ViewModel (useful for testing or dependency injection).
     */
    public void setViewModel(StudentViewModel viewModel) {
        this.viewModel = viewModel;
    }
}
