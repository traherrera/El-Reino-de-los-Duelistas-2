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

    @FXML private Label lblTituloForm;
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
    @FXML private Button btnGuardarProveedor;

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
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cbFranquicia.setItems(FXCollections.observableArrayList(CartaColeccionable.FRANQUICIAS_VALIDAS));
        cbIdioma.setItems(FXCollections.observableArrayList(CartaColeccionable.IDIOMAS_VALIDOS));
        cbEstado.setItems(FXCollections.observableArrayList(CartaColeccionable.ESTADOS_VALIDOS));

        cbCondicion.setItems(FXCollections.observableArrayList(CartaIndividual.CONDICIONES_VALIDAS));
        cbAcabado.setItems(FXCollections.observableArrayList(CartaIndividual.ACABADOS_VALIDOS));
        cbFormato.setItems(FXCollections.observableArrayList(ProductoSellado.FORMATOS_VALIDOS));
        cbCertificadora.setItems(FXCollections.observableArrayList(CartaGradeada.CERTIFICADORAS_VALIDAS));

        cbEstado.setValue(CartaColeccionable.ESTADOS_VALIDOS.get(0));
        txtDescuento.setText("0");
        actualizarCamposPorTipo();
    }

    public void configurar(CatalogoRepository repository, CartaColeccionable cartaEditar) {
        this.repository = repository;
        this.cartaEnEdicion = cartaEditar;
        cargarProveedores();

        if (cartaEditar != null) {
            lblTituloForm.setText("Editar Ítem del Catálogo");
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

            if (cartaEditar instanceof CartaIndividual) {
                CartaIndividual ind = (CartaIndividual) cartaEditar;
                cbCondicion.setValue(ind.getCondicionFisica());
                cbAcabado.setValue(ind.getAcabado());
            } else if (cartaEditar instanceof ProductoSellado) {
                ProductoSellado sellado = (ProductoSellado) cartaEditar;
                cbFormato.setValue(sellado.getFormato());
                txtCantidadCartas.setText(String.valueOf(sellado.getCantidadCartas()));
            } else if (cartaEditar instanceof CartaGradeada) {
                CartaGradeada gradeada = (CartaGradeada) cartaEditar;
                cbCertificadora.setValue(gradeada.getEmpresaCertificadora());
                txtCalificacion.setText(String.valueOf(gradeada.getCalificacion()));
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
            Proveedor nuevo = new Proveedor(
                    txtProvRut.getText(),
                    txtProvNombre.getText(),
                    txtProvCorreo.getText(),
                    txtProvTelefono.getText()
            );
            repository.registrarProveedor(nuevo);
            cargarProveedores();
            for (Proveedor p : cbProveedor.getItems()) {
                if (p.getId() == nuevo.getId()) {
                    cbProveedor.setValue(p);
                    break;
                }
            }
            txtProvRut.clear();
            txtProvNombre.clear();
            txtProvCorreo.clear();
            txtProvTelefono.clear();
            mostrarMensaje("Proveedor registrado y seleccionado.", false);
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onGuardar() {
        try {
            CartaColeccionable carta = crearCartaDesdeFormulario();
            if (cartaEnEdicion == null) {
                repository.registrarCarta(carta);
            } else {
                carta.setId(cartaEnEdicion.getId());
                repository.actualizarCarta(carta);
            }
            guardadoExitoso = true;
            cerrarVentana();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onCerrar() {
        cerrarVentana();
    }

    private void cargarProveedores() {
        try {
            cbProveedor.setItems(FXCollections.observableArrayList(repository.listarProveedores()));
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    private CartaColeccionable crearCartaDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona la categoría del producto.");
        }

        String sku = txtSku.getText();
        String nombre = txtNombre.getText();
        String franquicia = cbFranquicia.getValue();
        String idioma = cbIdioma.getValue();
        double precioBase = leerDecimal(txtPrecioBase.getText(), "El precio base debe ser un número válido.");
        String estado = cbEstado.getValue();
        Proveedor proveedor = cbProveedor.getValue();

        CartaColeccionable carta;
        if (CartaIndividual.TIPO.equals(tipo)) {
            carta = new CartaIndividual(sku, nombre, franquicia, idioma, precioBase, estado, proveedor,
                    cbCondicion.getValue(), cbAcabado.getValue());
        } else if (ProductoSellado.TIPO.equals(tipo)) {
            int cantCartas = leerEntero(txtCantidadCartas.getText(), "La cantidad de cartas (5 a 360) debe ser un entero.");
            carta = new ProductoSellado(sku, nombre, franquicia, idioma, precioBase, estado, proveedor,
                    cbFormato.getValue(), cantCartas);
        } else if (CartaGradeada.TIPO.equals(tipo)) {
            int calificacion = leerEntero(txtCalificacion.getText(), "La calificación (1 a 10) debe ser un entero.");
            carta = new CartaGradeada(sku, nombre, franquicia, idioma, precioBase, estado, proveedor,
                    cbCertificadora.getValue(), calificacion);
        } else {
            throw new IllegalArgumentException("Categoría no reconocida.");
        }

        if (txtDescuento.getText() != null && !txtDescuento.getText().trim().isEmpty()) {
            double desc = leerDecimal(txtDescuento.getText(), "El descuento promocional debe ser numérico.");
            carta.aplicarDescuentoPromocional(desc);
        }
        return carta;
    }

    private void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        boolean esIndividual = CartaIndividual.TIPO.equals(tipo);
        boolean esSellado = ProductoSellado.TIPO.equals(tipo);
        boolean esGradeada = CartaGradeada.TIPO.equals(tipo);

        cbCondicion.setDisable(!esIndividual);
        cbAcabado.setDisable(!esIndividual);

        cbFormato.setDisable(!esSellado);
        txtCantidadCartas.setDisable(!esSellado);

        cbCertificadora.setDisable(!esGradeada);
        txtCalificacion.setDisable(!esGradeada);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void mostrarMensaje(String texto, boolean esError) {
        lblMensajeForm.setVisible(true);
        lblMensajeForm.setManaged(true);
        lblMensajeForm.getStyleClass().removeAll("mensaje-error", "mensaje-ok");
        lblMensajeForm.getStyleClass().add(esError ? "mensaje-error" : "mensaje-ok");
        lblMensajeForm.setText(texto);
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCerrar.getScene().getWindow();
        stage.close();
    }
}