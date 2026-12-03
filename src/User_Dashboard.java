import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.awt.Font;

// One dashboard for every account type. The form has every button;
// the constructor hides the ones the logged-in user isn't allowed to use.
public class User_Dashboard extends JFrame{
    private JPanel pnlRoot;
    private JButton logoutButton;
    private JComboBox<Course> courseComboBox;
    private JButton courseButton;
    private JTabbedPane tabbedPane1;
    private JLabel welcomeLabel;
    private JList<String> assignmentList;
    private JTextArea detailsArea;
    private JButton addAssignmentButton;
    private JButton submitButton;
    private JButton gradeButton;
    private JTable gradesTable;
    private JList<String> peopleList;
    private JButton editAssignmentButton;
    private JButton removeAssignmentButton;
    private JLabel teacherLabel;
    private JLabel studentLabel;
    private JButton removeCourseButton;
    private JButton leaveCourseButton;
    private JTable usersTable;
    private JTextArea userDetailsArea;
    private JButton removeUserButton;
    private JButton assignTeacherButton;
    private JButton openMyFileButton;
    private JList<String> teacherList;
    private JPanel dashboardlabelPanel;
    private JLabel dashboardLabel;
    private JPanel courseoptionsPanel;
    private JLabel courseLabel;
    private JPanel assignmentPanel;
    private JScrollPane assignmentinnerPanel;
    private JScrollPane assignmentscrollPanel;
    private JScrollPane gradescrollPanel;
    private JPanel peoplePanel;
    private JPanel gradesPanel;
    private JPanel usersPanel;
    private JScrollPane userScrollPanel;
    private JScrollPane userDetailsScrollPanel;

    private final User currentUser;
    // The users in the Users table, in the same order as the rows (admin only)
    private final List<User> shownUsers = new ArrayList<>();

    public User_Dashboard(User user){
        currentUser = user;
        setContentPane(pnlRoot);
        setTitle("LMS Dashboard");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        //styles
        pnlRoot.setBackground(LMSTheme.MAROON);
        dashboardlabelPanel.setBackground(LMSTheme.MAROON);
        dashboardLabel.setFont(new Font("Arial", Font.BOLD, 14));
        dashboardLabel.setForeground(LMSTheme.GOLD);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        welcomeLabel.setForeground(LMSTheme.GOLD);
        LMSTheme.styleGoldButton(logoutButton);
        courseoptionsPanel.setBackground(LMSTheme.MAROON);
        courseLabel.setForeground(LMSTheme.GOLD);
        courseLabel.setFont(new Font("Arial", Font.BOLD, 13));
        tabbedPane1.setBackground(LMSTheme.MAROON);
        assignmentPanel.setBackground(LMSTheme.MAROON);
        assignmentinnerPanel.setBackground(LMSTheme.MAROON);
        assignmentscrollPanel.setBackground(LMSTheme.GOLD);
        LMSTheme.styleGoldButton(courseButton);
        LMSTheme.styleGoldButton(removeCourseButton);
        LMSTheme.styleGoldButton(assignTeacherButton);
        LMSTheme.styleGoldButton(addAssignmentButton);
        LMSTheme.styleGoldButton(submitButton);
        LMSTheme.styleGoldButton(gradeButton);
        LMSTheme.styleGoldButton(editAssignmentButton);
        LMSTheme.styleGoldButton(removeAssignmentButton);
        LMSTheme.styleGoldButton(openMyFileButton);
        assignmentList.setBackground(LMSTheme.CREAM);
        LMSTheme.styleMarronButton(removeUserButton);
        gradesPanel.setBackground(LMSTheme.GOLD);
        peoplePanel.setBackground(LMSTheme.GOLD);
        usersPanel.setBackground(LMSTheme.GOLD);

        LMSTheme.styleTable(gradesTable);
        LMSTheme.styleTable(usersTable);
        LMSTheme.styleList(peopleList);
        LMSTheme.styleList(teacherList);
        LMSTheme.styleList(assignmentList);
        LMSTheme.styleTextArea(detailsArea);
        LMSTheme.styleTextArea(userDetailsArea);

        LMSTheme.styleScrollPane(gradesTable);
        LMSTheme.styleScrollPane(usersTable);
        LMSTheme.styleScrollPane(peopleList);
        LMSTheme.styleScrollPane(teacherList);
        LMSTheme.styleScrollPane(assignmentList);
        LMSTheme.styleScrollPane(detailsArea);
        LMSTheme.styleScrollPane(userDetailsArea);

        userScrollPanel.setBackground(LMSTheme.GOLD);
        userDetailsScrollPanel.setBackground(LMSTheme.GOLD);



        welcomeLabel.setText("Welcome, " + user.getClass().getSimpleName() + " " + user.getName() + " (" + user.getID() + ")");

        // Same screen for everyone; the account type decides which buttons show
        boolean isTeacher = user instanceof Teacher;
        boolean isStudent = user instanceof Student;
        boolean isAdmin = user instanceof Admin;
        // Admins manage courses and users, not class work: they get Remove Course and the Users tab,
        // and don't see the Assignments or Grades tabs
        removeCourseButton.setVisible(isAdmin);
        assignTeacherButton.setVisible(isAdmin);
        if(isAdmin){
            // Remove Grades (index 1) before Assignments (index 0), so the indexes don't shift
            tabbedPane1.remove(1);
            tabbedPane1.remove(0);
        }else{
            tabbedPane1.remove(3); // the Users tab (4th tab) is only for admins
        }
        styleTabs();

        addAssignmentButton.setVisible(isTeacher);
        editAssignmentButton.setVisible(isTeacher);
        removeAssignmentButton.setVisible(isTeacher);
        gradeButton.setVisible(isTeacher);
        removeUserButton.setVisible(isTeacher || isAdmin);
        submitButton.setVisible(isStudent);
        leaveCourseButton.setVisible(isStudent);
        openMyFileButton.setVisible(isStudent);
        courseButton.setVisible(isTeacher || isStudent);
        courseButton.setText(isTeacher ? "Create Course" : "Join Course");

        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);

        loadCourses();

        courseComboBox.addActionListener(e -> refresh());
        assignmentList.addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()){
                showDetails();
            }
        });
        courseButton.addActionListener(e -> tryAction(isTeacher ? this::createCourse : this::joinCourse));
        addAssignmentButton.addActionListener(e -> tryAction(this::addAssignment));
        editAssignmentButton.addActionListener(e -> tryAction(this::editAssignment));
        removeAssignmentButton.addActionListener(e -> tryAction(this::removeAssignment));
        submitButton.addActionListener(e -> tryAction(this::submitAssignment));
        gradeButton.addActionListener(e -> tryAction(this::gradeSubmission));
        removeCourseButton.addActionListener(e -> tryAction(this::removeCourse));
        assignTeacherButton.addActionListener(e -> tryAction(this::assignTeacher));
        leaveCourseButton.addActionListener(e -> tryAction(this::leaveCourse));openMyFileButton.addActionListener(e -> openMyFile());
        removeUserButton.addActionListener(e -> tryAction(this::removeUser));
        usersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        usersTable.getSelectionModel().addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()){
                showUserDetails();
            }
        });
        logoutButton.addActionListener(e -> {
            new Login();
            dispose();
        });
        teacherList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && teacherList.getSelectedIndex() != -1) {
                peopleList.clearSelection();
            }
        });
        peopleList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && peopleList.getSelectedIndex() != -1) {
                teacherList.clearSelection();
            }
        });

        refresh();
        if(isAdmin){
            refreshUsers();
        }
        setVisible(true); // last, once the window is fully set up
    }

    private void styleTabs() {
        tabbedPane1.setFont(new Font("Arial", Font.BOLD, 14)); // font applies to all tabs

        for (int i = 0; i < tabbedPane1.getTabCount(); i++) {
            tabbedPane1.setBackgroundAt(i, LMSTheme.DARK_MAROON);
            tabbedPane1.setForegroundAt(i, LMSTheme.GOLD);
        }

        tabbedPane1.addChangeListener(e -> {
            for (int i = 0; i < tabbedPane1.getTabCount(); i++) {
                if (i == tabbedPane1.getSelectedIndex()) {
                    tabbedPane1.setBackgroundAt(i, LMSTheme.GOLD);
                    tabbedPane1.setForegroundAt(i, LMSTheme.MAROON);
                } else {
                    tabbedPane1.setBackgroundAt(i, LMSTheme.DARK_MAROON);
                    tabbedPane1.setForegroundAt(i, LMSTheme.GOLD);
                }
            }
        });
    }

    // Every course that exists, found through the users who belong to it
    private static List<Course> allCourses(){
        List<Course> courses = new ArrayList<>();
        for(User user : Main.getUsers()){
            for(Course course : user.getAssignedCourses()){
                if(!courses.contains(course)){
                    courses.add(course);
                }
            }
        }
        return courses;
    }

    private static Submission findSubmission(Student student, Assignment assignment){
        for(Submission submission : student.getSubmissions()){
            if(submission.getAssignment() == assignment){
                return submission;
            }
        }
        return null;
    }

    private static List<Student> studentsIn(Course course){
        List<Student> students = new ArrayList<>();
        for(User user : course.getUsers()){
            if(user instanceof Student student){
                students.add(student);
            }
        }
        return students;
    }

    // Admins see every course; teachers and students see the ones they're in
    private void loadCourses(){
        courseComboBox.removeAllItems();
        List<Course> courses = currentUser instanceof Admin ? allCourses() : currentUser.getAssignedCourses();
        for(Course course : courses){
            courseComboBox.addItem(course);
        }
    }

    private Course selectedCourse(){
        return (Course) courseComboBox.getSelectedItem();
    }

    private Assignment selectedAssignment(){
        Course course = selectedCourse();
        int index = assignmentList.getSelectedIndex();
        if(course == null || index < 0){
            return null;
        }
        return course.getAssignments().get(index);
    }

    private void refresh(){
        Course course = selectedCourse();

        DefaultListModel<String> assignments = new DefaultListModel<>();
        DefaultListModel<String> people = new DefaultListModel<>();
        DefaultListModel<String> teacher = new DefaultListModel<>();
        // Built fresh for each course, so a teacher from the previous course never stays on screen
        if(course != null){
            for(Assignment assignment : course.getAssignments()){
                assignments.addElement(assignment.getTitle());
            }
            for(User user : course.getUsers()){
                if(user instanceof Teacher){
                    teacher.addElement(user.getName() + " (" + user.getID() + ")");
                }
                if(user instanceof Student){
                    people.addElement(user.getName() + " (" + user.getID() + ")");
                }
            }
        }
        assignmentList.setModel(assignments);
        teacherList.setModel(teacher);
        peopleList.setModel(people);

        showDetails();
        refreshGrades();
    }

    private void showDetails(){
        Assignment assignment = selectedAssignment();
        if(assignment == null){
            detailsArea.setText(selectedCourse() == null ? "No courses yet." : "Select an assignment.");
            openMyFileButton.setEnabled(false); // nothing selected, so no file to open
            return;
        }
        String details = assignment.getTitle()
                + "\nDue: " + (assignment.getDueDate().isEmpty() ? "No due date" : assignment.getDueDate())
                + "\nMax score: " + assignment.getMaxScore()
                + "\n\n" + assignment.getInstructions();

        // Students also see where they stand on this assignment
        if(currentUser instanceof Student student){
            Submission submission = findSubmission(student, assignment);
            // Until it's graded, the student can replace their submission
            submitButton.setText(submission != null && !submission.isGraded() ? "Resubmit" : "Submit");
            if(submission == null){
                details += "\n\nStatus: Not submitted";
            }else if(!submission.isGraded()){
                details += "\n\nStatus: Submitted, waiting for a grade (you can still resubmit)";
                details += "\nSubmitted: " + submission.getSubmittedText() + (submission.isLate() ? " (late)" : "");
            }else{
                details += "\n\nStatus: Graded " + submission.getScore() + " / " + assignment.getMaxScore()
                        + "\nFeedback: " + submission.getFeedback();
            }
            // Show what the student actually handed in, so they can check it
            if(submission != null){
                String answer = submission.getAnswer();
                details += "\n\nYour answer:\n" + (answer == null || answer.isBlank() ? "(no typed answer)" : answer);
                details += "\n\nYour file: " + (submission.hasFile() ? submission.getFileName() : "(no file attached)");
            }
            // Open My File is only usable when there is a file to open
            boolean hasFile = submission != null && submission.hasFile();
            openMyFileButton.setEnabled(hasFile);
            openMyFileButton.setText(hasFile ? "Open My File" : "No File");
        }
        detailsArea.setText(details);
        detailsArea.setCaretPosition(0); // start at the top
    }

    // Teachers and admins see every student's grades; students see only their own
    private void refreshGrades(){
        DefaultTableModel model = new DefaultTableModel(new String[]{"Student", "Assignment", "Submitted", "Score", "Feedback"}, 0){
            @Override
            public boolean isCellEditable(int row, int column){
                return false;
            }
        };
        Course course = selectedCourse();
        if(course != null){
            List<Student> students = new ArrayList<>();
            if(currentUser instanceof Student student){
                students.add(student);
            }else{
                students = studentsIn(course);
            }
            for(Student student : students){
                for(Assignment assignment : course.getAssignments()){
                    Submission submission = findSubmission(student, assignment);
                    String score;
                    if(submission == null){
                        score = "Missing";
                    }else if(!submission.isGraded()){
                        score = "Not graded";
                    }else{
                        score = submission.getScore() + " / " + assignment.getMaxScore();
                    }
                    String submitted = "";
                    if(submission != null){
                        submitted = submission.getSubmittedText() + (submission.isLate() ? " (late)" : "");
                    }
                    String feedback = submission == null ? "" : submission.getFeedback();
                    model.addRow(new Object[]{student.getName(), assignment.getTitle(), submitted, score, feedback});
                }
            }
        }
        gradesTable.setModel(model);
    }

    private void sortUsers(){
        Course course = selectedCourse();
        course.getUsers().sort((u1, u2) -> {
            boolean u1IsTeacher = u1 instanceof Teacher;
            boolean u2IsTeacher = u2 instanceof Teacher;
            return Boolean.compare(u2IsTeacher, u1IsTeacher); // true comes before false
        });
    }

    // A button action that can fail with an LMSException
    private interface DashboardAction {
        void run() throws LMSException;
    }

    // Runs a button action; if it throws, its message is shown in one place,
    // the same way Login catches LogInException
    private void tryAction(DashboardAction action){
        try{
            action.run();
        }catch(LMSException ex){
            System.out.println(ex.getMessage());
        }
    }

    private void createCourse() throws LMSException {
        String courseID = JOptionPane.showInputDialog(this, "Course ID (e.g. CSIT222):");
        if(courseID == null){
            return; // cancelled
        }
        if(courseID.isBlank()){
            throw new LMSException.EmptyCourseFieldException();
        }
        courseID = courseID.trim();
        for(Course course : allCourses()){
            if(course.getCourseID().equalsIgnoreCase(courseID)){
                throw new LMSException.CourseIDAlreadyExistsException(courseID);
            }
        }
        String courseName = JOptionPane.showInputDialog(this, "Course name:");
        if(courseName == null){
            return; // cancelled
        }
        if(courseName.isBlank()){
            throw new LMSException.EmptyCourseFieldException();
        }
        Course course = new Course(courseID, courseName.trim());
        currentUser.assignCourse(course);
        Main.saveUsers();
        List<Course> courses = Main.getCourse();
        courses.add(course);
        Main.saveCourse();
        loadCourses();
        courseComboBox.setSelectedItem(course);
        JOptionPane.showMessageDialog(this, "Course created. Students can join it with the ID " + courseID + ".");
    }

    private void joinCourse() throws LMSException {
        String courseID = JOptionPane.showInputDialog(this, "Enter the course ID from your teacher:");
        if(courseID == null){
            return; // cancelled
        }
        if(courseID.isBlank()){
            throw new LMSException.EmptyCourseFieldException();
        }
        for(Course course : allCourses()){
            if(course.getCourseID().equalsIgnoreCase(courseID.trim())){
                if(currentUser.getAssignedCourses().contains(course)){
                    throw new LMSException.AlreadyInCourseException(course);
                }
                currentUser.assignCourse(course);
                Main.saveUsers();
                loadCourses();
                courseComboBox.setSelectedItem(course);
                return;
            }
        }
        throw new LMSException.SelectedNoCourseId(courseID.trim());
    }

    private void addAssignment() throws LMSException {
        Course course = selectedCourse();
        if(course == null){
            throw new LMSException.NoExistingCourseException();
        }
        // One form with every field; it checks the inputs itself
        AddAssignmentDialog dialog = new AddAssignmentDialog(this, course);
        dialog.setVisible(true); // waits here until the dialog closes, because it's modal
        if(dialog.isSaved()){
            Main.saveUsers();
            refresh();
            assignmentList.setSelectedIndex(course.getAssignments().size() - 1); // show the new one
            Assignment added = course.getAssignments().get(course.getAssignments().size() - 1);
            JOptionPane.showMessageDialog(this, "\"" + added.getTitle() + "\" was added to " + course + ".",
                    "Assignment Added", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void editAssignment() throws LMSException {
        Assignment assignment = selectedAssignment();
        if(assignment == null){
            throw new LMSException.NoSelectedAssignmentException();
        }
        int index = assignmentList.getSelectedIndex();
        // Same form as Add Assignment, filled in with the current details
        AddAssignmentDialog dialog = new AddAssignmentDialog(this, selectedCourse(), assignment);
        dialog.setVisible(true); // waits here until the dialog closes, because it's modal
        if(dialog.isSaved()){
            Main.saveUsers();
            refresh();
            assignmentList.setSelectedIndex(index); // keep showing the edited assignment
            JOptionPane.showMessageDialog(this, "\"" + assignment.getTitle() + "\" was updated.",
                    "Assignment Updated", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void removeAssignment() throws LMSException {
        Assignment assignment = selectedAssignment();
        if(assignment == null){
            throw new LMSException.NoSelectedAssignmentException();
        }
        Course course = selectedCourse();

        // Submissions are stored inside each Student, so find the ones for this assignment
        List<Submission> submissions = new ArrayList<>();
        for(Student student : studentsIn(course)){
            Submission submission = findSubmission(student, assignment);
            if(submission != null){
                submissions.add(submission);
            }
        }

        String message = "Remove \"" + assignment.getTitle() + "\"?";
        if(!submissions.isEmpty()){
            message += "\n" + submissions.size() + " submission(s) will be deleted too.";
        }
        message += "\nThis can't be undone.";
        int choice = JOptionPane.showConfirmDialog(this, message, "Remove Assignment",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if(choice != JOptionPane.YES_OPTION){
            return;
        }

        for(Submission submission : submissions){
            submission.getStudent().getSubmissions().remove(submission);
            if(submission.hasFile()){
                new File(submission.getFilePath()).delete(); // the uploaded copy isn't needed anymore
            }
        }
        course.getAssignments().remove(assignment);
        Main.saveUsers();
        refresh();
    }

    private void submitAssignment() throws LMSException {
        Assignment assignment = selectedAssignment();
        if(assignment == null || !(currentUser instanceof Student student)){
            throw new LMSException.NoSelectedAssignmentException();
        }
        Submission previous = findSubmission(student, assignment);
        if(previous != null && previous.isGraded()){
            throw new LMSException.AlreadyGradedException();
        }
        if(previous != null){
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "You already submitted this assignment.\nDo you want to replace your submission?",
                    "Resubmit",
                    JOptionPane.YES_NO_OPTION
            );
            if(choice != JOptionPane.YES_OPTION){
                return;
            }
        }
        // One form for the answer and file; when resubmitting it starts with the earlier answer and file
        SubmitDialog dialog = new SubmitDialog(this, student, assignment, previous);
        dialog.setVisible(true); // waits here until the dialog closes, because it's modal
        if(dialog.isSubmitted()){
            Main.saveUsers();
            showDetails();
            refreshGrades();
            // Confirms the submission went through, and names the file if one was attached
            Submission submission = findSubmission(student, assignment);
            String message = "Your " + (previous == null ? "submission" : "new submission")
                    + " for \"" + assignment.getTitle() + "\" was received.";
            if(submission != null && submission.hasFile()){
                message += "\nFile: " + submission.getFileName();
            }
            JOptionPane.showMessageDialog(this, message, previous == null ? "Submitted" : "Resubmitted",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void gradeSubmission() throws LMSException {
        Assignment assignment = selectedAssignment();
        if(assignment == null){
            throw new LMSException.NoSelectedAssignmentException();
        }
        // Submissions are stored inside each Student, so collect the ones for this assignment
        List<Submission> submissions = new ArrayList<>();
        for(Student student : studentsIn(selectedCourse())){
            Submission submission = findSubmission(student, assignment);
            if(submission != null){
                submissions.add(submission);
            }
        }
        //EmptySubmissionsException
        if(submissions.isEmpty()){
            throw new LMSException.EmptySubmissionsException();
        }
        // One form: pick the student, read the answer, enter score and feedback
        GradeDialog dialog = new GradeDialog(this, assignment, submissions);
        dialog.setVisible(true); // waits here until the dialog closes, because it's modal
        if(dialog.isGraded()){
            Main.saveUsers();
            refreshGrades();
            tabbedPane1.setSelectedIndex(1); // jump to the Grades tab to show the result
        }
    }

    // The student leaves the selected course; their submissions (and uploaded files) for it are deleted
    private void leaveCourse() throws LMSException {
        Course course = selectedCourse();
        if(course == null || !(currentUser instanceof Student student)){
            throw new LMSException.NoSelectedCourseException();
        }
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Leave " + course + "?\n"
                        + "Your submissions and grades for this course will be deleted.\n"
                        + "You can join again later with the course ID.",
                "Leave Course",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if(choice != JOptionPane.YES_OPTION){
            return;
        }
        // Delete this course's submissions, then remove the link on both sides
        student.getSubmissions().removeIf(submission -> {
            boolean inCourse = course.getAssignments().contains(submission.getAssignment());
            if(inCourse){
                deleteUpload(submission);
            }
            return inCourse;
        });
        student.getAssignedCourses().remove(course);
        course.getUsers().remove(student);
        Main.saveUsers();

        loadCourses();
        refresh();
        JOptionPane.showMessageDialog(this, "You left " + course + ".");
    }

    // The teacher removes the student selected in the People tab from the selected course.
    // The student's submissions (and uploaded files) for this course are deleted.
    private void removeStudent() throws LMSException {
        Course course = selectedCourse();
        if(course == null){
            throw new LMSException.NoSelectedCourseException();
        }
        int index = peopleList.getSelectedIndex();
        if(index < 0){
            throw new LMSException.NoSelectedStudentException();
        }
        // The People list shows the course's students in the same order as studentsIn(course)
        Student student = studentsIn(course).get(index);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Remove " + student.getName() + " (" + student.getID() + ") from " + course + "?\n"
                        + "Their submissions and grades for this course will be deleted.\n"
                        + "They can join again with the course ID.",
                "Remove Student",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if(choice != JOptionPane.YES_OPTION){
            return;
        }
        student.getSubmissions().removeIf(submission -> {
            boolean inCourse = course.getAssignments().contains(submission.getAssignment());
            if(inCourse){
                deleteUpload(submission);
            }
            return inCourse;
        });
        student.getAssignedCourses().remove(course);
        course.getUsers().remove(student);
        Main.saveUsers();

        refresh();
        JOptionPane.showMessageDialog(this, student.getName() + " was removed from " + course + ".");
    }

    // The student opens the file they attached to the selected assignment,
    // in the app Windows uses for that type (Word, a PDF viewer, ...) – same as the teacher's Open File
    private void openMyFile(){
        Assignment assignment = selectedAssignment();
        if(assignment == null || !(currentUser instanceof Student student)){
            return;
        }
        Submission submission = findSubmission(student, assignment);
        if(submission == null || !submission.hasFile()){
            return; // the button is disabled in this case anyway
        }
        File file = new File(submission.getFilePath());
        if(!file.isFile()){
            JOptionPane.showMessageDialog(this, "The file is missing from " + file.getPath() + ".",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if(!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)){
            JOptionPane.showMessageDialog(this, "Opening files isn't supported here. The file is at\n"
                    + file.getAbsolutePath(), "Open File", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try{
            Desktop.getDesktop().open(file);
        }catch(IOException ex){
            JOptionPane.showMessageDialog(this, "No app could open this file. It is at\n"
                    + file.getAbsolutePath(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- Admin ----------

    // The admin adds a teacher to the selected course, e.g. after its teacher was removed.
    // Like an admin adding an owner to a class team in MS Teams: the students, assignments
    // and grades all stay, and the new teacher sees the course next time they log in.
    private void assignTeacher() throws LMSException {
        Course course = selectedCourse();
        if(course == null){
            throw new LMSException.NoSelectedCourseException();
        }
        for(User user : course.getUsers()){
            if(user instanceof Teacher teacher){
                throw new LMSException.OnlyOneTeacherPerClassException();
            }
        }
        // Only teacher accounts that aren't in this course yet
        List<Teacher> teachers = new ArrayList<>();
        for(User user : Main.getUsers()){
            if(user instanceof Teacher teacher){
                teachers.add(teacher);
            }
        }
        if(teachers.isEmpty()){
            throw new LMSException.NoTeachersToAssignException();
        }
        Teacher chosen = (Teacher) JOptionPane.showInputDialog(
                this,
                "Choose a teacher for " + course + ":",
                "Assign Teacher",
                JOptionPane.PLAIN_MESSAGE,
                null,
                teachers.toArray(),   // shown as "ID - Name" (User.toString)
                teachers.get(0)
        );
        if(chosen == null){
            return; // cancelled
        }
        chosen.assignCourse(course); // links both sides: the teacher gets the course, the course lists the teacher
        sortUsers(); // Puts the teacher on top of the course list;
        Main.saveUsers();

        refresh();
        refreshUsers(); // the teacher's course count changed
        JOptionPane.showMessageDialog(this, chosen.getName() + " is now a teacher of " + course + ".");
    }

    // Fills the Users table with every account
    private void refreshUsers(){
        DefaultTableModel model = new DefaultTableModel(new String[]{"Type", "Name", "ID", "Courses"}, 0){
            @Override
            public boolean isCellEditable(int row, int column){
                return false; // the admin only looks; changes happen through the buttons
            }
        };
        shownUsers.clear();
        for(User user : Main.getUsers()){
            shownUsers.add(user);
            model.addRow(new Object[]{
                    user.getClass().getSimpleName(),
                    user.getName(),
                    user.getID(),
                    user.getAssignedCourses().size()
            });
        }
        usersTable.setModel(model);
        showUserDetails();
    }

    // Shows everything about the user picked in the Users table
    private void showUserDetails(){
        int row = usersTable.getSelectedRow();
        if(row < 0){
            userDetailsArea.setText("Select a user.");
            return;
        }
        User user = shownUsers.get(row);
        String details = user.getName()
                + "\nID: " + user.getID()
                + "\nType: " + user.getClass().getSimpleName()
                + "\n\nCourses:";
        if(user.getAssignedCourses().isEmpty()){
            details += "\n  (none)";
        }
        for(Course course : user.getAssignedCourses()){
            details += "\n- " + course;
        }
        // Students also show how many submissions they have
        if(user instanceof Student student){
            int graded = 0;
            for(Submission submission : student.getSubmissions()){
                if(submission.isGraded()){
                    graded++;
                }
            }
            details += "\n\nSubmissions: " + student.getSubmissions().size() + " (" + graded + " graded)";
        }
        userDetailsArea.setText(details);
        userDetailsArea.setCaretPosition(0); // start at the top
    }

    // Deletes a submission's uploaded file, if it has one
    private static void deleteUpload(Submission submission){
        if(submission.hasFile()){
            new File(submission.getFilePath()).delete();
        }
    }

    // Deletes the selected account and takes it out of every course it was in
    private void removeUser() throws LMSException {
        Course course = selectedCourse();
        if(course == null){
            throw new LMSException.NoExistingCourseException();
        }
        sortUsers();
        int index;
        if(currentUser instanceof Teacher) {
            index = peopleList.getSelectedIndex();
            if (index < 0) {
                throw new LMSException.NoSelectedStudentException();
            }
            index++;
        }else{
            index = peopleList.getSelectedIndex();
            if(index == 0){
                index++;
            }
            if(index < 0) {
                index = teacherList.getSelectedIndex();
                if(index < 0){
                    throw new LMSException.NoSelectedUserException();
                }
            }
        }
        User user = course.getUsers().get(index);
        if(user == currentUser){
            throw new LMSException.RemoveOwnAccountException();
        }
        // Warn about courses that will be left without a teacher, like MS Teams warns about ownerless teams
        String noTeacherWarning = "";
        if(user instanceof Teacher){
            for(Course c : user.getAssignedCourses()){
                int teachers = 0;
                for(User member : c.getUsers()){
                    if(member instanceof Teacher){
                        teachers++;
                    }
                }
                if(teachers == 1){ // this teacher is the only one
                    noTeacherWarning += "\n- " + c;
                }
            }
            if(!noTeacherWarning.isEmpty()){
                noTeacherWarning = "\n\nThese courses will have no teacher:" + noTeacherWarning
                        + "\nUse Assign Teacher afterwards to give them a new one.";
            }
        }
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Remove " + user.getClass().getSimpleName() + " " + user.getName() + " (" + user.getID() + ")?\n"
                        + "They will be taken out of " + user.getAssignedCourses().size() + " course(s).\n"
                        + "This can't be undone."
                        + noTeacherWarning,
                "Remove User",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if(choice != JOptionPane.YES_OPTION){
            return;
        }
        // Take them out of each course's people list, then delete the account
        for(Course c : user.getAssignedCourses()){
            c.getUsers().remove(user);
        }
        user.getAssignedCourses().remove(course);
        // A student's submissions go with the account, so their uploaded files aren't needed anymore
        if(user instanceof Student student){
            for(Submission submission : student.getSubmissions()){
                deleteUpload(submission);
            }
        }
        Main.saveUsers();

        loadCourses(); // a course disappears if its last member was removed
        refresh();
        refreshUsers();
        JOptionPane.showMessageDialog(this, user.getName() + " was removed.");
    }

    // Deletes the selected course for everyone in it, along with the students' work for it
    private void removeCourse() throws LMSException {
        Course course = selectedCourse();
        if(course == null){
            throw new LMSException.NoSelectedCourseException();
        }
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Remove course " + course + "?\n"
                        + course.getUsers().size() + " people will be taken out of it, and its "
                        + course.getAssignments().size() + " assignment(s) and their submissions will be deleted.\n"
                        + "This can't be undone.",
                "Remove Course",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if(choice != JOptionPane.YES_OPTION){
            return;
        }
        for(User user : course.getUsers()){
            user.getAssignedCourses().remove(course);
            // A student's submissions point to this course's assignments, so delete those too
            if(user instanceof Student student){
                student.getSubmissions().removeIf(submission -> {
                    boolean inCourse = course.getAssignments().contains(submission.getAssignment());
                    if(inCourse){
                        deleteUpload(submission);
                    }
                    return inCourse;
                });
            }
        }
        course.getUsers().clear();
        Main.getCourse().removeIf(saved -> saved.getCourseID().equalsIgnoreCase(course.getCourseID()));
        Main.saveUsers();
        Main.saveCourse();

        loadCourses();
        refresh();
        refreshUsers(); // everyone's course count changed
        JOptionPane.showMessageDialog(this, "Course " + course.getCourseID() + " was removed.");
    }
}
