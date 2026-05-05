import java.util.Scanner;

/**
 * CSCI 271 - Assignment 1
 * Author: Joshua Whitney
 * Student ID: 30686217
 *
 * This program calculates a student's final numeric grade based on the
 * grading scheme described in the CSCI 271 course syllabus.
 *
 * Grading components:
 *   A = average of 7 assignment scores (out of 100)
 *   T = average of 7 in-class test scores (out of 100)
 *   M = midterm exam score (out of 100)
 *   F = final exam score (out of 100)
 *
 * Intermediate value:
 *   E = (0.4 * F + 0.2 * M + 0.1 * T) / 70 * 70
 *     = (0.4*F + 0.2*M + 0.1*T) / 70   -- as given in syllabus (out of 70)
 *   Scaled E = E / 70 * 100 ... actually per formula E is already on 0-100 scale
 *   per syllabus: E = (0.4xF + 0.2xM + 0.1xT) / 70  (denominator normalizes to 70)
 *
 * Final grade G:
 *   if E < 60:           G = E
 *   if 60 <= E < 80:     G = (1 - W)*E + W*A,  where W = ((E-60)/20) * 0.3
 *   if E >= 80:          G = 0.4*F + 0.2*M + 0.1*T + 0.3*A
 */
public class CSCI271_Assignment1_JoshuaWhitney_30686217 {
 
    /**
     * Calculate the final numeric grade G given the four components.
     * @param assignments  array of 7 assignment scores (0-100)
     * @param tests        array of 7 in-class test scores (0-100)
     * @param midterm      midterm exam score (0-100)
     * @param finalExam    final exam score (0-100)
     * @return final numeric grade G
     */
    public static double calculateGrade(double[] assignments, double[] tests,
                                        double midterm, double finalExam) {
        // Compute averages
        double A = average(assignments);
        double T = average(tests);
        double M = midterm;
        double F = finalExam;
 
        // Compute E (combined exam/test score, normalized to 100-point scale)
        // Formula from syllabus: E = (0.4*F + 0.2*M + 0.1*T) / 70
        // The denominator 70 represents the max possible value of numerator
        // (0.4*100 + 0.2*100 + 0.1*100 = 70), so E is on a 0-100 scale.
        double E = (0.4 * F + 0.2 * M + 0.1 * T) / 70.0 * 100.0;
 
        double G;
        if (E < 60) {
            // Case 1: fail — final grade equals E
            G = E;
        } else if (E < 80) {
            // Case 2: blended — weight of assignments increases with E
            double W = ((E - 60.0) / 20.0) * 0.3;
            G = (1 - W) * E + W * A;
        } else {
            // Case 3: E >= 80 — fixed weights: 40% final, 20% midterm, 10% tests, 30% assignments
            G = 0.4 * F + 0.2 * M + 0.1 * T + 0.3 * A;
        }
 
        return G;
    }
 
    /**
     * Compute the average of an array of doubles.
     */
    public static double average(double[] scores) {
        double sum = 0;
        for (double s : scores) sum += s;
        return sum / scores.length;
    }
 
    /**
     * Convert a numeric grade to a letter grade.
     */
    public static String letterGrade(double G) {
        if (G >= 90) return "A";
        if (G >= 80) return "B";
        if (G >= 70) return "C";
        if (G >= 60) return "D";
        return "F";
    }
 
    public static void interactiveMode() {
        Scanner scanner = new Scanner(System.in);
 
        System.out.println("=== CSCI 271 Grade Calculator ===");
        System.out.println();
 
        double[] assignments = new double[7];
        System.out.println("Enter 7 assignment scores (out of 100):");
        for (int i = 0; i < 7; i++) {
            System.out.print("  Assignment " + (i + 1) + ": ");
            assignments[i] = scanner.nextDouble();
        }
 
        double[] tests = new double[7];
        System.out.println("\nEnter 7 in-class test scores (out of 100):");
        for (int i = 0; i < 7; i++) {
            System.out.print("  Test " + (i + 1) + ": ");
            tests[i] = scanner.nextDouble();
        }
 
        System.out.print("\nEnter midterm exam score (out of 100): ");
        double midterm = scanner.nextDouble();
 
        System.out.print("Enter final exam score (out of 100): ");
        double finalExam = scanner.nextDouble();
 
        double A = average(assignments);
        double T = average(tests);
        double E = (0.4 * finalExam + 0.2 * midterm + 0.1 * T) / 70.0 * 100.0;
        double G = calculateGrade(assignments, tests, midterm, finalExam);
 
        System.out.println("\n--- Results ---");
        System.out.printf("Average Assignments (A): %.2f%n", A);
        System.out.printf("Average Tests (T):        %.2f%n", T);
        System.out.printf("Midterm (M):              %.2f%n", midterm);
        System.out.printf("Final Exam (F):           %.2f%n", finalExam);
        System.out.printf("Combined Score (E):       %.2f%n", E);
        System.out.printf("Final Grade (G):          %.2f%n", G);
        System.out.printf("Letter Grade:             %s%n", letterGrade(G));
 
        scanner.close();
    }
 
    /**
     * Batch mode: process a CSV of student data.
     * Expected CSV format:
     *   StudentName,A1,A2,A3,A4,A5,A6,A7,T1,T2,T3,T4,T5,T6,T7,MidTerm,FinalExam
     */
    public static void batchMode(String csvPath) {
        System.out.println("=== CSCI 271 Grade Calculator — Batch Mode ===");
        System.out.printf("%-15s %6s %6s %6s %6s %6s %8s %6s%n",
                "Student", "Avg A", "Avg T", "M", "F", "E", "Grade G", "Letter");
        System.out.println("-".repeat(65));
 
        try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(csvPath))) {
            String line;
            boolean header = true;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (header) { header = false; continue; } // skip header row
 
                String[] parts = line.split(",");
                if (parts.length < 17) continue;
 
                String name = parts[0].trim();
                double[] assignments = new double[7];
                double[] tests = new double[7];
                for (int i = 0; i < 7; i++) assignments[i] = Double.parseDouble(parts[1 + i].trim());
                for (int i = 0; i < 7; i++) tests[i] = Double.parseDouble(parts[8 + i].trim());
                double midterm  = Double.parseDouble(parts[15].trim());
                double finalExam = Double.parseDouble(parts[16].trim());
 
                double A = average(assignments);
                double T = average(tests);
                double E = (0.4 * finalExam + 0.2 * midterm + 0.1 * T) / 70.0 * 100.0;
                double G = calculateGrade(assignments, tests, midterm, finalExam);
 
                System.out.printf("%-15s %6.1f %6.1f %6.1f %6.1f %6.1f %8.2f %6s%n",
                        name, A, T, midterm, finalExam, E, G, letterGrade(G));
            }
        } catch (Exception e) {
            System.err.println("Error reading CSV file: " + e.getMessage());
        }
    }
 
    public static void main(String[] args) {
        if (args.length > 0) {
            batchMode(args[0]);
        } else {
            interactiveMode();
        }
    }
}