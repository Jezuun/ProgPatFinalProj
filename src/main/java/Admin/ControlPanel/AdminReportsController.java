package Admin.ControlPanel;

import com.conference.service.Session;
import com.conference.i18n.I18n;
import Admin.ControlPanel.reports.*;
import com.conference.model.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ToggleButton;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * This is the Admin Reports controller
 *
 * @author Daksh
 */
public class AdminReportsController {
    @FXML
    private ToggleButton lang;

    @FXML

    public void toggleLang() {
        I18n.toggle(lang.getScene().getRoot());
    }

    @FXML
    private void back(ActionEvent event) {
        openScreen(event, "/fxml/Admin/adminControlPanel.fxml", I18n.get("msg.admin_control_panel"), I18n.get("msg.could_not_open_admin_control_panel"));
    }

    @FXML
    private void conferenceOverview(ActionEvent event) {
        openScreen(event, "/fxml/Admin/ControlPanel/reports/ConferenceOverview.fxml", I18n.get("msg.conference_overview"), I18n.get("msg.could_not_open_conference_overview"));
    }

    @FXML
    private void confParticipantReport(ActionEvent event) {
        openScreen(event, "/fxml/Admin/ControlPanel/reports/ConferenceParticipantReport.fxml", I18n.get("msg.conference_participant_report"), I18n.get("msg.could_not_open_conference_participant_report"));
    }

    @FXML
    private void waitingListReports(ActionEvent event) {
        openScreen(event, "/fxml/Admin/ControlPanel/reports/WaitingListReport.fxml", I18n.get("msg.waiting_list_report"), I18n.get("msg.could_not_open_waiting_list_report"));
    }

    @FXML
    private void registrationReports(ActionEvent event) {
        openScreen(event, "/fxml/Admin/ControlPanel/reports/ParticipantRegistrationReport.fxml", I18n.get("msg.participant_registration_report"), I18n.get("msg.could_not_open_participant_registration_report"));
    }

    @FXML
    private void conferenceOccupancy(ActionEvent event) {
        openScreen(event, "/fxml/Admin/ControlPanel/reports/ConferenceOccupancyReport.fxml", I18n.get("msg.conference_occupancy_report"), I18n.get("msg.could_not_open_conference_occupancy_report"));
    }

    @FXML
    private void unregisteredConference(ActionEvent event) {
        openScreen(event, "/fxml/Admin/ControlPanel/reports/UnregisteredConferenceReport.fxml", I18n.get("msg.unregistered_conference_report"), I18n.get("msg.could_not_open_the_unregistered_conference_reports"));
    }


    private void showMessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void openScreen(ActionEvent event, String fxmlPath, String title, String errorMsg) {
        if (!fxmlPath.equals("/fxml/Login.fxml")) {
            Session.requireAdmin(Session.getUser());
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(I18n.apply(root)));
            stage.setTitle(title);
        } catch (IOException e) {
            java.util.logging.Logger.getLogger(getClass().getName()).log(java.util.logging.Level.SEVERE, "screen load failed", e);
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), errorMsg);
        }
    }
}
