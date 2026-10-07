module co.edu.uniajc.vetcare {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.oracle.database.jdbc;

    opens co.edu.uniajc.vetcare to javafx.fxml;
    opens co.edu.uniajc.vetcare.controlador to javafx.fxml;
    exports co.edu.uniajc.vetcare;
}