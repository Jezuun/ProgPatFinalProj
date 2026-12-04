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
import java.text.NumberFormat;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
/**
 * This is the Conference Occupancy Report controller
 *
 * @author Jesse
 */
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

        long occupied = confirmedCounts.getOrDefault(selected.getConferenceId(), 0L);
        int capacity = selected.getCapacity();
        double ratio = capacity > 0 ? (double) occupied / capacity : 0;

        NumberFormat percent = NumberFormat.getPercentInstance(Locale.getDefault());
        percent.setMaximumFractionDigits(1);

        occupiedLabel.setText(I18n.get("msg.number_of_occupied_seats") + " " + occupied + " / " + capacity);
        percentageLabel.setText(I18n.get("msg.percentage_of_occupied_seats") + " " + percent.format(ratio));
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
