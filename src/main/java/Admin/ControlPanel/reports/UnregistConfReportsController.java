package Admin.ControlPanel.reports;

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
        conferenceList.setPlaceholder(new Label("Every conference has registrations"));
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
            showMessage(Alert.AlertType.ERROR, "Error", "Could not load conferences: " + e.getMessage());
        }
    }

    @FXML
    private void view() {
        Conference selected = conferenceList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage(Alert.AlertType.WARNING, "No Selection", "Please select a conference first");
            return;
        }

        titleLabel.setText("Title: " + selected.getTitle());
        idLabel.setText("Conference ID: " + selected.getConferenceId());
        startLabel.setText("Start: " + selected.getStartDateTime());
        endLabel.setText("End: " + selected.getEndDateTime());
        capacityLabel.setText("Capacity: " + selected.getCapacity());
    }

    @FXML
    private void toggleLang() {
        if (lang.isSelected())
            System.out.println("English test");
        else
            System.out.println("French test");
    }

    @FXML
    private void goBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Admin/ControlPanel/AdministrativeReports.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Admin Reports");
        } catch (IOException e) {
            showMessage(Alert.AlertType.ERROR, "Error", "Could not return to the Admin Reports");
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
