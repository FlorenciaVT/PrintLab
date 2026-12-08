module com.example.printlab {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.printlab to javafx.fxml;
    exports com.example.printlab;
}