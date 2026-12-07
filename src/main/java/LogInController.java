
import com.conference.i18n.I18n;
import Participant.DashboardController;
import com.conference.model.Role;
import com.conference.model.User;
import com.conference.validation.Validate;
import com.DesignPatterns.DashboardFactory;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * This is the LogIn controller
 *
 * @author Daksh
 */
public class LogInController {

    private final Validate validate = new Validate();

    @FXML
    private TextField email;
    @FXML
    private PasswordField passwd;
    @FXML
    private ToggleButton lang;

    @FXML
    private void login(ActionEvent event) {
        String emailAddress = email.getText().trim();
        String password = passwd.getText();

        if (emailAddress.isEmpty() || password.isEmpty()) {
            showMessage(Alert.AlertType.WARNING, I18n.get("msg.input_required"),
                    I18n.get("msg.please_enter_your_email_and_password"));
            return;
        }

        User user;
        try {
            user = validate.login(emailAddress, password);
        } catch (RuntimeException e) {
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.could_not_log_in"));
            return;
        }

        if (user == null) {
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.login_failed"), I18n.get("msg.invalid_email_or_password"));
            return;
        }
        com.conference.service.Session.setUser(user);
        String path = DashboardFactory.getPath(user.getRole());
        String title = DashboardFactory.getDashboardTitle(user.getRole());

        openScreen(event, path, title, user);
    }

    @FXML
    private void signUp(ActionEvent event){
        openScreen(event, "/fxml/signUp.fxml", I18n.get("msg.sign_up_2"), null);
    }

    private void openScreen(ActionEvent event, String fxmlPath, String title, User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            if(user != null && user.getRole() == Role.PARTICIPANT) {
                DashboardController controller = loader.getController();
                controller.setUser(user);
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(I18n.apply(root)));
            stage.setTitle(title);
        } catch (IOException e) {
            java.util.logging.Logger.getLogger(getClass().getName()).log(java.util.logging.Level.SEVERE, "screen load failed", e);
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.could_not_open_the_screen"));
        }
    }

    private void showMessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    public void toggleLang() {
        I18n.toggle(lang.getScene().getRoot());
    }
}