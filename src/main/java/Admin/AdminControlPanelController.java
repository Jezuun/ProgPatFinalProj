package Admin;

import com.conference.service.Session;
import com.conference.i18n.I18n;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * This is the Admin Control Panel controller
 *
 * @author Daksh
 */
public class AdminControlPanelController {
    @FXML
    private void openCreate(ActionEvent event){
        openScreen(event, "/fxml/Admin/ControlPanel/createConference.fxml", I18n.get("msg.create_conference"));
    }

    @FXML
    private void openConference(ActionEvent event){
        openScreen(event, "/fxml/Admin/ControlPanel/ConferenceManagement.fxml", I18n.get("msg.conference_management"));
    }

    @FXML
    private void openReports(ActionEvent event){
        openScreen(event, "/fxml/Admin/ControlPanel/AdministrativeReports.fxml", I18n.get("msg.administrative_reports"));
    }

    @FXML
    private void logout(ActionEvent event){
        openScreen(event, "/fxml/Login.fxml", I18n.get("msg.login"));
    }

    private void openScreen(ActionEvent event, String fxmlPath, String title) {
        if (!fxmlPath.equals("/fxml/Login.fxml")) {
            Session.requireAdmin(Session.getUser());
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(I18n.apply(root)));
            stage.setTitle(title);
        }  catch (IOException e) {
            java.util.logging.Logger.getLogger(getClass().getName()).log(java.util.logging.Level.SEVERE, "screen load failed", e);
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.could_not_open_the_screen_2"));
        }
    }

    private void showMessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}