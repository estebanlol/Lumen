package com.example.lumen.controller;

import com.example.lumen.modelo.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Ventana 1: vista principal con la tabla de sesiones,
 * la búsqueda en tiempo real y los botones Nuevo / Editar / Eliminar.
 */
public class PrincipalController {

    @FXML private TextField campoBusqueda;
    @FXML private TableView<Session> tablaSesiones;
    @FXML private TableColumn<Session, String> colCodigo;
    @FXML private TableColumn<Session, String> colTipo;
    @FXML private TableColumn<Session, String> colCliente;
    @FXML private TableColumn<Session, String> colEstado;
    @FXML private TableColumn<Session, String> colPrecio;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    @FXML
    private void initialize() {
        // TODO (cuando Session tenga getters):
        //   colCodigo.setCellValueFactory(c -> c.getValue().codigoProperty());
        //   colTipo.setCellValueFactory(...); colCliente...; colEstado...; colPrecio...
        //
        // TODO (cuando exista el DAO):
        //   ObservableList<Session> datos = FXCollections.observableArrayList(dao.mostrarTodo());
        //   FilteredList<Session> filtradas = new FilteredList<>(datos, p -> true);
        //   tablaSesiones.setItems(filtradas);
        //   campoBusqueda.textProperty().addListener((obs, a, b) ->
        //       filtradas.setPredicate(s -> coincide(s, b)));   // búsqueda en tiempo real
    }

    /** Botón "+ Nuevo": abre la ventana Registrar sesión. */
    @FXML
    private void onNuevo() {
        URL url = getClass().getResource("/com/example/lumen/view/registrar_sesion.fxml");
        if (url == null) {
            throw new IllegalStateException("No se encontró registrar_sesion.fxml en /com/example/lumen/view/");
        }
        try {
            FXMLLoader loader = new FXMLLoader(url);
            Parent raiz = loader.load();
            Stage ventana = new Stage();
            ventana.setTitle("Registrar sesión");
            ventana.setScene(new Scene(raiz, 740, 680));
            ventana.show();
        } catch (IOException e) {
            throw new RuntimeException("No se pudo abrir la ventana Registrar sesión", e);
        }
    }

    @FXML
    private void onEditar() {
        // TODO: cargar la sesión seleccionada en el formulario de Registrar sesión
    }

    @FXML
    private void onEliminar() {
        // TODO: pedir confirmación y llamar a dao.eliminar(sesionSeleccionada)
    }
}
