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

public class LoginController {

    @FXML
    private TextField loginUsername;
    @FXML
    private PasswordField loginPassword;

    // ============================
    // LOGIN BUTTON CLICK
    // ============================
    @FXML
    private void login() {
        String user = loginUsername.getText().trim();
        String pass = loginPassword.getText().trim();

        if (user.isEmpty() || pass.isEmpty()) {
            alert("Missing Fields", "Please enter both username and password.", Alert.AlertType.WARNING);
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {

            String sql = "SELECT * FROM users WHERE username = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, user);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                alert("Login Failed", "Username does not exist.", Alert.AlertType.ERROR);
                return;
            }

            String storedPass = rs.getString("password");

            // If hashing is added: use BCrypt.checkpw(pass, storedPass)
            if (!storedPass.equals(pass)) {
                alert("Login Failed", "Incorrect password.", Alert.AlertType.ERROR);
                return;
            }

            goToDashboard();

        } catch (Exception e) {
            e.printStackTrace();
            alert("Database Error", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    // ============================
    // SWITCH TO SIGN UP
    // ============================
    @FXML
    private void switchToSignUp(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/inventorysystem/views/signup.fxml"));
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
    // SWITCH LOGIC + ANIMATION
    // ============================
    private void switchScene(javafx.scene.input.MouseEvent evt, String fxmlPath) {
        try {
            Parent next = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) ((Node) evt.getSource()).getScene().getWindow();
            Scene scene = new Scene(new javafx.scene.layout.StackPane(next), 800, 500);

            scene.getStylesheets().add(getClass().getResource("/inventorysystem/assets/styles.css").toExternalForm());
            applyFade(next);

            stage.setScene(scene);
            stage.centerOnScreen();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void goToDashboard() throws Exception {
        Parent next = FXMLLoader.load(getClass().getResource("/inventorysystem/views/dashboard.fxml"));
        Stage stage = (Stage) loginUsername.getScene().getWindow();
        Scene scene = new Scene(next, 1100, 650);

        scene.getStylesheets().add(getClass().getResource("/inventorysystem/assets/styles.css").toExternalForm());
        applyFade(next);

        stage.setScene(scene);
        stage.centerOnScreen();
    }

    // ============================
    // HELPER: Fade Transition
    // ============================
    private void applyFade(Parent root) {
        FadeTransition ft = new FadeTransition(Duration.millis(300), root);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    // ============================
    // HELPER: Alert box
    // ============================
    private void alert(String title, String msg, Alert.AlertType type) {
        Alert a = new Alert(type);
        a.setHeaderText(title);
        a.setContentText(msg);
        a.show();
    }
}
