import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

// ===================== STUDENT CLASS =====================
class Student {
    static final int MIN_ROLL = 1;
    static final int MAX_ROLL = 100;
    static final int MIN_SEM = 1;
    static final int MAX_SEM = 8;
    static final double MAX_GPA = 4.0;

    private final int rollNo;
    private String name;
    private String department;
    private int semester;
    private double gpa;

    Student(int rollNo, String name, String department, int semester, double gpa) {
        this.rollNo = rollNo;
        this.name = name;
        this.department = department;
        this.semester = semester;
        this.gpa = gpa;
    }

    int getRollNo() { return rollNo; }
    String getName() { return name; }
    void setName(String name) { this.name = name; }
    void setDepartment(String department) { this.department = department; }
    void setSemester(int semester) { this.semester = semester; }
    void setGpa(double gpa) { this.gpa = gpa; }

    void display() {
        System.out.println("------------------------------");
        System.out.println("Roll No    : " + rollNo);
        System.out.println("Name       : " + name);
        System.out.println("Department : " + department);
        System.out.println("Semester   : " + semester);
        System.out.println("GPA        : " + gpa);
        System.out.println("------------------------------");
    }

    // One line of the save file: rollNo|name|department|semester|gpa
    String toFileString() {
        return rollNo + "|" + name + "|" + department + "|" + semester + "|" + gpa;
    }

    // Returns null if the line is damaged or has invalid values
    static Student fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length != 5)
            return null;
        try {
            int roll = Integer.parseInt(p[0].trim());
            String name = p[1].trim();
            String dept = p[2].trim();
            int sem = Integer.parseInt(p[3].trim());
            double gpa = Double.parseDouble(p[4].trim());

            if (roll < MIN_ROLL || roll > MAX_ROLL)
                return null;
            if (name.isEmpty() || dept.isEmpty())
                return null;
            if (sem < MIN_SEM || sem > MAX_SEM)
                return null;
            if (!(gpa >= 0.0 && gpa <= MAX_GPA))
                return null;

            return new Student(roll, name, dept, sem, gpa);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

// ===================== ARRAY MANAGER =====================
class ArrayManager {
    private static final int CAPACITY = 100;
    private final Student[] students = new Student[CAPACITY];
    private int size = 0;

    boolean isFull() {
        return size >= CAPACITY;
    }

    int getSize() {
        return size;
    }

    // Add student at the end
    boolean add(Student s) {
        if (isFull())
            return false;
        students[size++] = s;
        return true;
    }

    // Find position of a roll number, or -1
    private int indexOf(int rollNo) {
        for (int i = 0; i < size; i++) {
            if (students[i].getRollNo() == rollNo)
                return i;
        }
        return -1;
    }

    // Search by Roll No
    Student searchByRoll(int rollNo) {
        int index = indexOf(rollNo);
        return (index == -1) ? null : students[index];
    }

    // Search by Name (partial, case-insensitive)
    void searchByName(String name) {
        boolean found = false;
        String key = name.toLowerCase();
        for (int i = 0; i < size; i++) {
            if (students[i].getName().toLowerCase().contains(key)) {
                students[i].display();
                found = true;
            }
        }
        if (!found)
            System.out.println("Student not found.");
    }

    // Delete student (shift later elements left)
    boolean delete(int rollNo) {
        int index = indexOf(rollNo);
        if (index == -1)
            return false;
        for (int i = index; i < size - 1; i++) {
            students[i] = students[i + 1];
        }
        students[size - 1] = null;
        size--;
        return true;
    }

    // Copy of the stored students (used for saving to file)
    Student[] toArray() {
        Student[] copy = new Student[size];
        for (int i = 0; i < size; i++) {
            copy[i] = students[i];
        }
        return copy;
    }

    // Display all students
    void displayAll() {
        if (size == 0) {
            System.out.println("Array is empty.");
            return;
        }
        for (int i = 0; i < size; i++) {
            students[i].display();
        }
        System.out.println("Total Records in Array: " + size);
    }
}

// ===================== LINKED LIST MANAGER =====================
class LinkedListManager {
    private static class Node {
        Student data;
        Node next;

        Node(Student data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node head = null;
    private Node tail = null; // keeps add() fast
    private int size = 0;

    // Add student at the end
    void add(Student s) {
        Node newNode = new Node(s);
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    // Search by Roll No
    Student searchByRoll(int rollNo) {
        Node temp = head;
        while (temp != null) {
            if (temp.data.getRollNo() == rollNo)
                return temp.data;
            temp = temp.next;
        }
        return null;
    }

    // Search by Name (partial, case-insensitive)
    void searchByName(String name) {
        Node temp = head;
        boolean found = false;
        String key = name.toLowerCase();
        while (temp != null) {
            if (temp.data.getName().toLowerCase().contains(key)) {
                temp.data.display();
                found = true;
            }
            temp = temp.next;
        }
        if (!found)
            System.out.println("Student not found.");
    }

    // Delete student (re-link the nodes)
    boolean delete(int rollNo) {
        if (head == null)
            return false;

        // Delete first node
        if (head.data.getRollNo() == rollNo) {
            head = head.next;
            if (head == null)
                tail = null; // list became empty
            size--;
            return true;
        }

        Node temp = head;
        while (temp.next != null) {
            if (temp.next.data.getRollNo() == rollNo) {
                if (temp.next == tail)
                    tail = temp; // removed the last node
                temp.next = temp.next.next;
                size--;
                return true;
            }
            temp = temp.next;
        }
        return false;
    }

    // Display all students
    void displayAll() {
        if (head == null) {
            System.out.println("Linked List is empty.");
            return;
        }
        Node temp = head;
        while (temp != null) {
            temp.data.display();
            temp = temp.next;
        }
        System.out.println("Total Records in Linked List: " + size);
    }
}

// ===================== FILE HANDLER =====================
class FileHandler {
    private static final String FILE_NAME = "students.txt";

    // Save all records to the file (called after every add / delete / update)
    static void save(ArrayManager array) {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME))) {
            Student[] all = array.toArray();
            for (int i = 0; i < all.length; i++) {
                out.println(all[i].toFileString());
            }
        } catch (IOException e) {
            System.out.println("Warning: could not save data to file.");
        }
    }

    // Load saved records when the program starts
    static void load(ArrayManager array, LinkedListManager list) {
        File file = new File(FILE_NAME);
        if (!file.exists())
            return;

        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.trim().isEmpty())
                    continue;
                Student s = Student.fromFileString(line);
                // skip damaged lines and duplicate roll numbers
                if (s != null && !array.isFull() && array.searchByRoll(s.getRollNo()) == null) {
                    array.add(s);
                    list.add(s);
                }
            }
        } catch (IOException e) {
            System.out.println("Warning: could not read saved data.");
        }
    }
}

// ===================== MAIN CLASS =====================
public class StudentRecordManagementSystem {
    private static final Scanner sc = new Scanner(System.in);
    private static final ArrayManager array = new ArrayManager();
    private static final LinkedListManager list = new LinkedListManager();

    public static void main(String[] args) {
        FileHandler.load(array, list);
        int choice;
        do {
            printMenu();
            choice = readInt("Enter choice: ");
            switch (choice) {
                case 1:
                    addStudent();
                    pause();
                    break;
                case 2:
                    deleteStudent();
                    pause();
                    break;
                case 3:
                    updateStudent();
                    pause();
                    break;
                case 4:
                    showResult(array.searchByRoll(readRollNo("Enter Roll No to search in Array: ")));
                    pause();
                    break;
                case 5:
                    showResult(list.searchByRoll(readRollNo("Enter Roll No to search in Linked List: ")));
                    pause();
                    break;
                case 6:
                    array.searchByName(readText("Enter Name to search in Array: "));
                    pause();
                    break;
                case 7:
                    list.searchByName(readText("Enter Name to search in Linked List: "));
                    pause();
                    break;
                case 8:
                    System.out.println("\n===== ARRAY RECORDS =====");
                    array.displayAll();
                    System.out.println("\n===== LINKED LIST RECORDS =====");
                    list.displayAll();
                    pause();
                    break;
                case 0:
                    System.out.println("Program Ended.");
                    break;
                default:
                    System.out.println("Invalid choice!");
                    pause();
            }
        } while (choice != 0);
        sc.close();
    }

    // ---------- MENU ----------
    private static void printMenu() {
        System.out.println("\n===== STUDENT RECORD MANAGEMENT SYSTEM =====");
        System.out.println("1. Add Student");
        System.out.println("2. Delete Student");
        System.out.println("3. Update Student");
        System.out.println("4. Search by Roll No (Array)");
        System.out.println("5. Search by Roll No (Linked List)");
        System.out.println("6. Search by Name (Array)");
        System.out.println("7. Search by Name (Linked List)");
        System.out.println("8. Display All Records (Array + Linked List)");
        System.out.println("0. Exit");
    }

    // Wait for Enter so the user can read the result, then clear the screen
    private static void pause() {
        System.out.print("\nPress Enter to return to the menu...");
        sc.nextLine();
        clearScreen();
    }

    private static void clearScreen() {
        try {
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            System.out.print("\033[H\033[2J");
            System.out.flush();
        }
    }

    // ---------- OPERATIONS ----------
    private static void addStudent() {
        if (array.isFull()) {
            System.out.println("Array is full!");
            return;
        }

        int rollNo = readRollNo("Enter Roll No (1 - 100): ");

        // Prevent duplicate roll number
        if (array.searchByRoll(rollNo) != null) {
            System.out.println("Roll No already exists!");
            return;
        }

        String name = readText("Enter Name: ");
        String dept = readText("Enter Department: ");
        int sem = readIntInRange("Enter Semester (1 - 8): ", Student.MIN_SEM, Student.MAX_SEM);
        double gpa = readDoubleInRange("Enter GPA (0 - 4.0): ", 0.0, Student.MAX_GPA);

        // ONE student object, stored in BOTH structures
        Student s = new Student(rollNo, name, dept, sem, gpa);
        array.add(s);
        list.add(s);
        FileHandler.save(array);
        System.out.println("\nStudent added successfully!");
    }

    private static void deleteStudent() {
        int rollNo = readRollNo("Enter Roll No to delete: ");

        if (array.delete(rollNo)) {
            list.delete(rollNo);
            FileHandler.save(array);
            System.out.println("\nStudent deleted successfully!");
        } else {
            System.out.println("\nStudent not found.");
        }
    }

    private static void updateStudent() {
        int rollNo = readRollNo("Enter Roll No to update: ");
        Student found = array.searchByRoll(rollNo);

        if (found == null) {
            System.out.println("\nStudent not found.");
            return;
        }

        System.out.println("Current Record:");
        found.display();

        String newName = readText("Enter New Name: ");
        String newDept = readText("Enter New Department: ");
        int newSem = readIntInRange("Enter New Semester (1 - 8): ", Student.MIN_SEM, Student.MAX_SEM);
        double newGPA = readDoubleInRange("Enter New GPA (0 - 4.0): ", 0.0, Student.MAX_GPA);

        // Same object is shared, so both structures see the change
        found.setName(newName);
        found.setDepartment(newDept);
        found.setSemester(newSem);
        found.setGpa(newGPA);
        FileHandler.save(array);
        System.out.println("\nStudent updated successfully!");
    }

    private static void showResult(Student s) {
        if (s != null)
            s.display();
        else
            System.out.println("Student not found.");
    }

    // ---------- SAFE INPUT HELPERS ----------
    private static int readInt(String message) {
        while (true) {
            System.out.print(message);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private static int readIntInRange(String message, int min, int max) {
        while (true) {
            int value = readInt(message);
            if (value >= min && value <= max)
                return value;
            System.out.println("Value must be between " + min + " and " + max + ".");
        }
    }

    private static int readRollNo(String message) {
        return readIntInRange(message, Student.MIN_ROLL, Student.MAX_ROLL);
    }

    // Written as "in range" check so that "NaN" is rejected too
    private static double readDoubleInRange(String message, double min, double max) {
        while (true) {
            System.out.print(message);
            try {
                double value = Double.parseDouble(sc.nextLine().trim());
                if (value >= min && value <= max)
                    return value;
                System.out.println("Value must be between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // Non-empty text; the '|' character is not allowed because the save file uses it
    private static String readText(String message) {
        while (true) {
            System.out.print(message);
            String value = sc.nextLine().trim();
            if (value.isEmpty()) {
                System.out.println("Input cannot be empty.");
            } else if (value.contains("|")) {
                System.out.println("The '|' character is not allowed.");
            } else {
                return value;
            }
        }
    }
}
