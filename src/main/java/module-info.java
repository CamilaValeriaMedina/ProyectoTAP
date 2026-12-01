module com.ejemplo.consultasmedicas {
        requires javafx.controls;
        requires javafx.fxml;
        requires javafx.web;

        requires org.controlsfx.controls;
        requires com.dlsc.formsfx;
        requires net.synedra.validatorfx;
        requires org.kordamp.ikonli.javafx;
        requires org.kordamp.bootstrapfx.core;
        requires eu.hansolo.tilesfx;
        requires org.kordamp.ikonli.fontawesome5;

        opens com.ejemplo.consultasmedicas to javafx.fxml;
        opens controller to javafx.fxml;

        exports com.ejemplo.consultasmedicas;
        }