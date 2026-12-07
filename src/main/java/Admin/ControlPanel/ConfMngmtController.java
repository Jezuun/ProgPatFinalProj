package Admin.ControlPanel;

import com.conference.service.ConferenceService;
import com.conference.service.Session;
import com.conference.service.ServiceException;
import javafx.scene.control.ButtonType;
import com.conference.i18n.I18n;
import Admin.AdminControlPanelController;
import com.conference.dao.ConferenceDao;
import com.conference.dao.RegistrationDao;
import com.conference.model.Conference;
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
import java.util.List;

/**
 * This is the Conference Management controller
 *
 * @author Daksh
 */
public class ConfMngmtController {

    @FXML private TextField updTitle;
    @FXML private DatePicker updStartDate;
    @FXML private TextField updStartTime;
    @FXML private DatePicker updEndDate;
    @FXML private TextField updEndTime;
    @FXML private TextField updCapacity;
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
    @FXML
    private Label confirmedLabel;
    @FXML
    private Label availableLabel;
    private final ObservableList<Conference> list = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        loadConferenceList();
    }

    private void loadConferenceList() {
        list.clear();
        List<Conference> conferences = ConferenceDao.getConferenceNames();
        list.addAll(conferences);
        conferenceName.setCellValueFactory(
                cell -> new SimpleStringProperty(cell.getValue().getTitle())
        );

        conferenceList.setItems(list);
    }

    @FXML
    private void toggleLang() {
        I18n.toggle(lang.getScene().getRoot());
        if (conferenceList.getSelectionModel().getSelectedItem() != null) view();
    }

    @FXML
    private void goBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Admin/adminControlPanel.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(I18n.apply(root)));
            stage.setTitle(I18n.get("msg.admin_control_panel"));
        } catch (IOException e) {
            java.util.logging.Logger.getLogger(getClass().getName()).log(java.util.logging.Level.SEVERE, "screen load failed", e);
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.could_not_return_to_the_admin_control_panel"));
        }
    }

    @FXML
    public void view() {
        Conference selected = conferenceList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage(Alert.AlertType.WARNING, I18n.get("msg.no_selection"), I18n.get("msg.please_select_a_conference_first"));
            return;
        }
        int confirmedParticipants = RegistrationDao.findRegistCountById(selected.getConferenceId());
        int availableSeats = selected.getCapacity() - confirmedParticipants;

        titleLabel.setText(I18n.get("msg.title") + " " + selected.getTitle());
        idLabel.setText(I18n.get("msg.conference_id") + " " + selected.getConferenceId());
        startLabel.setText(I18n.get("msg.start") + " " + I18n.date(selected.getStartDateTime()));
        endLabel.setText(I18n.get("msg.end") + " " + I18n.date(selected.getEndDateTime()));
        capacityLabel.setText(I18n.get("msg.capacity") + " " + selected.getCapacity());
        confirmedLabel.setText(I18n.get("msg.confirmed_participants") + " " + confirmedParticipants);
        if (availableSeats > 0)
            availableLabel.setText(I18n.get("msg.available_seats") + " " + availableSeats);
        else
            availableLabel.setText(I18n.get("msg.available_seats") + " " + I18n.get("msg.full"));
    }

    @FXML
    private void update() {
        Conference selected = conferenceList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage(Alert.AlertType.WARNING, I18n.get("msg.no_selection"), I18n.get("msg.please_select_a_conference_first"));
            return;
        }

        String newTitle = selected.getTitle();
        int newCapacity = selected.getCapacity();
        //format: 2026-11-24T09:00:00
        String startDate = selected.getStartDateTime().substring(0, 10);
        String startTime = selected.getStartDateTime().substring(11, 16);
        String endDate = selected.getEndDateTime().substring(0, 10);
        String endTime = selected.getEndDateTime().substring(11, 16);

        if (!updTitle.getText().trim().isEmpty()) {
            newTitle = updTitle.getText().trim();
        }
        if (updStartDate.getValue() != null) {
            startDate = updStartDate.getValue().toString();
        }
        if (!updStartTime.getText().trim().isEmpty()) {
            startTime = updStartTime.getText().trim();
        }
        if (updEndDate.getValue() != null) {
            endDate = updEndDate.getValue().toString();
        }
        if (!updEndTime.getText().trim().isEmpty()) {
            endTime = updEndTime.getText().trim();
        }
        if (!updCapacity.getText().trim().isEmpty()) {
            try {
                newCapacity = Integer.parseInt(updCapacity.getText().trim());
            } catch (NumberFormatException e) {
                showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.capacity_must_be_a_whole_number_2"));
                return;
            }
            if (newCapacity <= 0) {
                showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.capacity_must_be_more_than_0_2"));
                return;
            }
        }

        if (!isValidTime(startTime) || !isValidTime(endTime)) {
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.times_must_look_like_09_00"));
            return;
        }

        String newStart = startDate + "T" + startTime + ":00";
        String newEnd = endDate + "T" + endTime + ":00";
        if (newEnd.compareTo(newStart) <= 0) {
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.the_end_must_be_after_the_start"));
            return;
        }

        try {
            selected.setTitle(newTitle);
            selected.setCapacity(newCapacity);
            selected.setStartDateTime(newStart);
            selected.setEndDateTime(newEnd);
            new ConferenceService().update(Session.getUser(), selected);
        } catch (RuntimeException e) {
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), e instanceof ServiceException
                    ? I18n.get(e.getMessage()) : I18n.get("msg.could_not_update_the_conference"));
            loadConferenceList();
            return;
        }

        conferenceList.refresh();
        view();
        updTitle.clear();
        updStartDate.setValue(null);
        updStartTime.clear();
        updEndDate.setValue(null);
        updEndTime.clear();
        updCapacity.clear();
        showMessage(Alert.AlertType.INFORMATION, I18n.get("msg.conference_updated"), I18n.get("msg.the_conference_was_updated"));
    }

    @FXML
    private void delete() {
        Conference selected = conferenceList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage(Alert.AlertType.WARNING, I18n.get("msg.no_selection"), I18n.get("msg.please_select_a_conference_first"));
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                I18n.get("msg.confirm_delete"));
        if (confirm.showAndWait().filter(b -> b == ButtonType.OK).isEmpty()) {
            return;
        }
        try {
            new ConferenceService().delete(Session.getUser(), selected.getConferenceId());
            loadConferenceList();
        } catch (RuntimeException e) {
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.could_not_delete_the_conference"));
        }
    }

    private boolean isValidTime(String time) {
        if (time.length() != 5 || time.charAt(2) != ':') {
            return false;
        }
        try {
            int hour = Integer.parseInt(time.substring(0, 2));
            int minute = Integer.parseInt(time.substring(3, 5));
            return hour >= 0 && hour <= 23 && minute >= 0 && minute <= 59;
        } catch (NumberFormatException e) {
            return false;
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