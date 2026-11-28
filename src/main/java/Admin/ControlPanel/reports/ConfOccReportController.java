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
import java.text.NumberFormat;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class ConfOccReportController {
    @FXML
    private TableView<Conference> conferenceList;
    @FXML
    private TableColumn<Conference, String> conferenceName;
    @FXML
    private ToggleButton lang;
    @FXML
    private Label occupiedLabel;
    @FXML
    private Label percentageLabel;

    private final ObservableList<Conference> list = FXCollections.observableArrayList();

    // conference id -> number of confirmed seats, built once per load
    private Map<Integer, Long> confirmedCounts = Map.of();

    @FXML
    private void initialize() {
        conferenceName.setCellValueFactory(
                cell -> new SimpleStringProperty(cell.getValue().getTitle()));
        conferenceList.setItems(list);
        loadConferenceList();
    }

    private void loadConferenceList() {
        list.clear();
        try {
            List<Registration> registrations = RegistrationDao.findAll();

            // count confirmed registrations per conference in one pass
            confirmedCounts = registrations.stream()
                    .filter(r -> r.getStatus() == RegistrationStatus.CONFIRMED)
                    .collect(Collectors.groupingBy(Registration::getConferenceId, Collectors.counting()));

            List<Conference> conferences = ConferenceDao.getConferenceNames().stream()
                    .sorted(Comparator.comparing(Conference::getTitle))
                    .toList();
            list.addAll(conferences);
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

        long occupied = confirmedCounts.getOrDefault(selected.getConferenceId(), 0L);
        int capacity = selected.getCapacity();
        double ratio = capacity > 0 ? (double) occupied / capacity : 0;

        NumberFormat percent = NumberFormat.getPercentInstance(Locale.getDefault());
        percent.setMaximumFractionDigits(1);

        occupiedLabel.setText("Number of Occupied Seats: " + occupied + " / " + capacity);
        percentageLabel.setText("Percentage Of Occupied Seats: " + percent.format(ratio));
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
