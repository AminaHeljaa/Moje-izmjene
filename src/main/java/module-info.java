module ba.unze.drivedesk.drivedesk {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires jbcrypt;
    requires mysql.connector.j;
    opens ba.unze.drivedesk.drivedesk to javafx.fxml;
    opens ba.unze.drivedesk.drivedesk.controller to javafx.fxml;
    exports ba.unze.drivedesk.drivedesk;
    exports ba.unze.drivedesk.drivedesk.controller;
}