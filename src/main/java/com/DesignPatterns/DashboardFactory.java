package com.DesignPatterns;

import com.conference.i18n.I18n;
import com.conference.model.Role;
/**
 * This is the Dashboard Factory class
 *
 * @author Bruce
 */
public class DashboardFactory {
    public static String getPath(Role role) {
        if(role == Role.ADMINISTRATOR)
            return "/fxml/Admin/adminControlPanel.fxml";
        return "/fxml/Participant/UserDashboard.fxml";
    }

    public static String getDashboardTitle(Role role) {
        if(role == Role.ADMINISTRATOR)
            return I18n.get("msg.admin_control_panel");
        return I18n.get("msg.dashboard");
    }
}
