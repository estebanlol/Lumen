package com.example.lumen.controller;

import com.example.lumen.Repositorios;
import com.example.lumen.modelo.Cliente;
import com.example.lumen.repository.ClienteRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.Optional;

public class ClientesController {

    private final ClienteRepository clienteRepo = Repositorios.clientes();

    private final ObservableList<Cliente> datos = FXCollections.observableArrayList();
    private final FilteredList<Cliente> filtradas = new FilteredList<>(datos, p -> true);

    private Cliente clienteEditando;

    private boolean modoNuevo = false;

    @FXML private Label lblMensaje;
    @FXML private TextField campoBusqueda;
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colCorreo;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;
    @FXML private Button btnAgregar;
    @FXML private Button btnGuardar;
    @FXML private Button btnEliminar;
    @FXML private Button btnCerrar;

    @FXML
    private void initialize() {
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colCorreo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCorreo()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNumero()));

        tablaClientes.setItems(filtradas);

        campoBusqueda.textProperty().addListener((obs, antes, ahora) ->
                filtradas.setPredicate(c -> coincide(c, ahora)));

        tablaClientes.getSelectionModel().selectedItemProperty().addListener(
                (obs, antes, ahora) -> cargarCliente(ahora));

        mostrarTodo();
        mostrarInfo("Seleccione un cliente de la tabla para editarlo o eliminarlo.");
    }

    private void mostrarTodo() {
        try {
            datos.setAll(clienteRepo.mostrarTodo());
        } catch (Exception e) {
            datos.clear();
            mostrarError("No se pudieron cargar los clientes: " + e.getMessage());
        }
    }

    private void cargarCliente(Cliente cliente) {
        clienteEditando = cliente;
        modoNuevo = false;
        btnGuardar.setText("Guardar cambios");
        boolean hay = cliente != null;

        txtRut.setDisable(true);
        txtNombre.setDisable(!hay);
        txtCorreo.setDisable(!hay);
        txtTelefono.setDisable(!hay);
        btnGuardar.setDisable(!hay);

        if (hay) {
            txtRut.setText(cliente.getRut());
            txtNombre.setText(cliente.getNombreCompleto());
            txtCorreo.setText(cliente.getCorreo());
            txtTelefono.setText(cliente.getNumero());
        } else {
            txtRut.clear();
            txtNombre.clear();
            txtCorreo.clear();
            txtTelefono.clear();
        }
    }

    @FXML
    private void onAgregar() {
        tablaClientes.getSelectionModel().clearSelection();
        modoNuevo = true;
        txtRut.setDisable(false);
        txtNombre.setDisable(false);
        txtCorreo.setDisable(false);
        txtTelefono.setDisable(false);
        btnGuardar.setDisable(false);
        btnGuardar.setText("Agregar");
        txtRut.requestFocus();
        mostrarInfo("Complete los datos del nuevo cliente y presione Agregar.");
    }

    @FXML
    private void onGuardar() {
        if (!modoNuevo && clienteEditando == null) {
            mostrarInfo("Seleccione un cliente de la tabla para editarlo.");
            return;
        }
        try {
            String nombre = requerido(txtNombre, "El nombre completo");
            String correo = requerido(txtCorreo, "El correo");
            if (!correo.matches("[\\w.+-]+@[\\w-]+\\.[\\w.]+")) {
                throw new IllegalArgumentException("El correo no tiene un formato válido.");
            }
            String telefono = requerido(txtTelefono, "El teléfono");
            if (!telefono.matches("\\d{9}")) {
                throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
            }

            if (modoNuevo) {
                agregarCliente(nombre, correo, telefono);
            } else {
                actualizarCliente(nombre, correo, telefono);
            }
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (Exception e) {
            mostrarError("No se pudo guardar: " + e.getMessage());
        }
    }

    private void agregarCliente(String nombre, String correo, String telefono) {
        String rut = requerido(txtRut, "El RUT");
        if (clienteRepo.existeCliente(rut)) {
            throw new IllegalArgumentException("Ya existe un cliente con el RUT " + rut + ".");
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Agregar cliente");
        confirmacion.setHeaderText("¿Está seguro de agregar a " + nombre + "?");
        confirmacion.setContentText("Se guardarán los datos del nuevo cliente.");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        Cliente nuevo = new Cliente(0, rut, nombre, correo, telefono);
        clienteRepo.crearCliente(nuevo);
        cargarCliente(null);
        mostrarTodo();
        mostrarExito("Cliente " + nombre + " agregado.");
    }

    private void actualizarCliente(String nombre, String correo, String telefono) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Guardar cambios");
        confirmacion.setHeaderText("¿Está seguro de guardar los cambios de " + nombre + "?");
        confirmacion.setContentText("Se actualizarán los datos del cliente.");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        Cliente actualizado = new Cliente(clienteEditando.getId(), clienteEditando.getRut(),
                nombre, correo, telefono);
        clienteRepo.actualizarCliente(actualizado);
        tablaClientes.getSelectionModel().clearSelection();
        mostrarTodo();
        mostrarExito("Cliente " + nombre + " actualizado.");
    }

    @FXML
    private void onEliminar() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarInfo("Seleccione un cliente de la tabla para eliminarlo.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar cliente");
        confirmacion.setHeaderText("¿Eliminar " + seleccionado.getNombreCompleto() + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer. "
                + "Si el cliente tiene sesiones registradas, no se podrá eliminar.");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }
        try {
            clienteRepo.eliminarCliente(seleccionado.getId());
            tablaClientes.getSelectionModel().clearSelection();
            mostrarTodo();
            mostrarExito("Cliente " + seleccionado.getNombreCompleto() + " eliminado.");
        } catch (Exception e) {
            mostrarError("No se pudo eliminar el cliente: " + e.getMessage());
        }
    }

    @FXML
    private void onCerrar() {
        Stage ventana = (Stage) btnCerrar.getScene().getWindow();
        ventana.close();
    }

    private boolean coincide(Cliente cliente, String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase();
        String rut = cliente.getRut() == null ? "" : cliente.getRut().toLowerCase();
        String nombre = cliente.getNombreCompleto() == null ? ""
                : cliente.getNombreCompleto().toLowerCase();
        String correo = cliente.getCorreo() == null ? "" : cliente.getCorreo().toLowerCase();
        return rut.contains(buscado)
                || nombre.contains(buscado)
                || correo.contains(buscado);
    }

    private String requerido(TextField campo, String etiqueta) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(etiqueta + " es obligatorio.");
        }
        return texto;
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto
                + "; -fx-background-radius: 5; -fx-border-radius: 5;");
        lblMensaje.setText(mensaje);
    }
}
