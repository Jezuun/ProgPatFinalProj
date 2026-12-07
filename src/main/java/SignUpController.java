import Participant.DashboardController;
import com.conference.service.UserService;
import com.conference.service.ServiceException;
import com.conference.exception.DataAccessException;
import com.conference.i18n.I18n;
import com.conference.dao.UserDao;
import com.conference.model.Role;
import com.conference.model.User;
import com.conference.validation.Validate;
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
 * This is the SignUp controller
 *
 * @author Daksh
 */
public class SignUpController {
    @FXML
    private TextField fullName;
    @FXML
    private TextField email;
    @FXML
    private Spinner<Integer> age;
    @FXML
    private PasswordField passwd;
    @FXML
    private ToggleButton lang;
    private final UserDao userDao = new UserDao();


    @FXML
    private void initialize() {

        age.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 18));
    }

    @FXML
    private void createUser(ActionEvent event) {
        try {
            new UserService().signUp(fullName.getText().trim(), email.getText().trim(),
                    age.getValue(), passwd.getText());
        } catch (ServiceException e) {
            showMessage(Alert.AlertType.WARNING, I18n.get("msg.sign_up"), I18n.get(e.getMessage()));
            return;
        } catch (DataAccessException e) {
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.could_not_create_the_account"));
            return;
        }
        showMessage(Alert.AlertType.INFORMATION, I18n.get("msg.sign_up"), I18n.get("msg.account_created_you_may_now_log_in"));
        openLogin(event);
    }

    private void openLogin(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(I18n.apply(root)));
            stage.setTitle(I18n.get("msg.login"));
        } catch (IOException e) {
            java.util.logging.Logger.getLogger(getClass().getName()).log(java.util.logging.Level.SEVERE, "screen load failed", e);
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.could_not_open_the_login_screen"));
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