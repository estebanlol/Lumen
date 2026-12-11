package com.example.lumen.controller;

import com.example.lumen.DAO.ClienteDao;
import com.example.lumen.interfaces.InterfaceDAOcliente;
import com.example.lumen.modelo.Cliente;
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

/**
 * Ventana 3: gestión de clientes.
 * Se abre desde el botón "Gestión de clientes" de la ventana 1;
 * permite buscar, agregar un cliente nuevo, elegir un cliente de la
 * tabla para editar su nombre, correo y teléfono (el RUT no se edita
 * una vez creado) o eliminarlo.
 */
public class ClientesController {

    private final InterfaceDAOcliente clienteDao = new ClienteDao();

    // La tabla muestra esta lista filtrada, no la original
    private final ObservableList<Cliente> datos = FXCollections.observableArrayList();
    private final FilteredList<Cliente> filtradas = new FilteredList<>(datos, p -> true);

    // Cliente de la fila seleccionada; null = nada seleccionado
    private Cliente clienteEditando;

    // true = formulario preparado para registrar un cliente nuevo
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
        // Fábricas de valor: cada columna lee lo que le corresponde del cliente
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colCorreo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCorreo()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNumero()));

        tablaClientes.setItems(filtradas);

        // Búsqueda en tiempo real por RUT, nombre o correo
        campoBusqueda.textProperty().addListener((obs, antes, ahora) ->
                filtradas.setPredicate(c -> coincide(c, ahora)));

        // Al elegir una fila se cargan sus datos en los campos
        tablaClientes.getSelectionModel().selectedItemProperty().addListener(
                (obs, antes, ahora) -> cargarCliente(ahora));

        mostrarTodo();
        mostrarInfo("Seleccione un cliente de la tabla para editarlo o eliminarlo.");
    }

    /** Carga la lista desde el DAO y la deja lista para filtrar. */
    private void mostrarTodo() {
        try {
            datos.setAll(clienteDao.mostrarTodo());
        } catch (Exception e) {
            datos.clear();
            mostrarError("No se pudieron cargar los clientes: " + e.getMessage());
        }
    }

    /**
     * Muestra en los campos al cliente seleccionado y habilita la edición
     * de nombre, correo y teléfono. Sin selección los campos se limpian
     * y deshabilitan (el RUT nunca se habilita: no se puede editar).
     * Cualquier selección cancela el modo "agregar".
     */
    private void cargarCliente(Cliente cliente) {
        clienteEditando = cliente;
        modoNuevo = false;
        btnGuardar.setText("Guardar cambios");
        boolean hay = cliente != null;

        txtRut.setDisable(true);   // el RUT no se edita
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

    /**
     * Botón "Agregar cliente": deja el formulario listo para registrar
     * un cliente nuevo (aquí sí se escribe el RUT) y cambia el botón
     * de guardar a "Agregar".
     */
    @FXML
    private void onAgregar() {
        // Primero se deselecciona (cargarCliente limpia y deshabilita)...
        tablaClientes.getSelectionModel().clearSelection();
        // ...y recién aquí se activa el modo nuevo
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

    /**
     * Botón "Guardar cambios" / "Agregar": valida los datos, pide
     * confirmación y crea o actualiza el cliente según el modo.
     */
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

    /** Modo nuevo: valida el RUT, confirma y crea el cliente en la BD. */
    private void agregarCliente(String nombre, String correo, String telefono) {
        String rut = requerido(txtRut, "El RUT");
        if (clienteDao.existeCliente(rut)) {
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
        clienteDao.crearCliente(nuevo);
        cargarCliente(null);   // limpia el formulario y vuelve al modo edición
        mostrarTodo();
        mostrarExito("Cliente " + nombre + " agregado.");
    }

    /** Modo edición: confirma y actualiza el cliente seleccionado. */
    private void actualizarCliente(String nombre, String correo, String telefono) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Guardar cambios");
        confirmacion.setHeaderText("¿Está seguro de guardar los cambios de " + nombre + "?");
        confirmacion.setContentText("Se actualizarán los datos del cliente.");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        // Copia con los datos nuevos: no se toca la lista hasta que la BD acepte
        Cliente actualizado = new Cliente(clienteEditando.getId(), clienteEditando.getRut(),
                nombre, correo, telefono);
        clienteDao.actualizarCliente(actualizado);
        tablaClientes.getSelectionModel().clearSelection();
        mostrarTodo();
        mostrarExito("Cliente " + nombre + " actualizado.");
    }

    /** Botón "Eliminar cliente": pide confirmación y la saca del DAO. */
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
            clienteDao.eliminarCliente(seleccionado.getId());
            tablaClientes.getSelectionModel().clearSelection();
            mostrarTodo();
            mostrarExito("Cliente " + seleccionado.getNombreCompleto() + " eliminado.");
        } catch (Exception e) {
            mostrarError("No se pudo eliminar el cliente: " + e.getMessage());
        }
    }

    /** Botón "Cerrar": cierra la ventana. */
    @FXML
    private void onCerrar() {
        Stage ventana = (Stage) btnCerrar.getScene().getWindow();
        ventana.close();
    }

    // ------------------------------- Utilidades -------------------------------

    /** ¿El texto buscado aparece en el RUT, el nombre o el correo? */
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

    // ------------------------------- Validaciones -------------------------------

    private String requerido(TextField campo, String etiqueta) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(etiqueta + " es obligatorio.");
        }
        return texto;
    }

    // ------------------------------- Mensajes -------------------------------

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
