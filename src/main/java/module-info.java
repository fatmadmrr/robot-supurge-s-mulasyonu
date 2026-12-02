module com.vacuum.sim {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;

    // View katmanının (FXML) controller sınıflarına erişebilmesi için:
    opens com.vacuum.sim.controller to javafx.fxml;
    opens app to javafx.fxml;

    // Dışarıya açılması gereken paketlerin (içinde sınıf olanlar):
    exports com.vacuum.sim.controller;
    exports com.vacuum.sim.model;
    exports app;
}