package Admin.ControlPanel.reports;

import com.conference.i18n.I18n;
import Participant.DashboardController;
import com.conference.dao.ConferenceDao;
import com.conference.dao.RegistrationDao;
import com.conference.dao.UserDao;
import com.conference.model.Conference;
import com.conference.model.Registration;
import com.conference.model.RegistrationStatus;
import com.conference.model.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;

/**
 * This is the Waiting List Report controller
 *
 * @author Bruce
 */
public class WLReportController {
    @FXML
    private TableView<Conference> conferenceList;
    @FXML
    private TableColumn<Conference, String> conferenceName;
    @FXML
    private TableView<Registration> participantsList;
    @FXML
    private TableColumn<Registration, String> position;
    @FXML
    private TableColumn<Registration, String> participants;
    @FXML
    private ToggleButton lang;

    private final ObservableList<Conference> confList = FXCollections.observableArrayList();
    private final ObservableList<Registration> registList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        loadConferenceList();
    }

    private void loadConferenceList() {
        confList.clear();
        List<Conference> conferences = ConferenceDao.getConferenceNames();
        confList.addAll(conferences);
        conferenceName.setCellValueFactory(
                cell -> new SimpleStringProperty(cell.getValue().getTitle())
        );

        conferenceList.setItems(confList);
    }

    @FXML
    private void goBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Admin/ControlPanel/AdministrativeReports.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(I18n.apply(root)));
            stage.setTitle(I18n.get("msg.admin_reports"));
        } catch (IOException e) {
            java.util.logging.Logger.getLogger(getClass().getName()).log(java.util.logging.Level.SEVERE, "screen load failed", e);
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.could_not_return_to_admin_reports"));
        }
    }

    @FXML
    public void view() {
        registList.clear();
        Conference selected = conferenceList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage(Alert.AlertType.WARNING, I18n.get("msg.no_selection"), I18n.get("msg.please_select_a_conference_first"));
            return;
        }
        List<Registration> registrations = RegistrationDao.findRegisteredParticipants(selected.getConferenceId());
        for(Registration r : registrations) {
            if(r.getStatus() == RegistrationStatus.WAITLISTED)
                registList.add(r);
        }
        registList.sort(Comparator.comparingInt(Registration::getWaitlistPosition));
        position.setCellValueFactory(cell -> new SimpleStringProperty(String.valueOf(cell.getValue().getWaitlistPosition())));
        participants.setCellValueFactory(cell -> new SimpleStringProperty((UserDao.findById(cell.getValue().getUserId())).getFullName()));
        participantsList.setItems(registList);
    }

    @FXML
    public void toggleLang() {
        I18n.toggle(lang.getScene().getRoot());
    }

    private void showMessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
