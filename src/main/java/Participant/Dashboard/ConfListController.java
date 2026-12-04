package Participant.Dashboard;

import com.conference.service.RegistrationService;
import com.conference.service.ServiceException;
import com.conference.i18n.I18n;
import Participant.DashboardController;
import com.conference.dao.ConferenceDao;
import com.conference.dao.RegistrationDao;
import com.conference.exception.DataAccessException;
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
import java.time.LocalDateTime;
import java.util.List;

/**
 * This is the Conference List controller
 *
 * @author Bruce
 */
public class ConfListController {
    private User currentUser;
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
    public void toggleLang() {
        I18n.toggle(lang.getScene().getRoot());
        if (conferenceList.getSelectionModel().getSelectedItem() != null) view();
    }

    @FXML
    private void goBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Participant/UserDashboard.fxml"));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.setUser(currentUser);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(I18n.apply(root)));
            stage.setTitle(I18n.get("msg.user_dashboard"));
        } catch (IOException e) {
            java.util.logging.Logger.getLogger(getClass().getName()).log(java.util.logging.Level.SEVERE, "screen load failed", e);
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.could_not_return_to_user_dashboard"));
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
        if(availableSeats > 0)
            availableLabel.setText(I18n.get("msg.available_seats") + " " + availableSeats);
        else
            availableLabel.setText(I18n.get("msg.available_seats") + " " + I18n.get("msg.full"));
    }

    @FXML
    private void register() {
        Conference selected = conferenceList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage(Alert.AlertType.WARNING, I18n.get("msg.no_selection"), I18n.get("msg.please_select_a_conference_first"));
            return;
        }
        try {
            RegistrationStatus result = new RegistrationService()
                    .register(currentUser.getUserId(), selected.getConferenceId());
            if (result == RegistrationStatus.CONFIRMED)
                showMessage(Alert.AlertType.INFORMATION, I18n.get("msg.registration_successful"), I18n.get("msg.you_are_now_confirmed_for_this_conference"));
            else
                showMessage(Alert.AlertType.INFORMATION, I18n.get("msg.waitlisted_2"), I18n.get("msg.the_conference_is_full_you_have_been_added_to_the_waiting_list_at_position") + " "
                        + RegistrationDao.findWLPos(selected.getConferenceId(), currentUser.getUserId()));
        } catch (ServiceException e) {
            showMessage(Alert.AlertType.WARNING, I18n.get("msg.registration"), I18n.get(e.getMessage()));
        } catch (DataAccessException e) {
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.registration_error"), I18n.get("msg.could_not_register_for_this_conference"));
        }
        view();
    }

    private void showMessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void setUser(User user) {
        this.currentUser = user;
    }
}
