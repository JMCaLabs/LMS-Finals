import javax.swing.*;
import java.awt.event.*;
import java.util.List;

public class Login extends JFrame{
    private JPanel loginPanel;
    private JTextField IDTextField;
    private JPasswordField passwordPasswordField;
    private JButton loginButton;
    private JButton createNewAccountButton;
    private JButton showButton;
    private JLabel IDLabel;
    private JLabel PasswordLabel;
    private JPanel innerPanel;
    private char defaultEchoChar; // set in the constructor, once the form's fields exist
    User currentUser = null;

    private void logInUser(){
        List<User> users = Main.getUsers();
        String enteredID = IDTextField.getText().trim();
        String enteredPassword = new String(passwordPasswordField.getPassword());
        currentUser = null; // forget any earlier attempt, or a wrong ID could log in as the last user
        try{
            if(enteredID.isEmpty() || enteredPassword.isEmpty()){
                throw new LogInException.EmptyFieldsException();
            }
            for(User user : users){
                if(enteredID.equals(user.getID())){
                    if(enteredPassword.equals(user.getPassword())){
                        currentUser = user;
                    }else{
                        throw new LogInException.CredentialsMismatchException();
                    }
                }
            }
            if(currentUser == null){
                throw new LogInException.UserDNEException();
            }
            JOptionPane.showMessageDialog(
                    null,
                    "Welcome " + currentUser.getID() + " " + currentUser.getClass().getName() + " " + currentUser.getName()
            );
            // One shared dashboard; it shows the right buttons for the account type
            new User_Dashboard(currentUser);
            dispose();
        }catch(LogInException e){
            System.out.println(e.getMessage());
        }
    }

    private void showPassword(JPasswordField passwordField){
        if(passwordField.getEchoChar() == 0){
            passwordField.setEchoChar(defaultEchoChar);
        }else{
            passwordField.setEchoChar((char) 0);
        }
    }

    public Login(){
        defaultEchoChar = passwordPasswordField.getEchoChar();
        setContentPane(loginPanel);
        setTitle("Login");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        loginPanel.setBackground(LMSTheme.GOLD);
        innerPanel.setBackground(LMSTheme.MAROON);

        //change text style
        IDLabel.setForeground(LMSTheme.WHITE);
        PasswordLabel.setForeground(LMSTheme.WHITE);
        createNewAccountButton.setForeground(LMSTheme.GOLD);

        IDTextField.putClientProperty( "FlatLaf.style", "arc: 100" );
        //IDTextField.putClientProperty("JTextField.leadingIcon", new FlatSVGIcon("icons/user.svg"));
        IDTextField.putClientProperty("FlatLaf.style", "arc: 100; margin: 6,10,6,10");

        passwordPasswordField.putClientProperty("JTextField.placeholderText", "Password");
        passwordPasswordField.putClientProperty("JPasswordField.showRevealButton", true);
        passwordPasswordField.putClientProperty("FlatLaf.style", "arc: 100; margin: 6,10,6,10");


        //change color style
        LMSTheme.styleGoldButton(loginButton);
        loginButton.putClientProperty("FlatLaf.style",
                "arc: 100; margin: 8,16,8,16");

        createNewAccountButton.putClientProperty("JButton.buttonType", "borderless");
        IDTextField.putClientProperty("JTextField.placeholderText", "##-####-###");

        getRootPane().setDefaultButton(loginButton); // Enter key logs in

        loginButton.addActionListener(e -> logInUser());
        showButton.addActionListener(e -> showPassword(passwordPasswordField));
        createNewAccountButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new createNewUser();
                dispose();
            }
        });
        setVisible(true); // last, once the window is fully set up
    }
}
