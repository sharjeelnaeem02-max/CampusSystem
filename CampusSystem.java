
import java.util.*;

class EntryProfile {

    String pid;
    String fullName;
    String category;
    String dept;
    String timeIn;
    boolean flaggedLate;

    EntryProfile(String pid, String fullName, String category, String dept, String timeIn) {
        this.pid = pid;
        this.fullName = fullName;
        this.category = category;
        this.dept = dept;
        this.timeIn = timeIn;
        this.flaggedLate = false;
    }

    boolean verifyPattern() {
        if (category == null) {
            return false;
        }

        switch (category.toLowerCase()) {
            case "student":
                return pid != null && pid.matches("ST\\d{6}");
            case "staff":
                return pid != null && pid.matches("SF\\d{5}");
            case "visitor":
                return pid != null && !pid.trim().isEmpty();
            default:
                return false;
        }
    }

    void printLog() {
        System.out.println(pid + " | " + fullName + " | " + category
                + " | " + (dept == null ? "-" : dept)
                + " | " + (timeIn == null ? "-" : timeIn)
                + (flaggedLate ? " | LATE" : ""));
    }
}

class CampusStudent extends EntryProfile {

    int years;
    int acadTerm;
    double[] scoreList;
    double gpa;
    char gradeSymbol;

    int[] attend = new int[30];
    int attendIdx = 0;
    int lateHits = 0;

    CampusStudent(String pid, String fullName, int years, String dept, int acadTerm, double[] scoreList) {
        super(pid, fullName, "Student", dept, "-");
        this.years = years;
        this.acadTerm = acadTerm;
        this.scoreList = scoreList == null ? new double[0] : scoreList.clone();

        computeGPA();
        computeGrade();
    }

    void computeGPA() {
        if (scoreList.length == 0) {
            gpa = 0;
            return;
        }
        double total = 0;

        for (double d : scoreList) {
            total += d;
        }

        double avg = total / scoreList.length;
        gpa = Math.round((avg / 25.0) * 100.0) / 100.0;
    }

    void computeGrade() {
        if (gpa >= 3.7) {
            gradeSymbol = 'A'; 
        }else if (gpa >= 3.0) {
            gradeSymbol = 'B'; 
        }else if (gpa >= 2.0) {
            gradeSymbol = 'C'; 
        }else if (gpa >= 1.0) {
            gradeSymbol = 'D'; 
        }else {
            gradeSymbol = 'F';
        }
    }

    void pushAttendance() {
        if (attendIdx < 30) {
            attend[attendIdx++] = 1;
        }
    }

    void pushLate() {
        lateHits++;
    }

    @Override
    void printLog() {
        System.out.println(pid + " | " + fullName + " | Dept:" + dept + " | Term:" + acadTerm
                + " | GPA:" + String.format("%.2f", gpa)
                + " | Grade:" + gradeSymbol + " | LateCount:" + lateHits);
    }
}

class FacultyStaff extends EntryProfile {

    String dutySlot;

    FacultyStaff(String id, String name, String dept, String shift) {
        super(id, name, "Staff", dept, "-");
        this.dutySlot = shift;
    }

    @Override
    void printLog() {
        System.out.println(pid + " | " + fullName + " | Dept:" + dept
                + " | Shift:" + dutySlot
                + " | Entry:" + (timeIn == null ? "-" : timeIn)
                + (flaggedLate ? " | LATE" : ""));
    }
}

public class CampusSystem {

    static Scanner io = new Scanner(System.in);

    static CampusStudent[] studentArr = new CampusStudent[200];
    static int stCount = 0;

    static EntryProfile[] entryLog = new EntryProfile[300];
    static int logPtr = 0;

    public static void main(String[] args) {
        while (true) {
            drawMenu();
            int c = readInt("Option: ");
            switch (c) {
                case 1:
                    registerEntry();
                    break;
                case 2:
                    addStudent();
                    break;
                case 3:
                    listStudents();
                    break;
                case 4:
                    showLogs();
                    break;
                case 5:
                    showLateOnly();
                    break;
                case 6:
                    deptReport();
                    break;
                case 7:
                    findStudent();
                    break;
                case 8:
                    highestGPA();
                    break;
                case 9:
                    System.out.println("Terminating...");
                    return;
                default:
                    System.out.println("Invalid input.");
            }
        }
    }

    static void drawMenu() {
        System.out.println("\n==== CAMPUS ADMIN PANEL ====");
        System.out.println("1. Campus Entry");
        System.out.println("2. Add Student");
        System.out.println("3. Show Students");
        System.out.println("4. Entry Log");
        System.out.println("5. Late Entries");
        System.out.println("6. Department Summary");
        System.out.println("7. Search Student");
        System.out.println("8. Top 3 GPA");
        System.out.println("9. Exit");
    }

    // ENTRY HANDLING
    static void registerEntry() {
        int retries = 0;

        while (true) {
            System.out.print("ID: ");
            String pid = io.nextLine().trim();
            System.out.print("Name: ");
            String nm = io.nextLine().trim();
            System.out.print("Role: ");
            String cat = io.nextLine().trim();

            String dep = null;
            if (cat.equalsIgnoreCase("Student") || cat.equalsIgnoreCase("Staff")) {
                System.out.print("Department: ");
                dep = io.nextLine().trim();
            }

            System.out.print("Entry Time: ");
            String t = io.nextLine().trim();

            if (!cat.equalsIgnoreCase("Student")
                    && !cat.equalsIgnoreCase("Staff")
                    && !cat.equalsIgnoreCase("Visitor")) {
                System.out.println("Unknown Role. Denied.");
                return;
            }

            if (invalidName(nm)) {
                System.out.println("Invalid name.");
                retries++;
                if (retries >= 3) {
                    System.out.println("Locked temporarily.");
                    return;
                }
                continue;
            }

            EntryProfile ep = new EntryProfile(pid, nm, cat, dep, t);

            if (!ep.verifyPattern()) {
                System.out.println("ID format incorrect.");
                retries++;
                if (retries >= 3) {
                    return;
                }
                continue;
            }

            if (!checkTime(t)) {
                System.out.println("Time invalid.");
                return;
            }

            if (cat.equalsIgnoreCase("Visitor") && compareClock(t, "10:00") < 0) {
                System.out.println("Visitors allowed after 10:00.");
                return;
            }

            boolean late = false;
            if (cat.equalsIgnoreCase("Student") && compareClock(t, "09:30") > 0) {
                late = true;
            }
            if (cat.equalsIgnoreCase("Staff") && compareClock(t, "08:45") > 0) {
                late = true;
            }

            ep.flaggedLate = late;
            entryLog[logPtr++] = ep;

            if (cat.equalsIgnoreCase("Student")) {
                CampusStudent s = searchID(pid);
                if (s != null) {
                    s.timeIn = t;
                    s.pushAttendance();
                    if (late) {
                        s.pushLate();
                    }
                } else {
                    System.out.println("Student not listed. Add from Option 2.");
                }
            }

            System.out.println("Entry Recorded.");
            return;
        }
    }

    // ADD STUDENT
    static void addStudent() {
        System.out.print("Student ID: ");
        String sid = io.nextLine().trim();

        System.out.print("Name: ");
        String nm = io.nextLine().trim();
        if (invalidName(nm)) {
            System.out.println("Bad name.");
            return;
        }

        int age = readInt("Age: ");
        System.out.print("Department: ");
        String dept = io.nextLine().trim();
        int semester = readInt("Semester: ");

        int subs;
        while (true) {
            subs = readInt("Subjects (3-5): ");
            if (subs >= 3 && subs <= 5) {
                break;
            }
            System.out.println("Limit 3–5.");
        }

        double[] arr = new double[subs];
        for (int i = 0; i < subs; i++) {
            arr[i] = readDouble("Subject " + (i + 1) + ": ");
        }

        CampusStudent obj = new CampusStudent(sid, nm, age, dept, semester, arr);
        studentArr[stCount++] = obj;

        System.out.println("Student Added. GPA: " + obj.gpa + " Grade: " + obj.gradeSymbol);
    }

    // LIST STUDENTS
    static void listStudents() {
        if (stCount == 0) {
            System.out.println("None.");
            return;
        }
        for (int i = 0; i < stCount; i++) {
            studentArr[i].printLog();
        }
    }

    // LOG
    static void showLogs() {
        if (logPtr == 0) {
            System.out.println("Empty log.");
            return;
        }
        for (int i = 0; i < logPtr; i++) {
            entryLog[i].printLog();
        }
    }

    static void showLateOnly() {
        boolean found = false;
        for (int i = 0; i < logPtr; i++) {
            if (entryLog[i].flaggedLate) {
                entryLog[i].printLog();
                found = true;
            }
        }
        if (!found) {
            System.out.println("No late entries.");
        }
    }

    static void findStudent() {
        System.out.print("ID: ");
        String id = io.nextLine().trim();
        CampusStudent s = searchID(id);
        if (s == null) {
            System.out.println("Not found."); 
        }else {
            s.printLog();
        }
    }

    static CampusStudent searchID(String id) {
        for (int i = 0; i < stCount; i++) {
            if (studentArr[i].pid.equalsIgnoreCase(id)) {
                return studentArr[i];
            }
        }
        return null;
    }

    static void deptReport() {
        if (stCount == 0) {
            System.out.println("Empty.");
            return;
        }

        Map<String, Integer> collector = new HashMap<>();

        for (int i = 0; i < stCount; i++) {
            String d = studentArr[i].dept == null ? "Unknown" : studentArr[i].dept.trim();
            collector.put(d.toLowerCase(), collector.getOrDefault(d.toLowerCase(), 0) + 1);
        }

        for (String k : collector.keySet()) {
            System.out.println(k + " : " + collector.get(k));
        }
    }

    static void highestGPA() {
        if (stCount == 0) {
            System.out.println("Empty.");
            return;
        }

        ArrayList<CampusStudent> temp = new ArrayList<>();
        for (int i = 0; i < stCount; i++) {
            temp.add(studentArr[i]);
        }

        temp.sort((a, b) -> Double.compare(b.gpa, a.gpa));

        for (int i = 0; i < Math.min(3, temp.size()); i++) {
            temp.get(i).printLog();
        }
    }

    // HELPERS
    static boolean invalidName(String s) {
        if (s == null || s.trim().isEmpty()) {
            return true;
        }
        boolean allSame = s.chars().distinct().count() == 1;
        boolean hasDigit = s.chars().anyMatch(Character::isDigit);

        return hasDigit || allSame;
    }

    static boolean checkTime(String t) {
        if (t == null) {
            return false;
        }
        if (!t.matches("\\d{1,2}:\\d{2}")) {
            return false;
        }

        String[] p = t.split(":");
        try {
            int h = Integer.parseInt(p[0]);
            int m = Integer.parseInt(p[1]);
            return h >= 0 && h <= 23 && m >= 0 && m <= 59;
        } catch (Exception e) {
            return false;
        }
    }

    static int compareClock(String a, String b) {
        String[] x = a.split(":");
        String[] y = b.split(":");

        int h1 = Integer.parseInt(x[0]);
        int m1 = Integer.parseInt(x[1]);
        int h2 = Integer.parseInt(y[0]);
        int m2 = Integer.parseInt(y[1]);

        if (h1 != h2) {
            return h1 - h2;
        }
        return m1 - m2;
    }

    static int readInt(String label) {
        while (true) {
            System.out.print(label);
            try {
                return Integer.parseInt(io.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Invalid integer.");
            }
        }
    }

    static double readDouble(String label) {
        while (true) {
            System.out.print(label);
            try {
                return Double.parseDouble(io.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Invalid number.");
            }
        }
    }
}
