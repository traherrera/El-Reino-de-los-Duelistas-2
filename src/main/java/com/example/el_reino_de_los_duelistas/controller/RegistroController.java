package com.example.el_reino_de_los_duelistas.controller;

import com.example.el_reino_de_los_duelistas.dao.PersistenciaException;
import com.example.el_reino_de_los_duelistas.model.CartaColeccionable;
import com.example.el_reino_de_los_duelistas.model.CartaGradeada;
import com.example.el_reino_de_los_duelistas.model.CartaIndividual;
import com.example.el_reino_de_los_duelistas.model.ProductoSellado;
import com.example.el_reino_de_los_duelistas.model.Proveedor;
import com.example.el_reino_de_los_duelistas.repository.CatalogoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class RegistroController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtSku;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cbFranquicia;
    @FXML private ComboBox<String> cbIdioma;
    @FXML private TextField txtPrecioBase;
    @FXML private ComboBox<String> cbEstado;
    @FXML private TextField txtDescuento;
    @FXML private ComboBox<Proveedor> cbProveedor;

    @FXML private ComboBox<String> cbCondicion;
    @FXML private ComboBox<String> cbAcabado;
    @FXML private ComboBox<String> cbFormato;
    @FXML private TextField txtCantidadCartas;
    @FXML private ComboBox<String> cbCertificadora;
    @FXML private TextField txtCalificacion;

    @FXML private TextField txtProvRut;
    @FXML private TextField txtProvNombre;
    @FXML private TextField txtProvCorreo;
    @FXML private TextField txtProvTelefono;

    @FXML private Button btnGuardar;
    @FXML private Button btnCerrar;
    @FXML private Label lblMensajeForm;

    private CatalogoRepository repository;
    private CartaColeccionable cartaEnEdicion;
    private boolean guardadoExitoso;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(
                CartaIndividual.TIPO, ProductoSellado.TIPO, CartaGradeada.TIPO));
        cbTipo.valueProperty().addListener((obs, oldV, newV) -> actualizarCamposPorTipo());

        cbFranquicia.setItems(FXCollections.observableArrayList(
                "Magic", "Pokémon", "Yu-Gi-Oh!"));
        cbIdioma.setItems(FXCollections.observableArrayList(
                "Español", "Inglés", "Japonés"));
        cbEstado.setItems(FXCollections.observableArrayList(
                "En revisión", "Disponible", "Reservada", "Vendida"));

        cbCondicion.setItems(FXCollections.observableArrayList(
                "Nueva", "Casi nueva", "Usada", "Dañada"));
        cbAcabado.setItems(FXCollections.observableArrayList(
                "Normal", "Especial", "Full Art"));
        cbFormato.setItems(FXCollections.observableArrayList(
                "Sobre individual", "Mazo preconstruido", "Caja de sobres"));
        cbCertificadora.setItems(FXCollections.observableArrayList(
                "PSA", "Beckett", "CGC"));

        cbEstado.setValue("En revisión");
        txtDescuento.setText("0");
        actualizarCamposPorTipo();
    }

    public void configurar(CatalogoRepository repository, CartaColeccionable cartaEditar) {
        this.repository = repository;
        this.cartaEnEdicion = cartaEditar;
        cargarProveedores();

        if (cartaEditar != null) {
            lblTitulo.setText("Editar Ítem");
            btnGuardar.setText("Guardar cambios");
            cbTipo.setValue(cartaEditar.getTipo());
            cbTipo.setDisable(true);
            txtSku.setText(cartaEditar.getCodigoSku());
            txtSku.setDisable(true);
            txtNombre.setText(cartaEditar.getNombre());
            cbFranquicia.setValue(cartaEditar.getFranquicia());
            cbIdioma.setValue(cartaEditar.getIdioma());
            txtPrecioBase.setText(String.valueOf((int) cartaEditar.getPrecioBase()));
            cbEstado.setValue(cartaEditar.getEstado());
            txtDescuento.setText(String.valueOf(cartaEditar.getPorcentajeDescuento()));

            if (cartaEditar.getProveedor() != null) {
                for (Proveedor p : cbProveedor.getItems()) {
                    if (p.getId() == cartaEditar.getProveedor().getId()) {
                        cbProveedor.setValue(p);
                        break;
                    }
                }
            }

            if (cartaEditar instanceof CartaIndividual ind) {
                cbCondicion.setValue(ind.getCondicionFisica());
                cbAcabado.setValue(ind.getAcabado());
            } else if (cartaEditar instanceof ProductoSellado sell) {
                cbFormato.setValue(sell.getFormato());
                txtCantidadCartas.setText(String.valueOf(sell.getCantidadCartas()));
            } else if (cartaEditar instanceof CartaGradeada grad) {
                cbCertificadora.setValue(grad.getEmpresaCertificadora());
                txtCalificacion.setText(String.valueOf(grad.getCalificacion()));
            }
            actualizarCamposPorTipo();
        }
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    @FXML
    private void onGuardarProveedor() {
        try {
            Proveedor prov = new Proveedor(
                    txtProvRut.getText(),
                    txtProvNombre.getText(),
                    txtProvCorreo.getText(),
                    txtProvTelefono.getText()
            );
            repository.registrarProveedor(prov);
            cargarProveedores();
            for (Proveedor p : cbProveedor.getItems()) {
                if (p.getId() == prov.getId()) {
                    cbProveedor.setValue(p);
                    break;
                }
            }
            txtProvRut.clear();
            txtProvNombre.clear();
            txtProvCorreo.clear();
            txtProvTelefono.clear();
            mostrarMensaje("Proveedor agregado.", false);
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onGuardar() {
        try {
            CartaColeccionable carta = crearCarta();
            if (cartaEnEdicion == null) {
                repository.registrarCarta(carta);
            } else {
                carta.setId(cartaEnEdicion.getId());
                repository.actualizarCarta(carta);
            }
            guardadoExitoso = true;
            cerrar();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onCerrar() {
        cerrar();
    }

    private void cargarProveedores() {
        try {
            cbProveedor.setItems(FXCollections.observableArrayList(repository.listarProveedores()));
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    private CartaColeccionable crearCarta() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona un tipo de ítem.");
        }

        double precioBase = leerDouble(txtPrecioBase.getText(), "Precio base inválido.");
        Proveedor prov = cbProveedor.getValue();

        CartaColeccionable carta;
        if (CartaIndividual.TIPO.equals(tipo)) {
            carta = new CartaIndividual(
                    txtSku.getText(),
                    txtNombre.getText(),
                    cbFranquicia.getValue(),
                    cbIdioma.getValue(),
                    precioBase,
                    cbEstado.getValue(),
                    prov,
                    cbCondicion.getValue(),
                    cbAcabado.getValue()
            );
        } else if (ProductoSellado.TIPO.equals(tipo)) {
            int cant = leerInt(txtCantidadCartas.getText(), "Cantidad de cartas inválida (5 a 360).");
            carta = new ProductoSellado(
                    txtSku.getText(),
                    txtNombre.getText(),
                    cbFranquicia.getValue(),
                    cbIdioma.getValue(),
                    precioBase,
                    cbEstado.getValue(),
                    prov,
                    cbFormato.getValue(),
                    cant
            );
        } else if (CartaGradeada.TIPO.equals(tipo)) {
            int calif = leerInt(txtCalificacion.getText(), "Calificación inválida (1 a 10).");
            carta = new CartaGradeada(
                    txtSku.getText(),
                    txtNombre.getText(),
                    cbFranquicia.getValue(),
                    cbIdioma.getValue(),
                    precioBase,
                    cbEstado.getValue(),
                    prov,
                    cbCertificadora.getValue(),
                    calif
            );
        } else {
            throw new IllegalArgumentException("Tipo no reconocido.");
        }

        if (txtDescuento.getText() != null && !txtDescuento.getText().trim().isEmpty()) {
            carta.aplicarDescuentoPromocional(leerDouble(txtDescuento.getText(), "Descuento inválido."));
        }
        return carta;
    }

    private void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        boolean esInd = CartaIndividual.TIPO.equals(tipo);
        boolean esSell = ProductoSellado.TIPO.equals(tipo);
        boolean esGrad = CartaGradeada.TIPO.equals(tipo);

        cbCondicion.setDisable(!esInd);
        cbAcabado.setDisable(!esInd);

        cbFormato.setDisable(!esSell);
        txtCantidadCartas.setDisable(!esSell);

        cbCertificadora.setDisable(!esGrad);
        txtCalificacion.setDisable(!esGrad);
    }

    private int leerInt(String valor, String msg) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(msg);
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(msg);
        }
    }

    private double leerDouble(String valor, String msg) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(msg);
        }
        try {
            return Double.parseDouble(valor.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(msg);
        }
    }

    private void mostrarMensaje(String texto, boolean esError) {
        lblMensajeForm.getStyleClass().removeAll("mensaje-error", "mensaje-ok");
        lblMensajeForm.getStyleClass().add(esError ? "mensaje-error" : "mensaje-ok");
        lblMensajeForm.setText(texto);
    }

    private void cerrar() {
        Stage stage = (Stage) btnCerrar.getScene().getWindow();
        stage.close();
    }
}