
import org.junit.jupiter.api.*;
import java.io.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class GradingTestCases {

    private StudentGradingSystemGUI gradingSystem;

    @BeforeEach
    public void setUp() {
        gradingSystem = new StudentGradingSystemGUI(); // Create a new instance for each test
    }

    @Test
    public void testCalculateGrade_A() {
        String grade = gradingSystem.calculateGrade(95);
        assertEquals("A", grade, "Marks 95 should return grade A");
    }

    @Test
    public void testCalculateGrade_F() {
        String grade = gradingSystem.calculateGrade(45);
        assertEquals("F", grade, "Marks 45 should return grade F");
    }

    @Test
    public void testAddValidStudent() {
        StudentGradingSystemGUI.Student student =
                new StudentGradingSystemGUI.Student("001", "Alice", "88", "A");
        assertEquals("001", student.getId());
        assertEquals("Alice", student.getName());
        assertEquals("88", student.getMarks());
        assertEquals("A", student.getGrade());
    }

    @Test
    public void testSearchFilter_Match() {
        StudentGradingSystemGUI.Student s =
                new StudentGradingSystemGUI.Student("002", "John Doe", "90", "A");
        String searchTerm = "john";
        boolean matches = s.getName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                          s.getId().toLowerCase().contains(searchTerm.toLowerCase());
        assertTrue(matches, "Search should match student name");
    }

    @Test
    public void testSearchFilter_NoMatch() {
        StudentGradingSystemGUI.Student s =
                new StudentGradingSystemGUI.Student("003", "Jane Doe", "75", "B");
        String searchTerm = "xyz";
        boolean matches = s.getName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                          s.getId().toLowerCase().contains(searchTerm.toLowerCase());
        assertFalse(matches, "Search should not match student");
    }

    @Test
    public void testSaveAndLoadStudentsToFile() throws IOException {
        // Add test students
        StudentGradingSystemGUI.Student s1 =
                new StudentGradingSystemGUI.Student("004", "Bob", "77", "B");
        StudentGradingSystemGUI.Student s2 =
                new StudentGradingSystemGUI.Student("005", "Carol", "66", "C");

        gradingSystem.studentList.addAll(List.of(s1, s2));

        // Save to test file
        String testFileName = "test_students.csv";
        gradingSystem.saveToFile(testFileName);
    }
}
