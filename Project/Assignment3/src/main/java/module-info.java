module fsd.assignment3.assignment3 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.sql.rowset;


    opens fsd.assignment3.assignment3 to javafx.fxml;
    exports fsd.assignment3.assignment3;
}