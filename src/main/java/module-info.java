module com.ckid {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.ckid to javafx.fxml;
    exports com.ckid;
}
