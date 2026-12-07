package Admin.ControlPanel.reports;

import com.conference.i18n.I18n;
import com.conference.dao.ConferenceDao;
import com.conference.dao.RegistrationDao;
import com.conference.model.Conference;
import com.conference.model.Registration;
import com.conference.model.RegistrationStatus;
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
import java.util.Set;
import java.util.stream.Collectors;

/**
 * This is the Unregistered Conference Report controller
 *
 * @author Jesse
 */
public class UnregistConfReportsController {
    @FXML
    private TableView<Conference> conferenceList;
    @FXML
    private TableColumn<Conference, String> conferenceName;
    @FXML
    private ToggleButton lang;
    @FXML
    private Label titleLabel;
    @FXML
    private Label idLabel;
    @FXML
    private Label startLabel;
    @FXML
    private Label endLabel;
    @FXML
    private Label capacityLabel;

    private final ObservableList<Conference> list = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        conferenceName.setCellValueFactory(
                cell -> new SimpleStringProperty(cell.getValue().getTitle()));
        conferenceList.setItems(list);
        conferenceList.setPlaceholder(new Label(I18n.get("msg.every_conference_has_registrations")));
        loadConferenceList();
    }

    private void loadConferenceList() {
        list.clear();
        try {
            // ids of conferences that have at least one confirmed or waitlisted participant
            Set<Integer> activeIds = RegistrationDao.findAll().stream()
                    .filter(r -> r.getStatus() == RegistrationStatus.CONFIRMED
                            || r.getStatus() == RegistrationStatus.WAITLISTED)
                    .map(Registration::getConferenceId)
                    .collect(Collectors.toSet());

            // keep only the conferences that are not in that set
            List<Conference> unregistered = ConferenceDao.getConferenceNames().stream()
                    .filter(c -> !activeIds.contains(c.getConferenceId()))
                    .sorted(Comparator.comparing(Conference::getStartDateTime))
                    .toList();
            list.addAll(unregistered);
        } catch (RuntimeException e) {
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.could_not_load_conferences"));
        }
    }

    @FXML
    private void view() {
        Conference selected = conferenceList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage(Alert.AlertType.WARNING, I18n.get("msg.no_selection"), I18n.get("msg.please_select_a_conference_first"));
            return;
        }

        titleLabel.setText(I18n.get("msg.title") + " " + selected.getTitle());
        idLabel.setText(I18n.get("msg.conference_id") + " " + selected.getConferenceId());
        startLabel.setText(I18n.get("msg.start") + " " + I18n.date(selected.getStartDateTime()));
        endLabel.setText(I18n.get("msg.end") + " " + I18n.date(selected.getEndDateTime()));
        capacityLabel.setText(I18n.get("msg.capacity") + " " + selected.getCapacity());
    }

    @FXML
    private void toggleLang() {
        I18n.toggle(lang.getScene().getRoot());
        if (conferenceList.getSelectionModel().getSelectedItem() != null) view();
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
