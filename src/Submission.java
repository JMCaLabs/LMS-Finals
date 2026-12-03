import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public class Submission implements Serializable {
    private final Student student;
    private final Assignment assignment;
    private String answer;
    private double score;
    private String feedback = "";
    private boolean graded;
    // The uploaded file, if any: its original name (e.g. "essay.pdf") and where the copy is kept
    private final String fileName;
    private final String filePath;
    // When the student pressed OK on the Submit dialog
    private final LocalDateTime submittedAt;

    private static final DateTimeFormatter SUBMITTED_FORMAT = DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter DUE_DATE_FORMAT = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);

    public Submission(Student student, Assignment assignment, String answer) throws LMSException {
        this(student, assignment, answer, null, null);
    }

    public Submission(Student student, Assignment assignment, String answer,
                      String fileName, String filePath) throws LMSException {
        if (student == null || assignment == null) {
            throw new LMSException.SubNoStudentAssignmentException();
        }
        boolean noAnswer = answer == null || answer.isBlank();
        if (noAnswer && filePath == null) {
            throw new LMSException.SubNoAnswerException();
        }
        this.student = student;
        this.assignment = assignment;
        this.answer = answer == null ? "" : answer.trim();
        this.fileName = fileName;
        this.filePath = filePath;
        this.submittedAt = LocalDateTime.now();
    }
    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }
    // e.g. "Nov 28, 2026 9:15 PM"
    public String getSubmittedText() {
        return submittedAt.format(SUBMITTED_FORMAT);
    }
    // Late means submitted on a day after the due date (the due date itself still counts as on time)
    public boolean isLate() {
        if (assignment.getDueDate().isEmpty()) {
            return false;
        }
        try {
            LocalDate due = LocalDate.parse(assignment.getDueDate(), DUE_DATE_FORMAT);
            return submittedAt.toLocalDate().isAfter(due);
        } catch (DateTimeParseException ex) {
            return false; // an old typed date we can't read
        }
    }
    public boolean hasFile() {
        return filePath != null;
    }
    public String getFileName() {
        return fileName;
    }
    public String getFilePath() {
        return filePath;
    }
    public Student getStudent() {
        return student;
    }
    public double getScore() {
        return score;
    }
    public Assignment getAssignment() {
        return assignment;
    }
    public String getAnswer() {
        return answer;
    }
    public String getFeedback() {
        return feedback;
    }
    public boolean isGraded() {
        return graded;
    }
    public void grade(double score, String feedback) throws LMSException {
        if (score < 0 || score > assignment.getMaxScore()) {
            throw new LMSException.ScoreOutOfBoundsException(assignment.getMaxScore());
        }
        this.score = score;
        this.feedback = feedback == null ? "" : feedback.trim();
        this.graded = true;
    }

}
