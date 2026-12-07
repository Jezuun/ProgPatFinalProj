package Participant;

import com.conference.i18n.I18n;
import Participant.Dashboard.ConfListController;
import Participant.Dashboard.MyProfileController;
import Participant.Dashboard.MyRegistsController;
import Participant.Dashboard.MyWLController;
import com.conference.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import javafx.event.ActionEvent;
import java.io.IOException;

/**
 * This is the User Dashboard controller
 *
 * @author Bruce
 */
public class DashboardController {
    private User currentUser;
    @FXML
    private Label name;
    @FXML
    private ToggleButton lang;

    @FXML
    private void initialize() {
    }

    @FXML
    private void logOut(ActionEvent event) {
        openScreen(event, "/fxml/Login.fxml", I18n.get("msg.login"), I18n.get("msg.could_not_log_out"), 0);
    }

    @FXML
    private void viewConferences(ActionEvent event) {
        openScreen(event, "/fxml/Participant/Dashboard/ConferenceList.fxml", I18n.get("msg.conference_list"), I18n.get("msg.could_not_open_conference_list"), 1);
    }

    @FXML
    private void myRegistrations(ActionEvent event) {
        openScreen(event, "/fxml/Participant/Dashboard/MyRegistrations.fxml", I18n.get("msg.registrations_list"), I18n.get("msg.could_not_open_registrations_list"), 2);
    }

    @FXML
    private void myWaitingList(ActionEvent event) {
        openScreen(event, "/fxml/Participant/Dashboard/MyWaitingList.fxml", I18n.get("msg.waiting_list"), I18n.get("msg.could_not_open_waiting_list"), 3);
    }

    @FXML
    private void myProfile(ActionEvent event) {
        openScreen(event, "/fxml/Participant/Dashboard/MyProfile.fxml", I18n.get("msg.profile"), I18n.get("msg.could_not_open_profile"), 4);
    }

    @FXML
    public void toggleLang() {
        I18n.toggle(lang.getScene().getRoot());
        setUser(currentUser);
    }

    private void showMessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void openScreen(ActionEvent event, String fxmlPath, String title, String errorMsg, int button) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            switch(button) {
                case 0: {
                    break;
                }
                case 1: {
                    ConfListController controller = loader.getController();
                    controller.setUser(currentUser);
                    break;
                }
                case 2: {
                    MyRegistsController controller = loader.getController();
                    controller.setUser(currentUser);
                    break;
                }
                case 3: {
                    MyWLController controller = loader.getController();
                    controller.setUser(currentUser);
                    break;
                }
                case 4: {
                    MyProfileController controller = loader.getController();
                    controller.setUser(currentUser);
                    break;
                }
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(I18n.apply(root)));
            stage.setTitle(title);
        } catch (IOException e) {
            java.util.logging.Logger.getLogger(getClass().getName()).log(java.util.logging.Level.SEVERE, "screen load failed", e);
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), errorMsg);
        }
    }

    public void setUser(User user) {
        name.setText(I18n.get("msg.name") + " " + user.getFullName());
        currentUser = user;
    }
}
