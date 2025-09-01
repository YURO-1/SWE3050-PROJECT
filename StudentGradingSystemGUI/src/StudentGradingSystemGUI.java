import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

public class StudentGradingSystemGUI extends Application {

    private TableView<Student> table;
    ObservableList<Student> studentList;
    private FilteredList<Student> filteredList;

    private static final String FILE_NAME = "students.csv";

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Student Grading System");

        studentList = FXCollections.observableArrayList();
        filteredList = new FilteredList<>(studentList, p -> true);
        String testFileName = null;

        // Load existing data from file
        loadFromFile(testFileName);

        TextField nameField = new TextField();
        nameField.setPromptText("Student Name");

        TextField idField = new TextField();
        idField.setPromptText("Student ID");

        TextField marksField = new TextField();
        marksField.setPromptText("Marks (0-100)");

        Button addButton = new Button("Add Student");
        Button deleteButton = new Button("Delete Selected");
        Button saveButton = new Button("Save to File");

        TextField searchField = new TextField();
        searchField.setPromptText("Search by Name or ID");

        // Table setup
        table = new TableView<>();
        table.setItems(filteredList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Student, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Student, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Student, String> marksCol = new TableColumn<>("Marks");
        marksCol.setCellValueFactory(new PropertyValueFactory<>("marks"));

        TableColumn<Student, String> gradeCol = new TableColumn<>("Grade");
        gradeCol.setCellValueFactory(new PropertyValueFactory<>("grade"));

        table.getColumns().addAll(idCol, nameCol, marksCol, gradeCol);

        // Add button action
        addButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            String id = idField.getText().trim();
            String marksText = marksField.getText().trim();
            if (name.isEmpty() || id.isEmpty() || marksText.isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Input Error", "All fields are required.");
                return;
            }
            try {
                double marks = Double.parseDouble(marksText);
                if (marks < 0 || marks > 100) {
                    showAlert(Alert.AlertType.ERROR, "Input Error", "Marks must be between 0 and 100.");
                    return;
                }
                String grade = calculateGrade(marks);
                studentList.add(new Student(id, name, marks + "", grade));
                nameField.clear();
                idField.clear();
                marksField.clear();
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Marks must be a valid number.");
            }
        });

        // Delete button action
        deleteButton.setOnAction(e -> {
            Student selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                studentList.remove(selected);
            } else {
                showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a student to delete.");
            }
        });

        // Save button action
        saveButton.setOnAction(e -> saveToFile(testFileName));

        // Search field action
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredList.setPredicate(student -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCaseFilter = newValue.toLowerCase();
                return student.getName().toLowerCase().contains(lowerCaseFilter) ||
                       student.getId().toLowerCase().contains(lowerCaseFilter);
            });
        });

        HBox inputBox = new HBox(10, nameField, idField, marksField, addButton, deleteButton, saveButton);
        inputBox.setPadding(new Insets(10));

        VBox vbox = new VBox(10, searchField, table, inputBox);
        vbox.setPadding(new Insets(10));

        Scene scene = new Scene(vbox, 800, 500);
        stage.setScene(scene);
        stage.show();
    }

    String calculateGrade(double marks) {
        if (marks >= 80) return "A";
        else if (marks >= 70) return "B";
        else if (marks >= 60) return "C";
        else if (marks >= 50) return "D";
        else return "F";
    }

    void saveToFile(String testFileName) {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(FILE_NAME))) {
            for (Student student : studentList) {
                writer.write(String.format("%s,%s,%s,%s%n",
                        student.getId(), student.getName(), student.getMarks(), student.getGrade()));
            }
            showAlert(Alert.AlertType.INFORMATION, "Save Successful", "Student records saved to file.");
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "File Error", "Could not save to file.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

   void loadFromFile(String testFileName) {
    // Temporary: disable to prevent crash
    System.out.println("Skipping loadFromFile...");
}

  

    public static class Student {
        private final SimpleStringProperty id;
        private final SimpleStringProperty name;
        private final SimpleStringProperty marks;
        private final SimpleStringProperty grade;

        public Student(String id, String name, String marks, String grade) {
            this.id = new SimpleStringProperty(id);
            this.name = new SimpleStringProperty(name);
            this.marks = new SimpleStringProperty(marks);
            this.grade = new SimpleStringProperty(grade);
        }

        public String getId() { return id.get(); }
        public String getName() { return name.get(); }
        public String getMarks() { return marks.get(); }
        public String getGrade() { return grade.get(); }
    }
}
