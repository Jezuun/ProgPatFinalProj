package Admin.ControlPanel.reports;

import com.conference.i18n.I18n;
import com.conference.dao.ConferenceDao;
import com.conference.dao.RegistrationDao;
import com.conference.dao.UserDao;
import com.conference.model.Conference;
import com.conference.model.Registration;
import com.conference.model.RegistrationStatus;
import com.conference.model.Role;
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
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * This is the Participant Registrations Report controller
 *
 * @author Jesse
 */
public class PartRegistReportController {
    @FXML
    private TableView<User> participantList;
    @FXML
    private TableColumn<User, String> participantName;
    @FXML
    private TableView<Row> registrationTable;
    @FXML
    private TableColumn<Row, String> conferenceColumn;
    @FXML
    private TableColumn<Row, String> statusColumn;
    @FXML
    private ToggleButton lang;

    // One line of the right-hand table: a conference title and the participant's status in it.
    public record Row(String conference, String status) {}

    private final ObservableList<User> participants = FXCollections.observableArrayList();
    private final ObservableList<Row> rows = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        participantName.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getFullName()));
        participantList.setItems(participants);

        conferenceColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().conference()));
        statusColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().status()));
        registrationTable.setItems(rows);
        registrationTable.setPlaceholder(new Label(I18n.get("msg.no_registrations")));

        loadParticipants();
    }

    private void loadParticipants() {
        participants.clear();
        try {
            List<User> users = new UserDao().findAll().stream()
                    .filter(u -> u.getRole() == Role.PARTICIPANT)
                    .sorted(Comparator.comparing(User::getFullName))
                    .toList();
            participants.addAll(users);
        } catch (RuntimeException e) {
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.could_not_load_participants"));
        }
    }

    @FXML
    private void view() {
        User selected = participantList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage(Alert.AlertType.WARNING, I18n.get("msg.no_selection"), I18n.get("msg.please_select_a_participant_first"));
            return;
        }
        loadRegistrations(selected);
    }

    private void loadRegistrations(User user) {
        rows.clear(); //empty the table
        // Keeps only this user's confirmed/waitlisted registrations, sorts them (confirmed first,
        // then by title), and turns each one into a row of conference title + status
        try {
            // conference id -> conference, so each registration can be looked up quickly
            Map<Integer, Conference> conferencesById = ConferenceDao.getConferenceNames().stream()
                    .collect(Collectors.toMap(Conference::getConferenceId, Function.identity()));//function identity = use the conf obj unchanged

            // confirmed first, then waitlisted; alphabetical within each group
            List<Row> result = RegistrationDao.findAll().stream()
                    .filter(r -> r.getUserId() == user.getUserId())
                    .filter(r -> r.getStatus() == RegistrationStatus.CONFIRMED
                            || r.getStatus() == RegistrationStatus.WAITLISTED)
                    .filter(r -> conferencesById.containsKey(r.getConferenceId()))//checks if conferenceKey is in the map
                    .sorted(Comparator.comparing(Registration::getStatus)
                            .thenComparing(r -> conferencesById.get(r.getConferenceId()).getTitle()))
                    .map(r -> new Row(
                            conferencesById.get(r.getConferenceId()).getTitle(),
                            statusText(r)))
                    .toList();
            rows.addAll(result);
        } catch (RuntimeException e) {
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.could_not_load_registrations"));
        }
    }

    private String statusText(Registration r) {
        if (r.getStatus() == RegistrationStatus.WAITLISTED && r.getWaitlistPosition() != null)
            return I18n.get("msg.waitlisted") + r.getWaitlistPosition() + ")";
        if (r.getStatus() == RegistrationStatus.WAITLISTED)
            return I18n.get("msg.waitlisted_2");
        return I18n.get("msg.confirmed");
    }

    @FXML
    private void toggleLang() {
        I18n.toggle(lang.getScene().getRoot());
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
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.could_not_return_to_the_admin_reports"));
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
