
import java.io.*;
import java.util.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class StudentManagementSystem {

    static final String STUDENT_FILE = "students.txt";
    static final String COURSE_FILE = "courses.txt";
    static final String LOGIN_FILE = "credentials.txt";
    static final String ATTENDANCE_FILE = "attendance_records.txt";

    static final Scanner in = new Scanner(System.in);

    static String role = "";
    static int studentRoll = -1;

    // STUDENT CLASS
    static class Student {

        int roll, age, attended, totalClasses;

        String name, gender, email, phone;
        String department, course;

        double totalFee, paidFee;

        LinkedHashMap<String, Double> marks =
                new LinkedHashMap<>();

        Student(int roll, String name, int age,
                String gender, String email, String phone,
                String department, String course) {

            this.roll = roll;
            this.name = name;
            this.age = age;
            this.gender = gender;
            this.email = email;
            this.phone = phone;
            this.department = department;
            this.course = course;
        }

        double attendance() {
            return totalClasses == 0 ? 0 :
                    attended * 100.0 / totalClasses;
        }

        double balance() {
            return totalFee - paidFee;
        }

        double average() {

            if (marks.isEmpty()) return 0;

            double sum = 0;

            for (double m : marks.values()) {
                sum += m;
            }

            return sum / marks.size();
        }

        String grade(double m) {

            if (m >= 90) return "A+";
            if (m >= 80) return "A";
            if (m >= 70) return "B";
            if (m >= 60) return "C";
            if (m >= 50) return "D";

            return "F";
        }

        String line() {

            StringBuilder ms = new StringBuilder();

            for (Map.Entry<String, Double> e : marks.entrySet()) {

                if (ms.length() > 0)
                    ms.append(";");

                ms.append(clean(e.getKey()))
                  .append(":")
                  .append(e.getValue());
            }

            return roll + "|" + clean(name) + "|" + age + "|" +
                    clean(gender) + "|" + clean(email) + "|" +
                    clean(phone) + "|" + clean(department) + "|" +
                    clean(course) + "|" + attended + "|" +
                    totalClasses + "|" + totalFee + "|" +
                    paidFee + "|" + ms;
        }

        static Student parse(String line) {

            String[] p = line.split("\\|", -1);

            if (p.length != 13) return null;

            try {

                Student s = new Student(
                    Integer.parseInt(p[0]),
                    p[1],
                    Integer.parseInt(p[2]),
                    p[3], p[4], p[5], p[6], p[7]
                );

                s.attended = Integer.parseInt(p[8]);
                s.totalClasses = Integer.parseInt(p[9]);

                s.totalFee = Double.parseDouble(p[10]);
                s.paidFee = Double.parseDouble(p[11]);

                if (!p[12].isEmpty()) {

                    for (String item : p[12].split(";")) {

                        int k = item.lastIndexOf(':');

                        if (k > 0) {
                            s.marks.put(
                                item.substring(0, k),
                                Double.parseDouble(
                                    item.substring(k + 1)
                                )
                            );
                        }
                    }
                }

                return s;

            } catch (Exception e) {
                return null;
            }
        }

        static String clean(String s) {

            return s == null ? "" :
                s.replace("|", "/")
                 .replace("\n", " ")
                 .replace("\r", " ")
                 .replace(";", ",");
        }
    }

    // COURSE CLASS
    static class Course {

        String code, name, department;

        Course(String c, String n, String d) {
            code = c;
            name = n;
            department = d;
        }

        String line() {
            return code + "|" + name + "|" + department;
        }

        static Course parse(String l) {

            String[] p = l.split("\\|", -1);

            return p.length == 3 ?
                    new Course(p[0], p[1], p[2]) : null;
        }
    }

    // MAIN METHOD
    public static void main(String[] args) {

        initFiles();

        System.out.println("==============================================");
        System.out.println("       SMART STUDENT MANAGEMENT SYSTEM");
        System.out.println("==============================================");

        if (!login()) {
            System.out.println("Login failed.");
            return;
        }

        if (role.equals("ADMIN")) {
            adminMenu();
        } else {
            studentMenu();
        }

        System.out.println("Logged out. Thank you!");
    }

    // CREATE REQUIRED FILES
    static void initFiles() {

        try {

            File f = new File(LOGIN_FILE);

            if (!f.exists()) {

                try (PrintWriter w = new PrintWriter(f)) {
                    w.println("admin admin123 ADMIN");
                }
            }

            new File(STUDENT_FILE).createNewFile();
            new File(COURSE_FILE).createNewFile();
            new File(ATTENDANCE_FILE).createNewFile();

        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    // LOGIN SYSTEM
    static boolean login() {

        System.out.println("\n--------------- LOGIN ---------------");

        System.out.print("Username: ");
        String u = in.nextLine().trim();

        System.out.print("Password: ");
        String pw = in.nextLine().trim();

        try (BufferedReader br =
                new BufferedReader(new FileReader(LOGIN_FILE))) {

            String l;

            while ((l = br.readLine()) != null) {

                String[] p = l.trim().split("\\s+");

                if (p.length >= 3 &&
                    p[0].equals(u) &&
                    p[1].equals(pw)) {

                    if (p[2].equalsIgnoreCase("ADMIN")) {

                        role = "ADMIN";
                        return true;
                    }

                    if (p.length == 4 &&
                        p[2].equalsIgnoreCase("STUDENT")) {

                        studentRoll = Integer.parseInt(p[3]);

                        if (find(loadStudents(), studentRoll) != null) {

                            role = "STUDENT";
                            return true;
                        }
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Login error: " + e.getMessage());
        }

        return false;
    }

    // ADMIN DASHBOARD
    static void adminMenu() {

        while (true) {

            System.out.println("\n============= ADMIN DASHBOARD =============");

            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student");
            System.out.println("4. Edit Basic Information");
            System.out.println("5. Manage Attendance");
            System.out.println("6. Manage Fees");
            System.out.println("7. Assign / Change Course");
            System.out.println("8. Manage Subject Marks");
            System.out.println("9. Academic Report");
            System.out.println("10. Course Management");
            System.out.println("11. Delete Student");
            System.out.println("12. Admin Analytics Dashboard");
            System.out.println("13. Fee Reminder Center");
            System.out.println("14. Student Performance Predictor");
            System.out.println("15. Generate Reports (TXT / CSV)");
            System.out.println("16. Mark Daily Attendance (with date)");
            System.out.println("17. Logout");

            switch (integer("Choice: ")) {

                case 1: addStudent(); break;
                case 2: viewAll(); break;
                case 3: searchStudent(); break;
                case 4: editBasic(); break;
                case 5: editAttendance(); break;
                case 6: editFees(); break;
                case 7: assignCourse(); break;
                case 8: editMarks(); break;
                case 9: report(); break;
                case 10: courseMenu(); break;
                case 11: deleteStudent(); break;
                case 12: adminAnalytics(); break;
                case 13: feeReminderCenter(); break;
                case 14: predictForAdmin(); break;
                case 15: generateAdminReports(); break;
                case 16: markDailyAttendance(); break;
                case 17: return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // STUDENT DASHBOARD - VIEW ONLY
    static void studentMenu() {

        while (true) {

            Student s = find(loadStudents(), studentRoll);

            if (s == null) {
                System.out.println("Student record unavailable. Contact Admin.");
                return;
            }

            System.out.println("\n============= STUDENT DASHBOARD =============");

            System.out.println("1. View Basic Information");
            System.out.println("2. View Attendance");
            System.out.println("3. View Fee Details");
            System.out.println("4. View Course Details");
            System.out.println("5. View Subject Marks and Grades");
            System.out.println("6. View Academic Summary");
            System.out.println("7. Personalized Dashboard");
            System.out.println("8. Smart Attendance Alert");
            System.out.println("9. Fee Reminder");
            System.out.println("10. Student Analytics");
            System.out.println("11. Performance Prediction");
            System.out.println("12. Download My Report (TXT)");
            System.out.println("13. My Attendance History (Present / Absent Dates)");
            System.out.println("14. Logout");

            switch (integer("Choice: ")) {

                case 1: basic(s); break;
                case 2: attendance(s); break;
                case 3: fees(s); break;
                case 4: course(s); break;
                case 5: marks(s); break;
                case 6: summary(s); break;
                case 7: personalizedDashboard(s); break;
                case 8: attendanceAlert(s); break;
                case 9: feeReminder(s); break;
                case 10: studentAnalytics(s); break;
                case 11: predictPerformance(s); break;
                case 12: exportStudentReport(s); break;
                case 13: viewAttendanceHistory(s.roll); break;
                case 14: return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // ADD STUDENT
    static void addStudent() {

        List<Student> a = loadStudents();

        int r = integer("Roll number: ");

        if (find(a, r) != null) {
            System.out.println("Roll number already exists.");
            return;
        }

        String n = ask("Full name: ");

        int age = integer("Age: ");

        if (age < 1 || age > 100) {
            System.out.println("Invalid age.");
            return;
        }

        Student s = new Student(
            r, n, age,
            ask("Gender: "),
            ask("Email: "),
            ask("Phone: "),
            ask("Department: "),
            "Not assigned"
        );

        List<Course> cs = loadCourses();

        if (!cs.isEmpty()) {

            showCourses();

            String c = ask("Course code (Enter to skip): ", true);

            Course found = courseByCode(cs, c);

            if (found != null) {
                s.course = found.name;
                s.department = found.department;
            }
        }

        String username = ask("Create student username: ");

        if (usernameExists(username)) {
            System.out.println("Username already exists.");
            return;
        }

        String password = ask("Create temporary password: ");

        a.add(s);

        if (saveStudents(a)) {

            try (PrintWriter w =
                    new PrintWriter(new FileWriter(LOGIN_FILE, true))) {

                w.println(username + " " + password + " STUDENT " + r);

                System.out.println("Student record and login account created.");

            } catch (IOException e) {
                System.out.println("Could not create login: " + e.getMessage());
            }
        }
    }

    // VIEW ALL STUDENTS
    static void viewAll() {

        List<Student> a = loadStudents();

        if (a.isEmpty()) {
            System.out.println("No student records.");
            return;
        }

        System.out.printf(
            "%-8s %-20s %-18s %-12s%n",
            "Roll", "Name", "Course", "Attendance"
        );

        for (Student s : a) {

            System.out.printf(
                Locale.US,
                "%-8d %-20s %-18s %.2f%%%n",
                s.roll,
                shorten(s.name, 19),
                shorten(s.course, 17),
                s.attendance()
            );
        }
    }

    // SEARCH STUDENT
    static void searchStudent() {

        Student s = getAdminStudent();

        if (s != null) {
            basic(s);
            attendance(s);
            fees(s);
            course(s);
            marks(s);
            summary(s);
        }
    }

    static Student getAdminStudent() {

        Student s = find(
            loadStudents(),
            integer("Student roll number: ")
        );

        if (s == null) {
            System.out.println("Student not found.");
        }

        return s;
    }

    // EDIT BASIC INFORMATION
    static void editBasic() {

        List<Student> a = loadStudents();

        Student s = find(a, integer("Roll number: "));

        if (s == null) {
            System.out.println("Student not found.");
            return;
        }

        s.name = change("Name", s.name);
        s.gender = change("Gender", s.gender);
        s.email = change("Email", s.email);
        s.phone = change("Phone", s.phone);
        s.department = change("Department", s.department);

        String ag = change("Age", String.valueOf(s.age));

        try {

            int x = Integer.parseInt(ag);

            if (x > 0 && x <= 100) {
                s.age = x;
            }

        } catch (Exception e) {
            System.out.println("Invalid age; unchanged.");
        }

        saveStudents(a);

        System.out.println("Basic information updated.");
    }

    // ATTENDANCE MANAGEMENT
    static void editAttendance() {

        List<Student> a = loadStudents();

        Student s = find(a, integer("Roll number: "));

        if (s == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println("1. Add sessions");
        System.out.println("2. Replace totals");

        int c = integer("Choice: ");

        if (c == 1) {

            int p = integer("Additional classes attended: ");
            int ab = integer("Additional classes absent: ");

            if (p < 0 || ab < 0) {
                System.out.println("Cannot be negative.");
                return;
            }

            s.attended += p;
            s.totalClasses += p + ab;

        } else if (c == 2) {

            int t = integer("Total classes: ");
            int p = integer("Classes attended: ");

            if (t < 0 || p < 0 || p > t) {
                System.out.println("Invalid attendance.");
                return;
            }

            s.totalClasses = t;
            s.attended = p;

        } else {
            return;
        }

        saveStudents(a);

        System.out.printf(
            Locale.US,
            "Attendance updated: %.2f%%%n",
            s.attendance()
        );
    }

    // FEE MANAGEMENT
    static void editFees() {

        List<Student> a = loadStudents();

        Student s = find(a, integer("Roll number: "));

        if (s == null) {
            System.out.println("Student not found.");
            return;
        }

        double total = decimal("Total fee: ");
        double paid = decimal("Total paid: ");

        if (total < 0 || paid < 0 || paid > total) {
            System.out.println("Invalid fee values.");
            return;
        }

        s.totalFee = total;
        s.paidFee = paid;

        saveStudents(a);

        System.out.printf(
            Locale.US,
            "Fee balance: %.2f%n",
            s.balance()
        );
    }

    // COURSE ASSIGNMENT
    static void assignCourse() {

        List<Student> a = loadStudents();

        Student s = find(a, integer("Roll number: "));

        if (s == null) {
            System.out.println("Student not found.");
            return;
        }

        List<Course> cs = loadCourses();

        if (cs.isEmpty()) {
            System.out.println("Add courses first.");
            return;
        }

        showCourses();

        Course c = courseByCode(cs, ask("Course code: "));

        if (c == null) {
            System.out.println("Course not found.");
            return;
        }

        s.course = c.name;
        s.department = c.department;

        saveStudents(a);

        System.out.println("Course assigned.");
    }

    // SUBJECT MARKS MANAGEMENT
    static void editMarks() {

        List<Student> a = loadStudents();

        Student s = find(a, integer("Roll number: "));

        if (s == null) {
            System.out.println("Student not found.");
            return;
        }

        marks(s);

        System.out.println("1. Add / Update subject");
        System.out.println("2. Remove subject");

        int c = integer("Choice: ");

        if (c == 1) {

            String sub = ask("Subject name: ");

            double m = decimal("Marks (0-100): ");

            if (m < 0 || m > 100) {
                System.out.println("Marks must be 0-100.");
                return;
            }

            s.marks.put(sub, m);

        } else if (c == 2) {

            s.marks.remove(ask("Subject to remove: "));

        } else {
            return;
        }

        saveStudents(a);

        System.out.println("Marks updated.");
    }

    // ACADEMIC REPORT
    static void report() {

        List<Student> a = loadStudents();

        if (a.isEmpty()) {
            System.out.println("No records.");
            return;
        }

        double att = 0, markSum = 0;

        int withMarks = 0, feePending = 0;

        Student top = null;

        for (Student s : a) {

            att += s.attendance();

            if (s.balance() > 0.009) {
                feePending++;
            }

            if (!s.marks.isEmpty()) {

                withMarks++;
                markSum += s.average();

                if (top == null || s.average() > top.average()) {
                    top = s;
                }
            }
        }

        System.out.println("\n========== ADMIN REPORT ==========");

        System.out.println("Students: " + a.size());

        System.out.printf(
            Locale.US,
            "Average attendance: %.2f%%%n",
            att / a.size()
        );

        System.out.println("Students with pending fees: " + feePending);

        if (withMarks > 0) {

            System.out.printf(
                Locale.US,
                "Average marks: %.2f%%%n",
                markSum / withMarks
            );

            System.out.println(
                "Top performer: " + top.name +
                " (Roll " + top.roll + ")"
            );

        } else {
            System.out.println("No marks have been entered.");
        }
    }

    // DELETE STUDENT
    static void deleteStudent() {

        List<Student> a = loadStudents();

        Student s = find(
            a,
            integer("Roll number to delete: ")
        );

        if (s == null) {
            System.out.println("Student not found.");
            return;
        }

        if (!ask("Type YES to confirm deletion: ")
                .equalsIgnoreCase("YES")) {

            System.out.println("Cancelled.");
            return;
        }

        a.remove(s);

        if (saveStudents(a)) {
            removeStudentLogin(s.roll);
            System.out.println("Student and login deleted.");
        }
    }

    // COURSE MANAGEMENT
    static void courseMenu() {

        while (true) {

            System.out.println("\n------ COURSE MANAGEMENT ------");

            System.out.println("1. Add Course");
            System.out.println("2. View Courses");
            System.out.println("3. Delete Course");
            System.out.println("4. Back");

            int c = integer("Choice: ");

            if (c == 1) {

                List<Course> a = loadCourses();

                String code = ask("Course code: ");

                if (courseByCode(a, code) != null) {
                    System.out.println("Code exists.");
                    continue;
                }

                a.add(new Course(
                    code,
                    ask("Course name: "),
                    ask("Department: ")
                ));

                saveCourses(a);

                System.out.println("Course added.");

            } else if (c == 2) {

                showCourses();

            } else if (c == 3) {

                List<Course> a = loadCourses();

                String code = ask("Course code: ");

                boolean ok = a.removeIf(
                    x -> x.code.equalsIgnoreCase(code)
                );

                saveCourses(a);

                System.out.println(
                    ok ? "Course deleted." : "Course not found."
                );

            } else if (c == 4) {

                return;

            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    // ================================================================
    // SMART FEATURES (CORE JAVA ONLY - NO EXTERNAL DEPENDENCIES)
    // ================================================================

    static final double REQUIRED_ATTENDANCE = 75.0;

    // 1. Personalized dashboard: one-screen view of all key information.
    static void personalizedDashboard(Student s) {
        System.out.println("\n========== MY PERSONALIZED DASHBOARD ==========");
        System.out.println("Welcome, " + s.name + " (Roll: " + s.roll + ")");
        System.out.printf(Locale.US, "Attendance : %.2f%% (%d/%d classes)%n",
                s.attendance(), s.attended, s.totalClasses);
        System.out.printf(Locale.US, "Fee balance: %.2f%n", s.balance());
        System.out.println("Fee status : " + (s.balance() <= 0.009 ? "PAID" : "PENDING"));
        System.out.println("Course     : " + s.course);
        if (s.marks.isEmpty()) {
            System.out.println("Marks      : Not entered yet");
        } else {
            System.out.printf(Locale.US, "Average    : %.2f%% (%s)%n",
                    s.average(), s.grade(s.average()));
        }
        System.out.println("-----------------------------------------------");
        attendanceAlert(s);
        feeReminder(s);
        System.out.println("===============================================");
    }

    // 2. Attendance alert and classes needed to reach the 75% target.
    static void attendanceAlert(Student s) {
        System.out.println("\n========== SMART ATTENDANCE ALERT ==========");
        double current = s.attendance();
        System.out.printf(Locale.US, "Current attendance: %.2f%%%n", current);
        System.out.printf(Locale.US, "Required attendance: %.2f%%%n", REQUIRED_ATTENDANCE);
        if (s.totalClasses == 0) {
            System.out.println("No attendance has been recorded yet.");
        } else if (current >= REQUIRED_ATTENDANCE) {
            System.out.println("STATUS: GOOD - You are meeting the attendance target.");
            System.out.println("Continue attending classes to maintain your percentage.");
        } else {
            int needed = (int)Math.ceil((REQUIRED_ATTENDANCE * s.totalClasses
                    - 100.0 * s.attended) / (100.0 - REQUIRED_ATTENDANCE));
            System.out.println("STATUS: WARNING - Attendance is below the target.");
            System.out.println("Attend the next " + Math.max(0, needed)
                    + " consecutive classes without absence to reach 75%.");
        }
        System.out.println("============================================");
    }

    // 3. Fee reminder based on stored total and paid amounts.
    static void feeReminder(Student s) {
        System.out.println("\n============== FEE REMINDER ==============");
        System.out.printf(Locale.US, "Total fee : %.2f%nPaid      : %.2f%nPending   : %.2f%n",
                s.totalFee, s.paidFee, s.balance());
        if (s.totalFee <= 0) {
            System.out.println("No fee amount has been configured. Contact Admin.");
        } else if (s.balance() <= 0.009) {
            System.out.println("Reminder: No pending fee. Your fee account is clear.");
        } else {
            System.out.println("REMINDER: Please contact the accounts office and clear your pending fee.");
        }
        System.out.println("==========================================");
    }

    // 4. Subject-wise analytics for an individual student.
    static void studentAnalytics(Student s) {
        System.out.println("\n========== STUDENT ANALYTICS ==========");
        if (s.marks.isEmpty()) {
            System.out.println("No subject marks available for analysis.");
            return;
        }
        Map.Entry<String, Double> best = null, lowest = null;
        for (Map.Entry<String, Double> e : s.marks.entrySet()) {
            if (best == null || e.getValue() > best.getValue()) best = e;
            if (lowest == null || e.getValue() < lowest.getValue()) lowest = e;
            int bars = (int)Math.round(e.getValue() / 5.0);
            System.out.printf(Locale.US, "%-22s %6.2f  %s%n", shorten(e.getKey(), 21),
                    e.getValue(), repeatChar('#', bars));
        }
        System.out.printf(Locale.US, "Average score : %.2f%%%n", s.average());
        System.out.println("Overall grade: " + s.grade(s.average()));
        System.out.println("Strongest subject: " + best.getKey() + " (" + best.getValue() + ")");
        System.out.println("Needs attention : " + lowest.getKey() + " (" + lowest.getValue() + ")");
        System.out.println("=======================================");
    }

    // 5. Rule-based performance forecast (not a trained ML model).
    static void predictPerformance(Student s) {
        System.out.println("\n====== STUDENT PERFORMANCE PREDICTION ======");
        if (s.marks.isEmpty()) {
            System.out.println("Prediction unavailable: enter subject marks first.");
            return;
        }
        double avg = s.average();
        double att = s.attendance();
        String result;
        String advice;
        if (avg >= 80 && att >= REQUIRED_ATTENDANCE) {
            result = "HIGH - currently on a strong academic track";
            advice = "Maintain your study routine and attendance.";
        } else if (avg >= 60 && att >= 60) {
            result = "MODERATE - improvement is recommended";
            advice = "Revise weaker subjects and improve class attendance.";
        } else {
            result = "AT RISK - immediate improvement is recommended";
            advice = "Meet your faculty, follow a study plan and attend classes regularly.";
        }
        System.out.printf(Locale.US, "Marks average: %.2f%%%nAttendance   : %.2f%%%n", avg, att);
        System.out.println("Rule-based outlook: " + result);
        System.out.println("Recommendation    : " + advice);
        System.out.println("Note: This is an indicative rule-based estimate, not a guaranteed result or trained AI model.");
        System.out.println("=============================================");
    }

    // Admin view of the predictor for a selected student.
    static void predictForAdmin() {
        Student s = getAdminStudent();
        if (s != null) predictPerformance(s);
    }

    // 6. Admin analytics across all stored student records.
    static void adminAnalytics() {
        List<Student> a = loadStudents();
        System.out.println("\n========== ADMIN ANALYTICS DASHBOARD ==========");
        if (a.isEmpty()) {
            System.out.println("No student records available.");
            return;
        }
        int lowAttendance = 0, pending = 0, withMarks = 0, highPerformers = 0;
        double attendanceTotal = 0, averageTotal = 0, feeTotal = 0, feePaid = 0, feePending = 0;
        Student top = null;
        for (Student s : a) {
            attendanceTotal += s.attendance();
            if (s.totalClasses > 0 && s.attendance() < REQUIRED_ATTENDANCE) lowAttendance++;
            if (s.balance() > 0.009) pending++;
            feeTotal += s.totalFee;
            feePaid += s.paidFee;
            feePending += Math.max(0, s.balance());
            if (!s.marks.isEmpty()) {
                withMarks++;
                averageTotal += s.average();
                if (s.average() >= 80) highPerformers++;
                if (top == null || s.average() > top.average()) top = s;
            }
        }
        System.out.println("Total students             : " + a.size());
        System.out.printf(Locale.US, "Average attendance         : %.2f%%%n", attendanceTotal / a.size());
        System.out.println("Students below 75%         : " + lowAttendance);
        System.out.println("Students with pending fees : " + pending);
        System.out.printf(Locale.US, "Total fees configured      : %.2f%n", feeTotal);
        System.out.printf(Locale.US, "Fees collected             : %.2f%n", feePaid);
        System.out.printf(Locale.US, "Fees pending               : %.2f%n", feePending);
        if (withMarks > 0) {
            System.out.printf(Locale.US, "Average student score      : %.2f%%%n", averageTotal / withMarks);
            System.out.println("Students averaging 80%+    : " + highPerformers);
            System.out.println("Top performer              : " + top.name + " (Roll " + top.roll + ")");
        } else {
            System.out.println("Academic analytics          : No marks entered yet");
        }
        System.out.println("===============================================");
    }

    // Admin fee reminder list.
    static void feeReminderCenter() {
        List<Student> a = loadStudents();
        System.out.println("\n============= FEE REMINDER CENTER =============");
        int count = 0;
        for (Student s : a) {
            if (s.balance() > 0.009) {
                System.out.printf(Locale.US, "Roll: %-8d Name: %-22s Pending: %.2f%n",
                        s.roll, shorten(s.name, 21), s.balance());
                count++;
            }
        }
        if (count == 0) System.out.println("No pending fee balances found.");
        else System.out.println("Students requiring fee follow-up: " + count);
        System.out.println("Reminder list only; no payment is processed by this application.");
        System.out.println("===============================================");
    }

    // 7. Report generation: TXT for one student, TXT + CSV for all students.
    static void exportStudentReport(Student s) {
        String fileName = "student_report_" + s.roll + ".txt";
        try (PrintWriter w = new PrintWriter(new FileWriter(fileName))) {
            writeStudentReport(w, s);
            System.out.println("Your report was saved as: " + fileName);
        } catch (IOException e) {
            System.out.println("Could not generate report: " + e.getMessage());
        }
    }

    static void generateAdminReports() {
        List<Student> a = loadStudents();
        try (PrintWriter w = new PrintWriter(new FileWriter("all_students_report.txt"))) {
            w.println("SMART STUDENT MANAGEMENT SYSTEM - STUDENT REPORT");
            w.println("Generated: " + new Date());
            w.println("Total students: " + a.size());
            for (Student s : a) {
                w.println("\n----------------------------------------");
                writeStudentReport(w, s);
            }
            System.out.println("Created all_students_report.txt");
        } catch (IOException e) {
            System.out.println("TXT report error: " + e.getMessage());
        }
        try (PrintWriter w = new PrintWriter(new FileWriter("students_export.csv"))) {
            w.println("Roll,Name,Email,Department,Course,AttendancePercent,TotalFee,PaidFee,PendingFee,AverageMarks,Grade");
            for (Student s : a) {
                w.printf(Locale.US, "%d,%s,%s,%s,%s,%.2f,%.2f,%.2f,%.2f,%.2f,%s%n",
                        s.roll, csv(s.name), csv(s.email), csv(s.department), csv(s.course),
                        s.attendance(), s.totalFee, s.paidFee, s.balance(),
                        s.marks.isEmpty() ? 0.0 : s.average(),
                        s.marks.isEmpty() ? "Not entered" : s.grade(s.average()));
            }
            System.out.println("Created students_export.csv");
        } catch (IOException e) {
            System.out.println("CSV report error: " + e.getMessage());
        }
    }

    static void writeStudentReport(PrintWriter w, Student s) {
        w.println("STUDENT ACADEMIC REPORT");
        w.println("Roll number: " + s.roll);
        w.println("Name: " + s.name);
        w.println("Email: " + s.email);
        w.println("Department: " + s.department);
        w.println("Course: " + s.course);
        w.printf(Locale.US, "Attendance: %.2f%% (%d/%d)%n", s.attendance(), s.attended, s.totalClasses);
        w.printf(Locale.US, "Total fee: %.2f | Paid: %.2f | Pending: %.2f%n", s.totalFee, s.paidFee, s.balance());
        w.println("Subject marks:");
        if (s.marks.isEmpty()) w.println("No marks entered.");
        else for (Map.Entry<String, Double> e : s.marks.entrySet())
            w.printf(Locale.US, "  %s: %.2f (%s)%n", e.getKey(), e.getValue(), s.grade(e.getValue()));
        if (!s.marks.isEmpty()) w.printf(Locale.US, "Average: %.2f%% | Overall grade: %s%n", s.average(), s.grade(s.average()));
    }

    static String csv(String value) {
        String v = value == null ? "" : value.replace("\"", "\"\"");
        return "\"" + v + "\"";
    }

    static String repeatChar(char ch, int count) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < count; i++) b.append(ch);
        return b.toString();
    }

    // STUDENT VIEW METHODS

    static void basic(Student s) {

        System.out.println("\n--- BASIC INFORMATION ---");

        System.out.println("Roll: " + s.roll);
        System.out.println("Name: " + s.name);
        System.out.println("Age: " + s.age);
        System.out.println("Gender: " + s.gender);
        System.out.println("Email: " + s.email);
        System.out.println("Phone: " + s.phone);
        System.out.println("Department: " + s.department);
    }

    static void attendance(Student s) {

        System.out.println("\n--- ATTENDANCE ---");

        System.out.println("Attended: " + s.attended);
        System.out.println("Total classes: " + s.totalClasses);

        System.out.printf(
            Locale.US,
            "Attendance percentage: %.2f%%%n",
            s.attendance()
        );
        System.out.println("\nRecent attendance records:");
        viewAttendanceHistory(s.roll);
    }

    // ADMIN: record one attendance entry per student per date.
    static void markDailyAttendance() {
        List<Student> students = loadStudents();
        if (students.isEmpty()) {
            System.out.println("No students are registered.");
            return;
        }
        int roll = integer("Student roll number: ");
        Student student = find(students, roll);
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }
        System.out.print("Attendance date (YYYY-MM-DD, press Enter for today): ");
        String dateInput = in.nextLine().trim();
        LocalDate date;
        try {
            date = dateInput.isEmpty() ? LocalDate.now() : LocalDate.parse(dateInput);
        } catch (DateTimeParseException ex) {
            System.out.println("Invalid date. Use YYYY-MM-DD.");
            return;
        }
        if (date.isAfter(LocalDate.now())) {
            System.out.println("Future attendance dates are not allowed.");
            return;
        }
        if (hasAttendanceRecord(roll, date.toString())) {
            System.out.println("Attendance is already recorded for this student on " + date + ".");
            return;
        }
        System.out.println("1. Present\n2. Absent");
        int choice = integer("Select status: ");
        if (choice != 1 && choice != 2) {
            System.out.println("Invalid status.");
            return;
        }
        String status = choice == 1 ? "PRESENT" : "ABSENT";
        try (PrintWriter out = new PrintWriter(new FileWriter(ATTENDANCE_FILE, true))) {
            out.println(roll + "|" + date + "|" + status);
        } catch (IOException ex) {
            System.out.println("Could not save attendance: " + ex.getMessage());
            return;
        }
        student.totalClasses++;
        if (choice == 1) student.attended++;
        saveStudents(students);
        System.out.println("Saved: " + student.name + " - " + status + " - " + date);
        System.out.printf(Locale.US, "Updated attendance: %.2f%%%n", student.attendance());
    }

    static boolean hasAttendanceRecord(int roll, String date) {
        try (BufferedReader br = new BufferedReader(new FileReader(ATTENDANCE_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|", -1);
                if (parts.length == 3 && parts[0].equals(String.valueOf(roll)) && parts[1].equals(date)) return true;
            }
        } catch (IOException ex) {
            System.out.println("Could not check attendance records: " + ex.getMessage());
        }
        return false;
    }

    // STUDENT: show the complete date-wise history, including absent dates.
    static void viewAttendanceHistory(int roll) {
        System.out.println("\n========== MY ATTENDANCE HISTORY ==========");
        int present = 0, absent = 0;
        boolean found = false;
        try (BufferedReader br = new BufferedReader(new FileReader(ATTENDANCE_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|", -1);
                if (parts.length == 3 && parts[0].equals(String.valueOf(roll))) {
                    found = true;
                    System.out.printf("Date: %-12s Status: %s%n", parts[1], parts[2]);
                    if (parts[2].equals("PRESENT")) present++;
                    else if (parts[2].equals("ABSENT")) absent++;
                }
            }
        } catch (IOException ex) {
            System.out.println("Could not read attendance history: " + ex.getMessage());
            return;
        }
        if (!found) System.out.println("No date-wise attendance records found yet.");
        System.out.println("-------------------------------------------");
        System.out.println("Present days: " + present);
        System.out.println("Absent days : " + absent);
        System.out.println("Total marked days: " + (present + absent));
    }

    static void fees(Student s) {

        System.out.println("\n--- FEE DETAILS ---");

        System.out.printf(
            Locale.US,
            "Total fee: %.2f%nPaid: %.2f%nBalance: %.2f%n",
            s.totalFee, s.paidFee, s.balance()
        );

        System.out.println(
            "Status: " +
            (s.balance() <= 0.009 ? "PAID" : "PENDING")
        );
    }

    static void course(Student s) {

        System.out.println("\n--- COURSE DETAILS ---");

        System.out.println("Course: " + s.course);
        System.out.println("Department: " + s.department);
    }

    static void marks(Student s) {

        System.out.println("\n--- SUBJECT MARKS ---");

        if (s.marks.isEmpty()) {
            System.out.println("No marks entered yet.");
            return;
        }

        System.out.printf(
            "%-25s %-10s %-8s%n",
            "Subject", "Marks", "Grade"
        );

        for (Map.Entry<String, Double> e : s.marks.entrySet()) {

            System.out.printf(
                Locale.US,
                "%-25s %-10.2f %-8s%n",
                e.getKey(),
                e.getValue(),
                s.grade(e.getValue())
            );
        }

        System.out.printf(
            Locale.US,
            "Average: %.2f%%%n",
            s.average()
        );
    }

    static void summary(Student s) {

        System.out.println("\n--- ACADEMIC SUMMARY ---");

        System.out.printf(
            Locale.US,
            "Attendance: %.2f%%%n",
            s.attendance()
        );

        if (s.marks.isEmpty()) {
            System.out.println("Marks: Not entered");
        } else {

            System.out.printf(
                Locale.US,
                "Average: %.2f%% | Grade: %s%n",
                s.average(),
                s.grade(s.average())
            );
        }

        System.out.println(
            "Fee status: " +
            (s.balance() <= 0.009 ? "PAID" : "PENDING")
        );

        System.out.printf(
            Locale.US,
            "Fee balance: %.2f%n",
            s.balance()
        );
    }

    // FILE HANDLING

    static List<Student> loadStudents() {

        List<Student> a = new ArrayList<>();

        try (BufferedReader b =
                new BufferedReader(new FileReader(STUDENT_FILE))) {

            String l;

            while ((l = b.readLine()) != null) {

                Student s = Student.parse(l);

                if (s != null) {
                    a.add(s);
                }
            }

        } catch (IOException e) {
            System.out.println("Student file error: " + e.getMessage());
        }

        return a;
    }

    static boolean saveStudents(List<Student> a) {

        try (PrintWriter w =
                new PrintWriter(new FileWriter(STUDENT_FILE))) {

            for (Student s : a) {
                w.println(s.line());
            }

            return true;

        } catch (IOException e) {
            System.out.println("Save error: " + e.getMessage());
            return false;
        }
    }

    static List<Course> loadCourses() {

        List<Course> a = new ArrayList<>();

        try (BufferedReader b =
                new BufferedReader(new FileReader(COURSE_FILE))) {

            String l;

            while ((l = b.readLine()) != null) {

                Course c = Course.parse(l);

                if (c != null) {
                    a.add(c);
                }
            }

        } catch (IOException e) {
            System.out.println("Course file error: " + e.getMessage());
        }

        return a;
    }

    static void saveCourses(List<Course> a) {

        try (PrintWriter w =
                new PrintWriter(new FileWriter(COURSE_FILE))) {

            for (Course c : a) {
                w.println(c.line());
            }

        } catch (IOException e) {
            System.out.println("Course save error: " + e.getMessage());
        }
    }

    static void removeStudentLogin(int roll) {

        List<String> keep = new ArrayList<>();

        try (BufferedReader b =
                new BufferedReader(new FileReader(LOGIN_FILE))) {

            String l;

            while ((l = b.readLine()) != null) {

                String[] p = l.trim().split("\\s+");

                if (!(p.length == 4 &&
                    p[2].equalsIgnoreCase("STUDENT") &&
                    p[3].equals(String.valueOf(roll)))) {

                    keep.add(l);
                }
            }

        } catch (IOException e) {
            return;
        }

        try (PrintWriter w =
                new PrintWriter(new FileWriter(LOGIN_FILE))) {

            for (String l : keep) {
                w.println(l);
            }

        } catch (IOException e) {
            System.out.println("Could not update login file.");
        }
    }

    static boolean usernameExists(String u) {

        try (BufferedReader b =
                new BufferedReader(new FileReader(LOGIN_FILE))) {

            String l;

            while ((l = b.readLine()) != null) {

                String[] p = l.trim().split("\\s+");

                if (p.length > 0 && p[0].equalsIgnoreCase(u)) {
                    return true;
                }
            }

        } catch (IOException ignored) {
        }

        return false;
    }

    // HELPER METHODS

    static Student find(List<Student> a, int roll) {

        for (Student s : a) {
            if (s.roll == roll) {
                return s;
            }
        }

        return null;
    }

    static Course courseByCode(List<Course> a, String code) {

        for (Course c : a) {

            if (c.code.equalsIgnoreCase(code)) {
                return c;
            }
        }

        return null;
    }

    static void showCourses() {

        List<Course> a = loadCourses();

        if (a.isEmpty()) {
            System.out.println("No courses available.");
            return;
        }

        System.out.printf(
            "%-12s %-28s %-22s%n",
            "Code", "Course", "Department"
        );

        for (Course c : a) {

            System.out.printf(
                "%-12s %-28s %-22s%n",
                c.code, c.name, c.department
            );
        }
    }

    static int integer(String p) {

        while (true) {

            System.out.print(p);

            try {
                return Integer.parseInt(in.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Enter a valid integer.");
            }
        }
    }

    static double decimal(String p) {

        while (true) {

            System.out.print(p);

            try {
                return Double.parseDouble(in.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Enter a valid amount/number.");
            }
        }
    }

    static String ask(String p) {
        return ask(p, false);
    }

    static String ask(String p, boolean allowEmpty) {

        while (true) {

            System.out.print(p);

            String s = in.nextLine().trim();

            if (allowEmpty || !s.isEmpty()) {
                return s;
            }

            System.out.println("Cannot be empty.");
        }
    }

    static String change(String label, String old) {

        System.out.print(label + " [" + old + "]: ");

        String s = in.nextLine().trim();

        return s.isEmpty() ? old : s;
    }

    static String shorten(String s, int n) {

        return s.length() <= n ?
                s : s.substring(0, n - 1) + "…";
    }
}
