package cl.duoc.afinarte.controller;

import cl.duoc.afinarte.model.Propietario;
import cl.duoc.afinarte.repository.ReparacionRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class PropietarioFormController {

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;

    private ReparacionRepository repository;
    private boolean guardadoExitoso = false;

    public void setRepository(ReparacionRepository repository) {
        this.repository = repository;
    }

    @FXML
    private void handleGuardar() {
        try {
            Propietario nuevo = new Propietario(txtCodigo.getText(), txtNombre.getText());
            repository.registrarPropietario(nuevo);
            guardadoExitoso = true;
            cerrarVentana();
        } catch (RuntimeException ex) {
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setTitle("Validación de Propietario");
            alerta.setHeaderText("No se pudo registrar el propietario");
            alerta.setContentText(ex.getMessage());
            alerta.showAndWait();
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }
}