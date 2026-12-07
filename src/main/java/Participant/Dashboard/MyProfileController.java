package Participant.Dashboard;
import com.conference.service.UserService;
import com.conference.service.ServiceException;
import com.conference.exception.DataAccessException;
import com.conference.i18n.I18n;
import com.conference.validation.Validate;
import Participant.DashboardController;
import com.conference.dao.UserDao;
import com.conference.model.Role;
import com.conference.model.User;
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
 * This is the My Profile controller
 *
 * @author Bruce
 */
public class MyProfileController {
    private User currentUser;
    @FXML
    private Label fullName;
    @FXML
    private Label email;
    @FXML
    private Label age;
    @FXML
    private TextField fullNameTF;
    @FXML
    private TextField emailTF;
    @FXML
    private TextField ageTF;
    @FXML
    private TextField passwordTF;
    @FXML
    private PasswordField passwordPF;
    @FXML
    private ToggleButton lang;
    @FXML
    private ToggleButton viewPasswd;

    private void loadProfile() {
        fullName.setText(I18n.get("msg.full_name") + " " + currentUser.getFullName());
        email.setText(I18n.get("msg.email") + " " + currentUser.getEmail());
        age.setText(I18n.get("msg.age") + " " + currentUser.getAge());
    }

    @FXML
    public void update(ActionEvent event) {
        try {
            String password = viewPasswd.isSelected() ? passwordTF.getText() : passwordPF.getText();
            currentUser = new UserService().updateProfile(currentUser, fullNameTF.getText(),
                    emailTF.getText(), ageTF.getText(), password);
            passwordTF.clear();
            passwordPF.clear();
            showMessage(Alert.AlertType.INFORMATION, I18n.get("msg.update"), I18n.get("msg.your_profile_has_been_updated"));
        } catch (ServiceException e) {
            showMessage(Alert.AlertType.WARNING, I18n.get("msg.error"), I18n.get(e.getMessage()));
        } catch (DataAccessException e) {
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.could_not_update_user_profile"));
        }
        loadProfile();
    }

    @FXML
    public void toggleLang() {
        I18n.toggle(lang.getScene().getRoot());
        loadProfile();
    }

    @FXML
    public void viewPassword() {
        if (viewPasswd.isSelected()) {
            passwordTF.setText(passwordPF.getText());
            passwordPF.setVisible(false);
            passwordPF.setManaged(false);
            passwordTF.setVisible(true);
            passwordTF.setManaged(true);

            viewPasswd.setText(I18n.get("msg.hide_password"));
        }
        else {
            passwordPF.setText(passwordTF.getText());
            passwordTF.setVisible(false);
            passwordTF.setManaged(false);
            passwordPF.setVisible(true);
            passwordPF.setManaged(true);

            viewPasswd.setText(I18n.get("msg.view_password"));
        }
    }

    @FXML
    private void goBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Participant/UserDashboard.fxml"));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.setUser(currentUser);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(I18n.apply(root)));
            stage.setTitle(I18n.get("msg.user_dashboard"));
        } catch (IOException e) {
            java.util.logging.Logger.getLogger(getClass().getName()).log(java.util.logging.Level.SEVERE, "screen load failed", e);
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.could_not_return_to_user_dashboard"));
        }
    }

    private void showMessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void setUser(User user) {
        this.currentUser = user;
        loadProfile();
    }
}
