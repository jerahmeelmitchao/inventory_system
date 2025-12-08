package inventorysystem.controllers;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.util.Duration;
import javafx.scene.control.Alert;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import inventorysystem.utils.DatabaseConnection;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;

public class SignUpController {

    @FXML
    private TextField signUpFirstName;
    @FXML
    private TextField signUpLastName;
    @FXML
    private TextField signUpUsername;
    @FXML
    private PasswordField signUpPassword;
    @FXML
    private PasswordField signUpConfirmPassword;

    // ============================
    // SIGN UP BUTTON CLICK
    // ============================
    @FXML
    private void handleSignUp() {
        String first = signUpFirstName.getText().trim();
        String last = signUpLastName.getText().trim();
        String user = signUpUsername.getText().trim();
        String pass = signUpPassword.getText().trim();
        String confirm = signUpConfirmPassword.getText().trim();

        // VALIDATION
        if (first.isEmpty() || last.isEmpty() || user.isEmpty()
                || pass.isEmpty() || confirm.isEmpty()) {

            alert("Missing Fields", "Please fill out all fields.", Alert.AlertType.WARNING);
            return;
        }

        if (!pass.equals(confirm)) {
            alert("Password Mismatch", "Passwords do not match.", Alert.AlertType.ERROR);
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {

            // CHECK IF USERNAME EXISTS
            String check = "SELECT username FROM users WHERE username = ?";
            PreparedStatement checkPs = conn.prepareStatement(check);
            checkPs.setString(1, user);
            ResultSet rs = checkPs.executeQuery();

            if (rs.next()) {
                alert("Username Exists", "That username is already taken.", Alert.AlertType.ERROR);
                return;
            }

            // INSERT USER
            String sql
                    = "INSERT INTO users (username, password, firstName, lastName, created_at) "
                    + "VALUES (?, ?, ?, ?, NOW())";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, user);
            ps.setString(2, pass); // TODO: replace with BCrypt.hashpw(pass) if adding hashing
            ps.setString(3, first);
            ps.setString(4, last);

            ps.executeUpdate();

            alert("Success", "Account created successfully!", Alert.AlertType.INFORMATION);

            // SWITCH BACK TO LOGIN
            switchToLogin(null);

        } catch (Exception e) {
            e.printStackTrace();
            alert("Database Error", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    // ============================
    // SWITCH TO LOGIN PAGE
    // ============================
    @FXML
    private void switchToLogin(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/inventorysystem/views/login.fxml"));
            Parent nextRoot = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            StackPane wrapper = new StackPane(nextRoot);
            Scene newScene = new Scene(wrapper, 800, 500);
            newScene.getStylesheets().add(getClass().getResource("/inventorysystem/assets/styles.css").toExternalForm());

            Parent currentRoot = ((Node) event.getSource()).getScene().getRoot();

            // FADE OUT
            FadeTransition fadeOut = new FadeTransition(Duration.millis(250), currentRoot);
            fadeOut.setFromValue(1);
            fadeOut.setToValue(0);

            // FADE IN
            FadeTransition fadeIn = new FadeTransition(Duration.millis(250), nextRoot);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);

            fadeOut.setOnFinished(e -> {
                stage.setScene(newScene);
                stage.centerOnScreen();
                fadeIn.play();
            });

            fadeOut.play();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ============================
    // Fade Animation
    // ============================
    private void applyFade(Parent root) {
        FadeTransition ft = new FadeTransition(Duration.millis(300), root);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    // ============================
    // Alert helper
    // ============================
    private void alert(String title, String msg, Alert.AlertType type) {
        Alert a = new Alert(type);
        a.setHeaderText(title);
        a.setContentText(msg);
        a.show();
    }
}
