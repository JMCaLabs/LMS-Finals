# LMS-Finals
LMS GUI F2

MEMBERS:
CALABROSO, JAUSH MAR D.
GEROGALIN, JOVITO V.
GOTINGCO, RYAN REY A.
MALINAO, JEKAIAH LI HOWARD R.

11/13/2026 PRESENT:
CALABROSO, JAUSH MAR D.
GEROGALIN, JOVITO V.
GOTINGCO, RYAN REY A.
MALINAO, JEKAIAH LI HOWARD R.

11/20/2026 PRESENT:
CALABROSO, JAUSH MAR D.
GEROGALIN, JOVITO V.
GOTINGCO, RYAN REY A.
MALINAO, JEKAIAH LI HOWARD R.

11/20/2026 PROGRESS DETAILS:
Implemented createnewUser and LoginException, made Progress to the Login UI.

11/27/2026 PROGRESS DETAILS:
Implemented the creational design pattern:
Factory: When a user is created, depending on the radio button being selected at the current time, it creates a new Student or new Teacher and adds it to a list. This can be found in the createNewUser class and form.
Implemented the structural design patterns:
Facade: The implementation of getUsers(), getCourse(), and saveListData() allows other classes to access these without handling the saving and loading of the files itself.

12/11/2026 CHANGES:
Changed the implementation of the login password checking, the data file will not be compatible with the changes in the class, there will be a need to create new users.

# LMS Class Diagram

The diagrams below are based on the Java files in `src/`.

## Core LMS Classes

```mermaid
classDiagram
    class User {
        <<abstract>>
        -String ID
        -String name
        -String password
        -List~Course~ assignedCourses
        +User(String ID, String name, String password)
        +getID() String
        +getName() String
        +getPassword() String
        +getAssignedCourses() List~Course~
        +assignCourse(Course course) void
        +toString() String
    }
    class Student {
        ~List~Submission~ submissions
        +Student(String ID, String name, String password)
        +getSubmissions() List~Submission~
    }
    class Teacher {
        +Teacher(String ID, String name, String password)
    }
    class Admin {
        +Admin(String ID, String name, String password)
    }
    class Course {
        -String courseID
        -String courseName
        -List~User~ users
        -List~Assignment~ assignments
        +Course(String courseID, String courseName)
        +getCourseID() String
        +getCourseName() String
        +getUsers() List~User~
        +getAssignments() List~Assignment~
        +createAssignment(String, String, String, double) void
        +toString() String
    }
    class Assignment {
        -String title
        -String instructions
        -String dueDate
        -double maxScore
        +Assignment(String, String, String, double)
        +setMaxScore(double) void
        +getTitle() String
        +setTitle(String) void
        +getInstructions() String
        +setInstructions(String) void
        +getDueDate() String
        +setDueDate(String) void
        +getMaxScore() double
    }
    class Submission {
        -Student student
        -Assignment assignment
        -String answer
        -double score
        -String feedback
        -boolean graded
        -String fileName
        -String filePath
        -LocalDateTime submittedAt
        +Submission(Student, Assignment, String)
        +Submission(Student, Assignment, String, String, String)
        +getSubmittedAt() LocalDateTime
        +getSubmittedText() String
        +isLate() boolean
        +hasFile() boolean
        +getFileName() String
        +getFilePath() String
        +getStudent() Student
        +getScore() double
        +getAssignment() Assignment
        +getAnswer() String
        +getFeedback() String
        +isGraded() boolean
        +grade(double, String) void
    }

    User <|-- Student
    User <|-- Teacher
    User <|-- Admin
    User "0..*" -- "0..*" Course : assignedCourses / users
    Course "1" *-- "0..*" Assignment : assignments
    Student "1" *-- "0..*" Submission : submissions
    Submission "0..*" --> "1" Assignment : assignment
    Course "0..*" *-- "1" Teacher : assignedCourses / Teacher
    Course "0..*" *-- "1" Student : assignedCourses / Student
    Course "0..*" *-- "0..*" Admin : assignedCourses / Admin
