module com.example.printlab {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.printlab to javafx.fxml;
    exports com.example.printlab;
}