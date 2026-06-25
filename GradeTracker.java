import java.util.ArrayList;
import java.util.Scanner;

public class GradeTracker {

    static class Student {
        String name;
        ArrayList<Double> grades;

        Student(String name) {
            this.name = name;
            this.grades = new ArrayList<>();
        }

        void addGrade(double grade) {
            grades.add(grade);
        }

        double getAverage() {
            if (grades.isEmpty()) return 0;
            double sum = 0;
            for (double g : grades) sum += g;
            return sum / grades.size();
        }

        double getHighest() {
            double max = Double.MIN_VALUE;
            for (double g : grades) if (g > max) max = g;
            return max;
        }

        double getLowest() {
            double min = Double.MAX_VALUE;
            for (double g : grades) if (g < min) min = g;
            return min;
        }

        void printReport() {
            System.out.println("---------------------------");
            System.out.println("Student : " + name);
            System.out.println("Grades  : " + grades);
            System.out.printf("Average : %.2f%n", getAverage());
            System.out.printf("Highest : %.2f%n", getHighest());
            System.out.printf("Lowest  : %.2f%n", getLowest());
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ArrayList<Student> students = new ArrayList<>();

        while (true) {
            System.out.println("\n=== GRADE TRACKER ===");
            System.out.println("1. Add Student");
            System.out.println("2. Add Grade to Student");
            System.out.println("3. View Summary Report");
            System.out.println("4. Exit");
            System.out.print("Choice: ");

            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter student name: ");
                    String name = sc.nextLine();
                    students.add(new Student(name));
                    System.out.println("Student added: " + name);
                    break;

                case 2:
                    if (students.isEmpty()) {
                        System.out.println("No students yet. Add one first.");
                        break;
                    }
                    System.out.println("Select student:");
                    for (int i = 0; i < students.size(); i++) {
                        System.out.println(i + ". " + students.get(i).name);
                    }
                    int idx = sc.nextInt();
                    System.out.print("Enter grade: ");
                    double grade = sc.nextDouble();
                    students.get(idx).addGrade(grade);
                    System.out.println("Grade added.");
                    break;

                case 3:
                    if (students.isEmpty()) {
                        System.out.println("No students found.");
                        break;
                    }
                    System.out.println("===== SUMMARY REPORT =====");
                    for (Student s : students) s.printReport();
                    System.out.println("---------------------------");
                    break;

                case 4:
                    System.out.println("Bye!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}