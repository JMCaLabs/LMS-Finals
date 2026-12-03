import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.Locale;

// One window for all the assignment details, used both to add a new assignment
// and to edit an existing one. It stays open when something is wrong,
// so the teacher doesn't retype everything.
public class AddAssignmentDialog extends JDialog {
    private JPanel contentPane;
    private JButton buttonOK;
    private JButton buttonCancel;
    private JTextField titleField;
    private JTextField maxScoreField;
    private JTextArea instructionsArea;
    private JComboBox<String> monthComboBox;
    private JComboBox<Integer> dayComboBox;
    private JComboBox<Integer> yearComboBox;
    private JCheckBox noDueDateCheckBox;

    private final Course course;
    private final Assignment editing; // null when adding a new assignment
    private LocalDate originalDueDate; // the date it had before editing, if any
    private boolean saved = false;

    // Add mode: empty fields
    public AddAssignmentDialog(Frame owner, Course course) {
        this(owner, course, null);
    }

    // Edit mode: the fields start with the assignment's current details
    public AddAssignmentDialog(Frame owner, Course course, Assignment editing) {
        super(owner, editing == null ? "Add Assignment to " + course : "Edit Assignment: " + editing.getTitle(), true);
        this.course = course;
        this.editing = editing;
        setContentPane(contentPane);
        getRootPane().setDefaultButton(buttonOK);

        instructionsArea.setLineWrap(true);
        instructionsArea.setWrapStyleWord(true);
        setUpDueDate();
        maxScoreField.putClientProperty("JTextField.placeholderText", "e.g. 100");
        if (editing != null) {
            fillFromAssignment();
        }

        // onOK() throws EmptyTitleException / PastDueDateException; the window stays open
        // so the teacher can fix it (the exception already showed its message)
        buttonOK.addActionListener(e -> {
            try {
                onOK();
            } catch (LMSException ex) {
                System.out.println(ex.getMessage());
            }
        });
        buttonCancel.addActionListener(e -> onCancel());

        // call onCancel() when cross is clicked
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                onCancel();
            }
        });

        // call onCancel() on ESCAPE
        contentPane.registerKeyboardAction(e -> onCancel(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);

        pack();
        setLocationRelativeTo(owner);
    }

    // Saved the same way it used to be typed, e.g. "Dec 1, 2026"
    private static final DateTimeFormatter DUE_DATE_FORMAT = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);

    // Fills the month, day and year lists and starts them on one week from today
    private void setUpDueDate() {
        for (Month month : Month.values()) {
            monthComboBox.addItem(month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
        }
        LocalDate start = LocalDate.now();
        for (int year = start.getYear(); year <= start.getYear() + 2; year++) {
            yearComboBox.addItem(year);
        }

        monthComboBox.setSelectedIndex(start.getMonthValue() - 1);
        yearComboBox.setSelectedItem(start.getYear());
        updateDays();
        dayComboBox.setSelectedItem(start.getDayOfMonth());

        // A different month or year can have a different number of days (Feb has 28 or 29)
        monthComboBox.addActionListener(e -> updateDays());
        yearComboBox.addActionListener(e -> updateDays());

        // Ticking "No due date" greys out the three boxes
        noDueDateCheckBox.addActionListener(e -> {
            boolean useDate = !noDueDateCheckBox.isSelected();
            monthComboBox.setEnabled(useDate);
            dayComboBox.setEnabled(useDate);
            yearComboBox.setEnabled(useDate);
        });
    }

    // Rebuilds the day list for the chosen month and year, keeping the chosen day if it still fits
    private void updateDays() {
        Integer chosenDay = (Integer) dayComboBox.getSelectedItem();
        YearMonth yearMonth = YearMonth.of((Integer) yearComboBox.getSelectedItem(), monthComboBox.getSelectedIndex() + 1);
        int lastDay = yearMonth.lengthOfMonth();

        dayComboBox.removeAllItems();
        for (int day = 1; day <= lastDay; day++) {
            dayComboBox.addItem(day);
        }
        dayComboBox.setSelectedItem(chosenDay == null ? 1 : Math.min(chosenDay, lastDay));
    }

    private LocalDate selectedDueDate() {
        return LocalDate.of((Integer) yearComboBox.getSelectedItem(),
                monthComboBox.getSelectedIndex() + 1,
                (Integer) dayComboBox.getSelectedItem());
    }

    // Edit mode: puts the assignment's current details into the fields
    private void fillFromAssignment() {
        buttonOK.setText("Save");
        titleField.setText(editing.getTitle());
        instructionsArea.setText(editing.getInstructions());
        maxScoreField.setText(formatScore(editing.getMaxScore()));

        if (editing.getDueDate().isEmpty()) {
            noDueDateCheckBox.doClick(); // ticks it and greys out the boxes
            return;
        }
        try {
            originalDueDate = LocalDate.parse(editing.getDueDate(), DUE_DATE_FORMAT);
        } catch (DateTimeParseException ex) {
            return; // an old typed date that isn't in "Dec 1, 2026" form; the boxes keep today's date
        }
        // An older due date can be from a year that isn't in the list yet
        if (originalDueDate.getYear() < yearComboBox.getItemAt(0)) {
            yearComboBox.insertItemAt(originalDueDate.getYear(), 0);
        }
        monthComboBox.setSelectedIndex(originalDueDate.getMonthValue() - 1);
        yearComboBox.setSelectedItem(originalDueDate.getYear());
        dayComboBox.setSelectedItem(originalDueDate.getDayOfMonth());
    }

    // 100.0 shows as "100", 92.5 stays "92.5"
    private static String formatScore(double score) {
        return score == Math.floor(score) ? String.valueOf((long) score) : String.valueOf(score);
    }

    // The highest grade already given for this assignment, so the max score can't drop below it
    private double highestGrade() {
        double highest = 0;
        for (User user : course.getUsers()) {
            if (user instanceof Student student) {
                for (Submission submission : student.getSubmissions()) {
                    if (submission.getAssignment() == editing && submission.isGraded()) {
                        highest = Math.max(highest, submission.getScore());
                    }
                }
            }
        }
        return highest;
    }

    // True only if OK was pressed and the assignment was added or changed
    public boolean isSaved() {
        return saved;
    }

    private void showError(String message, JComponent field) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
        field.requestFocusInWindow();
    }

    private void onOK() throws LMSException{
        String title = titleField.getText().trim();
        String instructions = instructionsArea.getText().trim();
        String dueDate = "";
        String maxScoreText = maxScoreField.getText().trim();

        //EmptyTitleException
        if (title.isEmpty()) {
            throw new LMSException.EmptyTitleException();
        }
        if (!noDueDateCheckBox.isSelected()) {
            LocalDate due = selectedDueDate();
            //PastDueDateException
            // A past date is only allowed if it's the date the assignment already had
            if (due.isBefore(LocalDate.now()) && !due.equals(originalDueDate)) {
                throw new LMSException.PastDueDateException(dayComboBox);
            }
            dueDate = due.format(DUE_DATE_FORMAT);
        }
        double maxScore;
        try {
            maxScore = Double.parseDouble(maxScoreText);
        } catch (NumberFormatException ex) {
            showError("Max score must be a number, e.g. 100.", maxScoreField);
            return;
        }
        try {
            if (editing == null) {
                course.createAssignment(title, instructions, dueDate, maxScore);
            } else {
                //EditedMaxScoreTooLowException
                if (maxScore < highestGrade()) {
                    throw new LMSException.EditedMaxScoreTooLowException(highestGrade());
                }
                editing.setMaxScore(maxScore); // checked first, since it's the one that can fail
                editing.setTitle(title);
                editing.setInstructions(instructions);
                editing.setDueDate(dueDate);
            }
        } catch (LMSException ex) {
            System.out.println(ex.getMessage());
            return; // stay open: nothing was saved, so the teacher keeps what they typed
        }
        saved = true;
        dispose();
    }

    private void onCancel() {
        dispose();
    }
}
