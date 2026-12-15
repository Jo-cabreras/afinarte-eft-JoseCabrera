package cl.duoc.afinarte.controller;

import cl.duoc.afinarte.model.Propietario;
import cl.duoc.afinarte.model.ReparacionCuerda;
import cl.duoc.afinarte.model.ReparacionInstrumento;
import cl.duoc.afinarte.model.ReparacionViento;
import cl.duoc.afinarte.repository.ReparacionRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDate;

public class ReparacionFormController {

    @FXML private Label lblTituloModal;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Propietario> cmbPropietario;
    @FXML private DatePicker dpFecha;
    @FXML private ComboBox<String> cmbTipo;

    @FXML private Label lblFamilia;
    @FXML private ComboBox<String> cmbFamilia;
    @FXML private Label lblPiezas;
    @FXML private Spinner<Integer> spnPiezas;

    @FXML private Label lblMaterial;
    @FXML private ComboBox<String> cmbMaterial;
    @FXML private Label lblLlaves;
    @FXML private Spinner<Integer> spnLlaves;

    @FXML private TextArea txtDescripcion;
    @FXML private Label lblValorEstimado;

    private ReparacionRepository repository;
    private ReparacionInstrumento reparacionEnEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Cuerda", "Viento"));
        cmbTipo.setValue("Cuerda");

        cmbFamilia.setItems(FXCollections.observableArrayList("Guitarra", "Violin", "Cello"));
        cmbFamilia.setValue("Guitarra");
        spnPiezas.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 5, 0));

        cmbMaterial.setItems(FXCollections.observableArrayList("Madera", "Metal"));
        cmbMaterial.setValue("Madera");
        spnLlaves.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 24, 1));

        dpFecha.setValue(LocalDate.now());

        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> {
            actualizarCamposPorTipo(newVal);
            recalcularVistaPrevia();
        });
        cmbFamilia.valueProperty().addListener((obs, o, n) -> recalcularVistaPrevia());
        spnPiezas.valueProperty().addListener((obs, o, n) -> recalcularVistaPrevia());
        cmbMaterial.valueProperty().addListener((obs, o, n) -> recalcularVistaPrevia());
        spnLlaves.valueProperty().addListener((obs, o, n) -> recalcularVistaPrevia());

        actualizarCamposPorTipo("Cuerda");
        recalcularVistaPrevia();
    }

    public void configurarDatos(ReparacionRepository repository, ReparacionInstrumento editar) {
        this.repository = repository;
        this.reparacionEnEdicion = editar;

        cmbPropietario.setItems(FXCollections.observableArrayList(repository.obtenerPropietarios()));

        if (editar != null) {
            lblTituloModal.setText("Editar Reparación (" + editar.getCodigo() + ")");
            txtCodigo.setText(editar.getCodigo());
            txtDescripcion.setText(editar.getDescripcion());
            dpFecha.setValue(LocalDate.parse(editar.getFechaRegistro()));

            cmbPropietario.getItems().stream()
                    .filter(p -> p.getId() == editar.getPropietario().getId())
                    .findFirst()
                    .ifPresent(cmbPropietario::setValue);

            if (editar instanceof ReparacionCuerda cuerda) {
                cmbTipo.setValue("Cuerda");
                cmbFamilia.setValue(cuerda.getFamilia());
                spnPiezas.getValueFactory().setValue(cuerda.getPiezasReemplazadas());
            } else if (editar instanceof ReparacionViento viento) {
                cmbTipo.setValue("Viento");
                cmbMaterial.setValue(viento.getMaterial());
                spnLlaves.getValueFactory().setValue(viento.getLlavesRevisadas());
            }
            recalcularVistaPrevia();
        } else if (!cmbPropietario.getItems().isEmpty()) {
            cmbPropietario.setValue(cmbPropietario.getItems().get(0));
        }
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esCuerda = "Cuerda".equals(tipo);

        lblFamilia.setVisible(esCuerda);
        lblFamilia.setManaged(esCuerda);
        cmbFamilia.setVisible(esCuerda);
        cmbFamilia.setManaged(esCuerda);
        lblPiezas.setVisible(esCuerda);
        lblPiezas.setManaged(esCuerda);
        spnPiezas.setVisible(esCuerda);
        spnPiezas.setManaged(esCuerda);

        lblMaterial.setVisible(!esCuerda);
        lblMaterial.setManaged(!esCuerda);
        cmbMaterial.setVisible(!esCuerda);
        cmbMaterial.setManaged(!esCuerda);
        lblLlaves.setVisible(!esCuerda);
        lblLlaves.setManaged(!esCuerda);
        spnLlaves.setVisible(!esCuerda);
        spnLlaves.setManaged(!esCuerda);
    }

    private void recalcularVistaPrevia() {
        double valor;
        if ("Cuerda".equals(cmbTipo.getValue())) {
            int piezas = (spnPiezas.getValue() != null) ? spnPiezas.getValue() : 0;
            valor = 10000.0 + (piezas * 4000.0) + ("Cello".equals(cmbFamilia.getValue()) ? 3000.0 : 0.0);
        } else {
            int llaves = (spnLlaves.getValue() != null) ? spnLlaves.getValue() : 1;
            valor = 14000.0 + (llaves * 2500.0) + ("Madera".equals(cmbMaterial.getValue()) ? 4000.0 : 0.0);
        }
        lblValorEstimado.setText(String.format("Valor Calculado: $%,.0f", valor));
    }

    @FXML
    private void handleGuardar() {
        try {
            if (cmbPropietario.getValue() == null) {
                throw new IllegalArgumentException("Debe seleccionar un propietario (o registrar uno primero).");
            }
            if (dpFecha.getValue() == null) {
                throw new IllegalArgumentException("Debe seleccionar una fecha válida.");
            }

            String codigo = txtCodigo.getText();
            String descripcion = txtDescripcion.getText();
            String fecha = dpFecha.getValue().toString();
            Propietario prop = cmbPropietario.getValue();

            ReparacionInstrumento modelo;
            if ("Cuerda".equals(cmbTipo.getValue())) {
                modelo = new ReparacionCuerda(
                        codigo, descripcion, fecha, prop,
                        cmbFamilia.getValue(), spnPiezas.getValue()
                );
            } else {
                modelo = new ReparacionViento(
                        codigo, descripcion, fecha, prop,
                        cmbMaterial.getValue(), spnLlaves.getValue()
                );
            }

            if (reparacionEnEdicion == null) {
                repository.registrarReparacion(modelo);
            } else {
                modelo.setId(reparacionEnEdicion.getId());
                modelo.setEstado(reparacionEnEdicion.getEstado());
                repository.actualizarReparacion(modelo);
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (RuntimeException ex) {
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setTitle("Validación de Datos");
            alerta.setHeaderText("No se pudo guardar la reparación");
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
