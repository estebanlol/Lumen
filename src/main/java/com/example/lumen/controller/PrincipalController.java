package com.example.lumen.controller;

import com.example.lumen.DAO.SessionDao;
import com.example.lumen.interfaces.InterfaceDao;
import com.example.lumen.modelo.Boda;
import com.example.lumen.modelo.Corporativo;
import com.example.lumen.modelo.Retrato;
import com.example.lumen.modelo.Sesion;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Locale;
import java.util.Optional;

/**
 * Ventana 1: vista principal con la tabla de sesiones,
 * la búsqueda en tiempo real y los botones Nuevo / Editar / Eliminar.
 */
public class PrincipalController {

    private static final Locale LOCALE_CL = Locale.of("es", "CL");

    private InterfaceDao interfaceDao = new SessionDao();

    // La tabla muestra esta lista filtrada, no la original
    private final ObservableList<Sesion> datos = FXCollections.observableArrayList();
    private final FilteredList<Sesion> filtradas = new FilteredList<>(datos, p -> true);

    @FXML private Label lblMensaje;
    @FXML private TextField campoBusqueda;
    @FXML private TableView<Sesion> tablaSesiones;
    @FXML private TableColumn<Sesion, String> colCodigo;
    @FXML private TableColumn<Sesion, String> colTipo;
    @FXML private TableColumn<Sesion, String> colCliente;
    @FXML private TableColumn<Sesion, String> colEstado;
    @FXML private TableColumn<Sesion, String> colPrecio;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnGestionClientes;

    @FXML
    private void initialize() {
        // Fábricas de valor: cada columna lee lo que le corresponde de la sesión
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(tipoDe(c.getValue())));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(nombreCliente(c.getValue())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(estadoDe(c.getValue())));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(formatearCosto(c.getValue().calcularValor())));

        tablaSesiones.setItems(filtradas);

        // Búsqueda en tiempo real por código, tipo o cliente
        campoBusqueda.textProperty().addListener((obs, antes, ahora) ->
                filtradas.setPredicate(s -> coincide(s, ahora)));

        mostrarTodo();
        mostrarInfo("Presione + Nuevo para registrar una sesión.");
    }

    /** Carga la lista desde el DAO y la deja lista para filtrar. */
    @FXML
    private void mostrarTodo() {
        if (!hayDao()) {
            datos.clear();
            return;
        }
        try {
            datos.setAll(interfaceDao.mostrarTodo());
        } catch (Exception e) {
            datos.clear();
            mostrarError("No se pudieron cargar las sesiones: " + e.getMessage());
        }
    }

    private boolean hayDao() {
        if (interfaceDao == null) {
            mostrarError("No hay una implementación de DAO disponible.");
            return false;
        }
        return true;
    }

    /** Botón "+ Nuevo": abre la ventana Registrar sesión vacía. */
    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    /** Botón "Editar": abre la ventana con la sesión seleccionada cargada. */
    @FXML
    private void onEditar() {
        Sesion seleccionada = tablaSesiones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarInfo("Seleccione una sesión de la tabla para editarla.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    /** Botón "Eliminar": pide confirmación y la saca del DAO. */
    @FXML
    private void onEliminar() {
        Sesion seleccionada = tablaSesiones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarInfo("Seleccione una sesión de la tabla para eliminarla.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar sesión");
        confirmacion.setHeaderText("¿Eliminar " + describir(seleccionada) + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }
        try {
            interfaceDao.eliminar(seleccionada.getId());
            mostrarTodo();
            mostrarExito("Sesión " + describir(seleccionada) + " eliminada.");
        } catch (Exception e) {
            mostrarError("No se pudo eliminar: " + e.getMessage());
        }
    }

    /**
     * Botón "Gestión de clientes": abre la ventana con la lista de clientes
     * para editarlos o eliminarlos.
     */
    @FXML
    private void onGestionClientes() {
        abrirGestionClientes();
    }

    /**
     * Abre la ventana 3 (gestión de clientes).
     * Se refresca la tabla al cerrarla.
     */
    private void abrirGestionClientes() {
        URL url = getClass().getResource("/com/example/lumen/view/clientes.fxml");
        if (url == null) {
            throw new IllegalStateException("No se encontró clientes.fxml en /com/example/lumen/view/");
        }
        try {
            FXMLLoader loader = new FXMLLoader(url);
            Parent raiz = loader.load();
            Stage ventana = new Stage();
            ventana.setTitle("Gestión de clientes");
            ventana.setScene(new Scene(raiz, 720, 560));
            ventana.setOnHidden(e -> mostrarTodo());  // refresca al volver
            ventana.show();
        } catch (IOException e) {
            throw new RuntimeException("No se pudo abrir la ventana de gestión de clientes", e);
        }
    }

    /**
     * Abre la ventana 2. Si se pasa una sesión es modo edición
     * (se recarga la tabla al cerrar la ventana).
     */
    private void abrirFormulario(Sesion sesion) {
        URL url = getClass().getResource("/com/example/lumen/view/registrar_sesion.fxml");
        if (url == null) {
            throw new IllegalStateException("No se encontró registrar_sesion.fxml en /com/example/lumen/view/");
        }
        try {
            FXMLLoader loader = new FXMLLoader(url);
            Parent raiz = loader.load();
            RegistrarSesionController controlador = loader.getController();
            if (sesion != null) {
                controlador.cargarSesion(sesion);
            }
            Stage ventana = new Stage();
            ventana.setTitle(sesion == null
                    ? "Registrar sesión"
                    : "Editar sesión " + describir(sesion));
            ventana.setScene(new Scene(raiz, 760, 740));
            ventana.setOnHidden(e -> {
                mostrarTodo();
                String exito = controlador.getMensajeExito();
                if (exito != null) {
                    mostrarExito(exito);
                }
            });  // refresca la tabla y muestra el resultado al volver
            ventana.show();
        } catch (IOException e) {
            throw new RuntimeException("No se pudo abrir la ventana Registrar sesión", e);
        }
    }

    // ------------------------------- Utilidades -------------------------------

    /** RET-0123 (Retrato) */
    private String describir(Sesion sesion) {
        return sesion.getCodigo() + " (" + tipoDe(sesion) + ")";
    }

    private String tipoDe(Sesion sesion) {
        if (sesion instanceof Retrato) {
            return "Retrato";
        }
        if (sesion instanceof Boda) {
            return "Boda";
        }
        if (sesion instanceof Corporativo) {
            return "Evento corporativo";
        }
        return "";
    }

    private String nombreCliente(Sesion sesion) {
        return sesion.getCliente() == null ? "" : sesion.getCliente().getNombreCompleto();
    }

    private String estadoDe(Sesion sesion) {
        return sesion.getEstado() == null ? "" : sesion.getEstado().getEtiqueta();
    }

    private boolean coincide(Sesion sesion, String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase();
        String codigo = sesion.getCodigo() == null ? "" : sesion.getCodigo().toLowerCase();
        String cliente = nombreCliente(sesion).toLowerCase();
        return codigo.contains(buscado)
                || cliente.contains(buscado)
                || tipoDe(sesion).toLowerCase().contains(buscado);
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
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
