import javax.swing.*;

// General LMS exception from the class diagram (thrown by Assignment, Submission and the dashboard).
// Login errors have their own LogInException.
public class LMSException extends Exception {
    public LMSException(String message) {
        super(message);
        Main.showError("A", getMessage());
    }
    //Empty fields for both course and name.
    public static class EmptyCourseFieldException extends LMSException {
        public EmptyCourseFieldException() { super("Please enter the course ID.");
        }
    }
    //No course/s created.
    public static class NoExistingCourseException extends LMSException {
        public NoExistingCourseException() { super("Please create a course first.");
        }
    }
    //No Course with such ID. Check list of courses
    public static class SelectedNoCourseId extends LMSException {
        public SelectedNoCourseId(String courseID) {
            super("No course has the ID " + courseID + ".");
        }
    }
    //Enrolling for a course the user is already a part of. Check list of courses
    public static class AlreadyInCourseException extends LMSException {
        public AlreadyInCourseException(Course course) {
            super("You are already in course " + course + ".");
        }
    }
    //Course already exists. Check list of courses
    public static class CourseIDAlreadyExistsException extends LMSException {
        public CourseIDAlreadyExistsException(String id) {
            super("Course with ID " + id + " already exists.");
        }
    }
    //Already submitted assignment. Check submission
    public static class AssignmentAlreadySubmittedException extends LMSException {
        public AssignmentAlreadySubmittedException() {
            super("You already submitted this assignment.");
        }
    }
    //No selected assignment. Check list of assignments
    public static class NoSelectedAssignmentException extends LMSException {
        public NoSelectedAssignmentException() {
            super("Select an assignment first.");
        }
    }
    // No student or assignment in a submission
    public static class SubNoStudentAssignmentException extends LMSException {
        public SubNoStudentAssignmentException() {
            super("A submission needs an student or an assignment.");
        }
    }
    // No answer in submission
    public static class SubNoAnswerException extends LMSException {
        public SubNoAnswerException() {
            super("A submission needs an answer or a file.");
        }
    }
    // Invalid value for the score
    public static class ScoreOutOfBoundsException extends LMSException {
        public ScoreOutOfBoundsException(double value) { super("Score must be between 0 and " + value + " .");
        }
    }
    // File size is larger than 10MB
    public static class FileTooLargeException extends LMSException { public FileTooLargeException() { super("The file is too big. The limit is 10 MB.");
        }
    }
    public static class FileNoLongerExistsException extends LMSException { public FileNoLongerExistsException() {
        super("The chosen file no longer exists.");
        }
    }

    // The submission areas are empty.
    public static class EmptySubmissionAreaException extends LMSException {
        public EmptySubmissionAreaException() { super("Type an answer, attach a file, or both.");
        }
    }
    // There are no submissions.
    public static class EmptySubmissionsException extends LMSException {
        public EmptySubmissionsException() { super("No one has submitted this assignment yet.");
        }
    }
    public static class EditedMaxScoreTooLowException extends LMSException {
        public EditedMaxScoreTooLowException(double grade) { super("New max score is lower than the highest grade ("+
                grade + ").");
        }
    }
    public static class EmptyTitleException extends LMSException {
        public EmptyTitleException() { super("Please enter a title.");
        }
    }
    public static class PastDueDateException extends LMSException {
        public PastDueDateException(JComponent component) { super("The due date cannot be in the past.");
        }
    }
    // Resubmitting work the teacher already graded
    public static class AlreadyGradedException extends LMSException {
        public AlreadyGradedException() { super("This assignment is already graded, so it can't be resubmitted.");
        }
    }
    // Admin: no teacher account is left to add to the selected course
    public static class NoTeachersToAssignException extends LMSException {
        public NoTeachersToAssignException() { super("There are no other teachers to assign. Create a teacher account first.");
        }
    }
    // Teacher: There can only be one teacher in a class
    public static class OnlyOneTeacherPerClassException extends LMSException{
        public OnlyOneTeacherPerClassException(){ super("There can only be one teacher per class.");
        }
    }
    // Teacher: nothing selected in the People list
    public static class NoSelectedStudentException extends LMSException {
        public NoSelectedStudentException() { super("Select a student in the People tab first.");
        }
    }
    // Nothing selected in the course list
    public static class NoSelectedCourseException extends LMSException {
        public NoSelectedCourseException() { super("Select a course first.");
        }
    }
    // Admin: nothing selected in the Users table
    public static class NoSelectedUserException extends LMSException {
        public NoSelectedUserException() { super("Select a user first.");
        }
    }
    // Admin: trying to remove the account that is logged in
    public static class RemoveOwnAccountException extends LMSException {
        public RemoveOwnAccountException() { super("You can't remove your own account while logged in.");
        }
    }
}
