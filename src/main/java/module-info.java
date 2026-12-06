module ifrs.geovana.com.inventario {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;

    opens ifrs.geovana.com.inventario to javafx.fxml;
    exports ifrs.geovana.com.inventario;
}