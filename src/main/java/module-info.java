module com.ckid {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.base;

    opens com.ckid to javafx.fxml;
    opens model to javafx.base;
    exports com.ckid;
    exports model; 
}
