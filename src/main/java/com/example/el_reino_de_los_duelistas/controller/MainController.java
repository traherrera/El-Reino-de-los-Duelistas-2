package com.example.el_reino_de_los_duelistas.controller;

import com.example.el_reino_de_los_duelistas.dao.CartaColeccionableDAOImpl;
import com.example.el_reino_de_los_duelistas.dao.PersistenciaException;
import com.example.el_reino_de_los_duelistas.model.CartaColeccionable;
import com.example.el_reino_de_los_duelistas.repository.CatalogoRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    private final CatalogoRepository repository = new CatalogoRepository(new CartaColeccionableDAOImpl());
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TextField txtBuscar;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    @FXML private TableView<CartaColeccionable> tabla;
    @FXML private TableColumn<CartaColeccionable, Integer> colId;
    @FXML private TableColumn<CartaColeccionable, String> colSku;
    @FXML private TableColumn<CartaColeccionable, String> colTipo;
    @FXML private TableColumn<CartaColeccionable, String> colNombre;
    @FXML private TableColumn<CartaColeccionable, String> colFranquicia;
    @FXML private TableColumn<CartaColeccionable, String> colEstado;
    @FXML private TableColumn<CartaColeccionable, String> colProveedor;
    @FXML private TableColumn<CartaColeccionable, String> colPrecioFinal;

    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colSku.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoSku()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colFranquicia.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFranquicia()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colProveedor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProveedor().getNombreCompleto()));
        colPrecioFinal.setCellValueFactory(c ->
                new SimpleStringProperty(formatearMoneda(c.getValue().calcularPrecioFinal())));

        tabla.setPlaceholder(new Label("No hay cartas registradas en El Reino de los Duelistas."));

        if (txtBuscar != null) {
            txtBuscar.textProperty().addListener((obs, anterior, actual) -> cargarTabla());
        }

        cargarTabla();
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        CartaColeccionable seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una carta de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminar() {
        CartaColeccionable seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una carta de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el ítem seleccionado?");
        confirmacion.setContentText("Se eliminará " + describir(seleccionada) + " del catálogo.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (!respuesta.isPresent() || respuesta.get() != ButtonType.OK) {
            mostrarInfo("Eliminación cancelada.");
            return;
        }

        try {
            repository.eliminarCarta(seleccionada.getId());
            cargarTabla();
            mostrarExito(describir(seleccionada) + " eliminada del catálogo.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void abrirFormulario(CartaColeccionable cartaEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/el_reino_de_los_duelistas/registro-view.fxml"));
            Scene scene = new Scene(loader.load(), 760, 560);
            aplicarEstilos(scene);

            RegistroController controller = loader.getController();
            controller.configurar(repository, cartaEditar);

            Stage stage = new Stage();
            stage.setTitle(cartaEditar == null ? "Registrar Ítem" : "Editar Ítem");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarTabla();
                mostrarExito(cartaEditar == null
                        ? "Ítem registrado correctamente en el catálogo."
                        : "Ítem actualizado correctamente en el catálogo.");
            }
        } catch (IOException e) {
            e.printStackTrace();
            mostrarError("No fue posible abrir la ventana de registro.");
        }
    }

    private void cargarTabla() {
        try {
            String criterio = txtBuscar != null ? txtBuscar.getText() : "";
            tabla.setItems(FXCollections.observableArrayList(repository.buscar(criterio)));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer el catálogo: " + e.getMessage());
        }
    }

    private void aplicarEstilos(Scene scene) {
        URL cssUrl = getClass().getResource("/com/example/el_reino_de_los_duelistas/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    private String describir(CartaColeccionable carta) {
        return "[" + carta.getCodigoSku() + "] " + carta.getNombre() + " (" + carta.getTipo() + ")";
    }

    private String formatearMoneda(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-ok");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-info");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-error");
    }

    private void mostrarMensaje(String mensaje, String claseEstilo) {
        if (lblMensaje != null) {
            lblMensaje.getStyleClass().removeAll("mensaje-ok", "mensaje-info", "mensaje-error");
            lblMensaje.getStyleClass().add(claseEstilo);
            lblMensaje.setText(mensaje);
        }
    }
}