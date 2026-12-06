package com.example.lumen.controller;

import com.example.lumen.modelo.TipoCobertura;
import com.example.lumen.modelo.TipoFondo;
import com.example.lumen.modelo.TipoSesion;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

/**
 * Ventana 2: Registrar sesión (cliente + sesión + datos propios del tipo).
 * Esta clase ya implementa el comportamiento de la interfaz:
 *  - los datos del cliente solo se habilitan con "Registrar nuevo cliente";
 *  - los campos propios cambian según el tipo de sesión elegido.
 */
public class RegistrarSesionController {

    // ---------------------------- Cliente ----------------------------
    // TODO: cambiar a ComboBox<Cliente> cuando la clase Cliente esté completa
    @FXML private ComboBox<Object> comboCliente;
    @FXML private CheckBox chkNuevoCliente;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;
    @FXML private Label ayudaCliente;

    // ---------------------------- Sesión ------------------------------
    @FXML private ComboBox<TipoSesion> comboTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtLugar;
    @FXML private DatePicker dateFecha;
    @FXML private TextField txtDuracion;

    // --------------------- Datos propios del tipo --------------------
    @FXML private TextField txtPersonas;
    @FXML private ComboBox<TipoFondo> comboFondo;
    @FXML private TextField txtInvitados;
    @FXML private TextField txtFotografos;
    @FXML private TextField txtAsistentes;
    @FXML private ComboBox<TipoCobertura> comboCobertura;

    // ---------------------------- Acciones ---------------------------
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    @FXML
    private void initialize() {
        configurarCliente();
        configurarCombos();
        configurarTipo();
    }

    /** Marcar "Registrar nuevo cliente" habilita RUT, nombre, correo y teléfono. */
    private void configurarCliente() {
        chkNuevoCliente.selectedProperty().addListener((obs, antes, ahora) -> {
            boolean nuevo = ahora;
            txtRut.setDisable(!nuevo);
            txtNombre.setDisable(!nuevo);
            txtCorreo.setDisable(!nuevo);
            txtTelefono.setDisable(!nuevo);
            comboCliente.setDisable(nuevo);
            ayudaCliente.setText(nuevo
                    ? "Complete los datos del nuevo cliente."
                    : "Los datos del cliente se habilitan solo al marcar Registrar nuevo cliente.");
        });
    }

    /** Combos con los enums: muestran la etiqueta bonita, guardan el enum. */
    private void configurarCombos() {
        comboTipo.getItems().setAll(TipoSesion.values());
        comboTipo.setConverter(new StringConverter<>() {
            @Override public String toString(TipoSesion t) { return t == null ? "" : t.getEtiqueta(); }
            @Override public TipoSesion fromString(String s) { return TipoSesion.desdeTexto(s); }
        });

        comboFondo.getItems().setAll(TipoFondo.values());
        comboFondo.setConverter(new StringConverter<>() {
            @Override public String toString(TipoFondo f) { return f == null ? "" : f.getEtiqueta(); }
            @Override public TipoFondo fromString(String s) { return TipoFondo.desdeTexto(s); }
        });

        comboCobertura.getItems().setAll(TipoCobertura.values());
        comboCobertura.setConverter(new StringConverter<>() {
            @Override public String toString(TipoCobertura c) { return c == null ? "" : c.getEtiqueta(); }
            @Override public TipoCobertura fromString(String s) { return TipoCobertura.desdeTexto(s); }
        });
    }

    /** Solo se habilitan los campos del tipo elegido (como en la captura). */
    private void configurarTipo() {
        comboTipo.valueProperty().addListener((obs, antes, ahora) -> aplicarTipo(ahora));
        aplicarTipo(TipoSesion.RETRATO);
    }

    private void aplicarTipo(TipoSesion tipo) {
        if (tipo == null) {
            return;
        }
        boolean esRetrato = tipo == TipoSesion.RETRATO;
        boolean esBoda = tipo == TipoSesion.BODA;
        boolean esEvento = tipo == TipoSesion.EVENTO_CORPORATIVO;

        txtPersonas.setDisable(!esRetrato);
        comboFondo.setDisable(!esRetrato);

        txtInvitados.setDisable(!esBoda);
        txtFotografos.setDisable(!esBoda);

        txtAsistentes.setDisable(!esEvento);
        comboCobertura.setDisable(!esEvento);
    }

    @FXML
    private void onGuardar() {
        // TODO (cuando existan GestorSesiones y los DAO):
        //   validar rangos -> construir la subclase con SesionFactory
        //   -> asignar el código único -> dao.agregar(sesion) -> volver a la ventana 1
    }

    @FXML
    private void onCancelar() {
        Stage ventana = (Stage) btnCancelar.getScene().getWindow();
        ventana.close();
    }
}
