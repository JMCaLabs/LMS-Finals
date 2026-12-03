import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

// One window for submitting an assignment: a typed answer, an uploaded file, or both.
// It stays open when something is wrong, so the student doesn't lose what they typed.
public class SubmitDialog extends JDialog {
    private JPanel contentPane;
    private JButton buttonOK;
    private JButton buttonCancel;
    private JTextArea answerArea;
    private JButton chooseFileButton;
    private JLabel fileLabel;

    private final Student student;
    private final Assignment assignment;
    private final Submission previous; // the earlier submission when resubmitting, otherwise null
    private boolean submitted = false;
    private File chosenFile; // null until the student picks a new file

    // previous is null for a first submission; when resubmitting it is the earlier submission,
    // so the window starts with its answer and keeps its file unless a new one is chosen
    public SubmitDialog(Frame owner, Student student, Assignment assignment, Submission previous) throws LMSException{
        super(owner, (previous == null ? "Submit: " : "Resubmit: ") + assignment.getTitle(), true);
        this.student = student;
        this.assignment = assignment;
        this.previous = previous;
        setContentPane(contentPane);

        answerArea.setRows(6);
        answerArea.setLineWrap(true);
        answerArea.setWrapStyleWord(true);
        if (previous != null) {
            answerArea.setText(previous.getAnswer());
            if (previous.hasFile()) {
                fileLabel.setText(previous.getFileName() + " (submitted before; choose a file to replace it)");
                chooseFileButton.setText("Change File…");
            }
            buttonOK.setText("Resubmit");
        }
        // chooseFile() throws FileTooLargeException; the file isn't attached and the window stays open
        // (the exception already showed its message)
        chooseFileButton.addActionListener(e -> {
            try {
                chooseFile();
            } catch (LMSException ex) {
                System.out.println(ex.getMessage());
            }
        });

        // No default button: Enter adds a new line in the answer instead of submitting
        buttonOK.addActionListener(e -> onOK());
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

    // True only if OK was pressed and the submission was added to the student
    public boolean isSubmitted() {
        return submitted;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // Opens a file picker; the size is checked right away so the student knows before pressing OK
    private void chooseFile() throws LMSException{
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a file to submit");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return; // cancelled; keep the earlier choice
        }
        File file = chooser.getSelectedFile();
        //FileTooLargeException
        if (file.length() > Main.MAX_UPLOAD_BYTES) {
            throw new LMSException.FileTooLargeException();
        }
        chosenFile = file;
        fileLabel.setText(file.getName() + " (" + Math.max(1, file.length() / 1024) + " KB)");
        chooseFileButton.setText("Change File…");
    }

    private void onOK() {
        String answer = answerArea.getText().trim();
        //EmptySubmissionAreaException
        /*if (answer.isEmpty() && chosenFile == null) {
            showError("Type an answer, attach a file, or both.");
            answerArea.requestFocusInWindow();
            return;
        }*/
        // When resubmitting without choosing a new file, the earlier file is kept
        boolean keepOldFile = chosenFile == null && previous != null && previous.hasFile();
        String fileName = keepOldFile ? previous.getFileName() : null;
        String filePath = keepOldFile ? previous.getFilePath() : null;
        String newCopy = null; // the file copied into data/uploads for this submission, if any
        try {
            if (answer.isEmpty() && chosenFile == null && !keepOldFile) {
                throw new LMSException.EmptySubmissionAreaException();
            }
            if (chosenFile != null) {
                newCopy = Main.storeUpload(chosenFile, student.getID());
                filePath = newCopy;
                fileName = chosenFile.getName();
            }
            Submission submission = new Submission(student, assignment, answer, fileName, filePath);
            if (previous != null) {
                student.getSubmissions().remove(previous); // the new submission replaces the old one
                if (newCopy != null && previous.hasFile()) {
                    new File(previous.getFilePath()).delete(); // the old file was replaced
                }
            }
            student.getSubmissions().add(submission);
        } catch (LMSException ex) {
            if (newCopy != null) {
                new File(newCopy).delete(); // don't keep a copy for a submission that failed
            }
            System.out.println(ex.getMessage());
            return; // stay open: nothing was submitted, so don't report it as received
        }
        submitted = true;
        dispose();
    }

    private void onCancel() {
        dispose();
    }
}
