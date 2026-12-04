package Participant.Dashboard;

import com.conference.service.RegistrationService;
import com.conference.service.ServiceException;
import com.conference.exception.DataAccessException;
import com.conference.i18n.I18n;
import Participant.DashboardController;
import com.conference.dao.ConferenceDao;
import com.conference.dao.RegistrationDao;
import com.conference.model.Conference;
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
import java.util.List;

/**
 * This is the My Waiting List controller
 *
 * @author Bruce
 */
public class MyWLController {
    private User currentUser;
    @FXML
    private TableView<Conference> conferenceList;
    @FXML
    private TableColumn<Conference, String> conferenceName;
    @FXML
    private Label titleLabel;
    @FXML
    private Label idLabel;
    @FXML
    private Label startLabel;
    @FXML
    private Label endLabel;
    @FXML
    private Label pos;
    @FXML
    private ToggleButton lang;

    private final ObservableList<Conference> list = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        conferenceName.setCellValueFactory(
                cell -> new SimpleStringProperty(cell.getValue().getTitle())
        );
    }

    public void loadConferenceList() {
        list.clear();
        List<Conference> conferences = RegistrationDao.findRegisteredConferences(currentUser.getUserId());
        for(Conference c : conferences) {
            if(RegistrationDao.findStatus(c.getConferenceId(), currentUser.getUserId()).equalsIgnoreCase("WAITLISTED"))
                list.add(c);
        }
        conferenceList.setItems(list);
    }

    @FXML
    public void view() {
        Conference selected = conferenceList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage(Alert.AlertType.WARNING, I18n.get("msg.no_selection"), I18n.get("msg.please_select_a_conference_first"));
            return;
        }
        String status = RegistrationDao.findStatus(selected.getConferenceId(), currentUser.getUserId());

        titleLabel.setText(I18n.get("msg.title") + " " + selected.getTitle());
        idLabel.setText(I18n.get("msg.conference_id") + " " + selected.getConferenceId());
        startLabel.setText(I18n.get("msg.start") + " " + I18n.date(selected.getStartDateTime()));
        endLabel.setText(I18n.get("msg.end") + " " + I18n.date(selected.getEndDateTime()));
        if(status != null && status.equalsIgnoreCase("WAITLISTED"))
            pos.setText(I18n.get("msg.position") + " " + RegistrationDao.findWLPos(selected.getConferenceId(), currentUser.getUserId()));
        else
            pos.setText(I18n.get("msg.position_unknown"));
    }

    @FXML
    public void cancel() {
        Conference selected = conferenceList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage(Alert.AlertType.WARNING, I18n.get("msg.no_selection"), I18n.get("msg.please_select_a_conference_first"));
            return;
        }
        try {
            new RegistrationService().cancel(currentUser.getUserId(), selected.getConferenceId());
            showMessage(Alert.AlertType.INFORMATION, I18n.get("msg.cancelled"), I18n.get("msg.your_registration_has_been_cancelled"));
        } catch (ServiceException e) {
            showMessage(Alert.AlertType.WARNING, I18n.get("msg.cannot_cancel"), I18n.get(e.getMessage()));
        } catch (DataAccessException e) {
            showMessage(Alert.AlertType.ERROR, I18n.get("msg.error"), I18n.get("msg.could_not_cancel_registration"));
        }
        loadConferenceList();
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

    private void showMessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void setUser(User user) {
        this.currentUser = user;
        loadConferenceList();
    }
}
