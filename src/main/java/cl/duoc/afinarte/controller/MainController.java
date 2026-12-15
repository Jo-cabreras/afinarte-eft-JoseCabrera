package cl.duoc.afinarte.controller;

import cl.duoc.afinarte.dao.ReparacionJdbcDAO;
import cl.duoc.afinarte.model.ReparacionInstrumento;
import cl.duoc.afinarte.repository.ReparacionRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBusqueda;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private ComboBox<String> cmbFiltroEstado;

    @FXML private TableView<ReparacionInstrumento> tblReparaciones;
    @FXML private TableColumn<ReparacionInstrumento, String> colCodigo;
    @FXML private TableColumn<ReparacionInstrumento, String> colTipo;
    @FXML private TableColumn<ReparacionInstrumento, String> colPropietario;
    @FXML private TableColumn<ReparacionInstrumento, String> colDescripcion;
    @FXML private TableColumn<ReparacionInstrumento, String> colDetalle;
    @FXML private TableColumn<ReparacionInstrumento, String> colFecha;
    @FXML private TableColumn<ReparacionInstrumento, String> colEstado;
    @FXML private TableColumn<ReparacionInstrumento, String> colValor;

    @FXML private Label lblTotalRegistros;
    @FXML private Label lblTotalMonto;

    private final ReparacionRepository repository;
    private final ObservableList<ReparacionInstrumento> listaObservable;

    public MainController() {
        this.repository = new ReparacionRepository(new ReparacionJdbcDAO());
        this.listaObservable = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltros();
        tblReparaciones.setItems(listaObservable);
        aplicarFiltrosYActualizarTabla();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipo()));
        colPropietario.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPropietario().getNombre()));
        colDescripcion.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescripcion()));
        colDetalle.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDetalleTecnico()));
        colFecha.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFechaRegistro()));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        colValor.setCellValueFactory(data -> new SimpleStringProperty(
                String.format("$%,.0f", data.getValue().calcularValor())
        ));
    }

    private void configurarFiltros() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Cuerda", "Viento"));
        cmbFiltroTipo.setValue("Todos");

        cmbFiltroEstado.setItems(FXCollections.observableArrayList("Todos", "Registrado", "En proceso", "Listo", "Cerrado"));
        cmbFiltroEstado.setValue("Todos");

        txtBusqueda.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltrosYActualizarTabla());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltrosYActualizarTabla());
        cmbFiltroEstado.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltrosYActualizarTabla());
    }

    private void aplicarFiltrosYActualizarTabla() {
        try {
            List<ReparacionInstrumento> filtradas = repository.filtrar(
                    txtBusqueda.getText(),
                    cmbFiltroTipo.getValue(),
                    cmbFiltroEstado.getValue()
            );
            listaObservable.setAll(filtradas);
            actualizarResumen(filtradas);
        } catch (RuntimeException ex) {
            mostrarError("Error de Datos", "No se pudieron cargar las reparaciones", ex.getMessage());
        }
    }

    private void actualizarResumen(List<ReparacionInstrumento> lista) {
        lblTotalRegistros.setText("Registros: " + lista.size());
        double total = repository.calcularMontoTotal(lista);
        lblTotalMonto.setText(String.format("Total Estimado: $%,.0f", total));
    }

    @FXML
    private void handleNuevaReparacion() {
        abrirModalReparacion(null);
    }

    @FXML
    private void handleEditarReparacion() {
        ReparacionInstrumento seleccionada = tblReparaciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAdvertencia("Selección Requerida", "Debe seleccionar una reparación de la tabla para editar.");
            return;
        }
        if ("Cerrado".equals(seleccionada.getEstado())) {
            mostrarAdvertencia("Operación No Permitida", "No se puede editar una reparación que ya está en estado Cerrado.");
            return;
        }
        abrirModalReparacion(seleccionada);
    }

    private void abrirModalReparacion(ReparacionInstrumento reparacionAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/afinarte/view/reparacion-form-view.fxml"));
            Parent root = loader.load();

            ReparacionFormController controller = loader.getController();
            controller.configurarDatos(repository, reparacionAEditar);

            Stage modalStage = new Stage();
            modalStage.setTitle(reparacionAEditar == null ? "Nueva Reparación" : "Editar Reparación");
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(tblReparaciones.getScene().getWindow());

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/cl/duoc/afinarte/css/style.css").toExternalForm());
            modalStage.setScene(scene);
            modalStage.setResizable(false);
            modalStage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                aplicarFiltrosYActualizarTabla();
            }
        } catch (IOException ex) {
            mostrarError("Error de Interfaz", "No se pudo abrir el formulario de reparación", ex.getMessage());
        }
    }

    @FXML
    private void handleNuevoPropietario() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/afinarte/view/propietario-form-view.fxml"));
            Parent root = loader.load();

            PropietarioFormController controller = loader.getController();
            controller.setRepository(repository);

            Stage modalStage = new Stage();
            modalStage.setTitle("Nuevo Propietario");
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(tblReparaciones.getScene().getWindow());

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/cl/duoc/afinarte/css/style.css").toExternalForm());
            modalStage.setScene(scene);
            modalStage.setResizable(false);
            modalStage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                mostrarInformacion("Propietario Registrado", "El propietario se guardó correctamente y ya está disponible al crear reparaciones.");
            }
        } catch (IOException ex) {
            mostrarError("Error de Interfaz", "No se pudo abrir el formulario de propietario", ex.getMessage());
        }
    }

    @FXML
    private void handleAvanzarEstado() {
        ReparacionInstrumento seleccionada = tblReparaciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAdvertencia("Selección Requerida", "Debe seleccionar una reparación de la tabla para avanzar su estado.");
            return;
        }
        try {
            repository.avanzarEstado(seleccionada);
            aplicarFiltrosYActualizarTabla();
        } catch (RuntimeException ex) {
            mostrarAdvertencia("Cambio de Estado", ex.getMessage());
        }
    }

    @FXML
    private void handleEliminar() {
        ReparacionInstrumento seleccionada = tblReparaciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAdvertencia("Selección Requerida", "Debe seleccionar una reparación de la tabla para eliminar.");
            return;
        }
        if ("Cerrado".equals(seleccionada.getEstado())) {
            mostrarAdvertencia("Operación No Permitida", "No se puede eliminar una reparación que ya se encuentra en estado Cerrado.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Eliminar reparación " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Esta acción eliminará el registro permanentemente de la base de datos.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminarReparacion(seleccionada);
                aplicarFiltrosYActualizarTabla();
            } catch (RuntimeException ex) {
                mostrarError("Error al Eliminar", "No se pudo eliminar la reparación", ex.getMessage());
            }
        }
    }

    @FXML
    private void handleLimpiarFiltros() {
        txtBusqueda.clear();
        cmbFiltroTipo.setValue("Todos");
        cmbFiltroEstado.setValue("Todos");
        aplicarFiltrosYActualizarTabla();
    }

    private void mostrarInformacion(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarAdvertencia(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarError(String titulo, String cabecera, String detalle) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(cabecera);
        alerta.setContentText(detalle);
        alerta.showAndWait();
    }
}
