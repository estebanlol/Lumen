package com.example.lumen.controller;

import com.example.lumen.DAO.ClienteDao;
import com.example.lumen.DAO.SessionDao;
import com.example.lumen.enums.EstadoSesion;
import com.example.lumen.enums.TipoCobertura;
import com.example.lumen.enums.TipoFondo;
import com.example.lumen.enums.TipoSesion;
import com.example.lumen.interfaces.InterfaceDAOcliente;
import com.example.lumen.interfaces.InterfaceDao;
import com.example.lumen.interfaces.Retoque;
import com.example.lumen.modelo.Boda;
import com.example.lumen.modelo.Cliente;
import com.example.lumen.modelo.Corporativo;
import com.example.lumen.modelo.Retrato;
import com.example.lumen.modelo.Sesion;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.net.URL;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;

/**
 * Ventana 2: Registrar sesión (cliente + sesión + datos propios del tipo).
 * Esta clase ya implementa el comportamiento de la interfaz:
 *  - los datos del cliente solo se habilitan con "Registrar nuevo cliente";
 *  - los campos propios cambian según el tipo de sesión elegido;
 *  - valida todo antes de guardar y avisa en lblMensaje (éxito / info / error);
 *  - sirve también para editar una sesión existente (cargarSesion).
 */
public class RegistrarSesionController {

    private static final Locale LOCALE_CL = Locale.of("es", "CL");

    // Sesión que se está editando; null = modo registro
    private Sesion sesionEditando;

    // Mensaje de éxito para la ventana principal (se muestra al cerrar esta)
    private String mensajeExito;

    // Mismo DAO que usa la ventana 1
    private final InterfaceDao interfaceDao = new SessionDao();
    private final InterfaceDAOcliente clienteDao = new ClienteDao();

    // ---------------------------- Cliente ----------------------------
    // Combo de clientes existentes (se puebla desde ClienteDao en initialize())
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
    @FXML private ComboBox<EstadoSesion> comboEstado;

    // --------------------- Datos propios del tipo --------------------
    @FXML private TextField txtPersonas;
    @FXML private ComboBox<TipoFondo> comboFondo;
    @FXML private TextField txtInvitados;
    @FXML private TextField txtFotografos;
    @FXML private TextField txtAsistentes;
    @FXML private ComboBox<TipoCobertura> comboCobertura;

    // ---------------------------- Acciones ---------------------------
    @FXML private Button btnAgregar;
    @FXML private Button btnCancelar;
    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        configurarCliente();
        configurarCombos();
        configurarTipo();
        try {
            comboCliente.getItems().setAll(clienteDao.mostrarTodo());
            mostrarInfo("Los campos propios se habilitan según el tipo de sesión elegido.");
        } catch (Exception e) {
            // Sin BD la ventana igual abre; el error se ve en lblMensaje
            mostrarError("No se pudieron cargar los clientes: " + e.getMessage());
        }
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
        // El combo de cliente muestra el nombre completo del objeto Cliente
        comboCliente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Object objeto) {
                if (objeto instanceof Cliente cliente) {
                    return cliente.getNombreCompleto();
                }
                return objeto == null ? "" : String.valueOf(objeto);
            }

            @Override
            public Object fromString(String texto) {
                return texto;
            }
        });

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

        comboEstado.getItems().setAll(EstadoSesion.values());
        comboEstado.setConverter(new StringConverter<>() {
            @Override public String toString(EstadoSesion e) { return e == null ? "" : e.getEtiqueta(); }
            @Override public EstadoSesion fromString(String s) { return EstadoSesion.desdeTexto(s); }
        });
        // Toda sesión nueva nace agendada (al editar se habilita el combo)
        comboEstado.setValue(EstadoSesion.AGENDADA);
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

        // Vista previa del código que se asignará al guardar
        if (sesionEditando == null) {
            try {
                txtCodigo.setText(proximoCodigo(tipo));
            } catch (RuntimeException e) {
                txtCodigo.clear();   // sin BD no hay código; se vuelve a pedir al guardar
            }
        }
    }

    // ------------------------- Guardar / cancelar -------------------------

    /**
     * Botón "Agregar": abre la ventana de confirmación "¿Está seguro?"
     * con los botones Sí / No, y solo si responde Sí se agrega (o se
     * guardan los cambios, si se está editando una sesión existente).
     */
    @FXML
    private void onAgregar() {
        boolean editando = sesionEditando != null;

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle(editando ? "Guardar cambios" : "Agregar sesión");
        confirmacion.setHeaderText(editando
                ? "¿Está seguro de guardar los cambios?"
                : "¿Está seguro de agregar esta sesión?");
        confirmacion.setContentText(editando
                ? "Se actualizarán los datos de la sesión existente."
                : "Se agregarán los datos del cliente y de la sesión.");

        // Botones personalizados: Sí / No
        ButtonType si = new ButtonType("Sí", ButtonBar.ButtonData.YES);
        ButtonType no = new ButtonType("No", ButtonBar.ButtonData.NO);
        confirmacion.getButtonTypes().setAll(si, no);

        // Mismo diseño que el resto de la aplicación (tema oscuro)
        estilizarDialogo(confirmacion);
        confirmacion.getDialogPane().lookupButton(si).getStyleClass().add("button-primario");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != si) {
            mostrarInfo("Operación cancelada.");
            return;
        }
        onGuardar();   // recién aquí se agrega / se guardan los cambios
    }

    /** Aplica el styles.css de la app al diálogo para que luzca igual. */
    private void estilizarDialogo(Dialog<?> dialogo) {
        URL css = getClass().getResource("/com/example/lumen/view/styles.css");
        if (css != null) {
            dialogo.getDialogPane().getStylesheets().add(css.toExternalForm());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            TipoSesion tipo = comboTipo.getValue();
            if (tipo == null) {
                throw new IllegalArgumentException("Elija el tipo de sesión.");
            }
            if (sesionEditando != null && tipo != tipoDe(sesionEditando)) {
                throw new IllegalArgumentException(
                        "No se puede cambiar el tipo de una sesión ya registrada.");
            }

            // Datos comunes de la sesión
            String descripcion = requerido(txtDescripcion, "La descripción");
            String lugar = requerido(txtLugar, "El lugar");
            LocalDate fecha = dateFecha.getValue();
            if (fecha == null) {
                throw new IllegalArgumentException("Seleccione la fecha de la sesión.");
            }
            int duracion = entero(txtDuracion, "La duración", 1, 12);
            EstadoSesion estado = exigirEstado();
            Cliente cliente = obtenerCliente();

            Sesion sesion;
            if (sesionEditando != null) {
                // Modo edición: actualiza la misma instancia
                sesion = sesionEditando;
                sesion.setDescripcion(descripcion);
                sesion.setLugar(lugar);
                sesion.setFecha(fecha);
                sesion.setDuracionHoras(duracion);
                sesion.setEstado(estado);
                sesion.setCliente(cliente);
                actualizarPropios(tipo, sesion);
                if (chkNuevoCliente.isSelected()) {
                    clienteDao.crearCliente(cliente);
                }
                interfaceDao.actualizar(sesion);
                mensajeExito = "Sesión " + describir(sesion) + " actualizada · "
                        + formatearCosto(sesion.calcularValor());
            } else {
                // Modo registro: construye la subclase según el tipo
                String codigo = proximoCodigo(tipo);
                // id = 0: la BD lo asignará con autoincremento al persistir
                sesion = crear(0, tipo, codigo, descripcion, lugar, fecha, duracion, estado, cliente);
                if (chkNuevoCliente.isSelected()) {
                    clienteDao.crearCliente(cliente);
                }
                interfaceDao.agregar(sesion);
                StringBuilder mensaje = new StringBuilder("Sesión " + describir(sesion)
                        + " registrada · " + formatearCosto(sesion.calcularValor()));
                if (sesion instanceof Retoque retoque) {
                    mensaje.append(" · ").append(retoque.calcularRetoque()).append(" h de retoque");
                }
                mensajeExito = mensaje.toString();
                limpiarSesion();
            }

            onCancelar(); // cierra la ventana, sirve para agregar y editar
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (Exception e) {
            mostrarError("No se pudo guardar: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        Stage ventana = (Stage) btnCancelar.getScene().getWindow();
        ventana.close();
    }

    // --------------------------- Modo edición ---------------------------

    /**
     * Llena el formulario con una sesión existente.
     * Lo llama PrincipalController después de cargar el FXML.
     */
    public void cargarSesion(Sesion sesion) {
        this.sesionEditando = sesion;

        chkNuevoCliente.setSelected(false);
        comboCliente.setValue(sesion.getCliente());
        comboTipo.setValue(tipoDe(sesion));     // dispara aplicarTipo()
        txtCodigo.setText(sesion.getCodigo());
        txtDescripcion.setText(sesion.getDescripcion());
        txtLugar.setText(sesion.getLugar());
        dateFecha.setValue(sesion.getFecha());
        txtDuracion.setText(String.valueOf(sesion.getDuracionHoras()));
        comboEstado.setValue(sesion.getEstado());
        comboEstado.setDisable(false);   // al editar sí se puede cambiar el estado

        if (sesion instanceof Retrato retrato) {
            txtPersonas.setText(String.valueOf(retrato.getCantPersonas()));
            comboFondo.setValue(retrato.getTipoFondo());
        } else if (sesion instanceof Boda boda) {
            txtInvitados.setText(String.valueOf(boda.getCantInvitados()));
            txtFotografos.setText(String.valueOf(boda.getCantFotografos()));
        } else if (sesion instanceof Corporativo corporativo) {
            txtAsistentes.setText(String.valueOf(corporativo.getCantAsistentes()));
            comboCobertura.setValue(corporativo.getTipoCobertura());
        }

        // El tipo y el código no se pueden tocar una vez registrada (C5)
        comboTipo.setDisable(true);
        btnAgregar.setText("Guardar cambios");
        mostrarInfo("Editando " + describir(sesion) + ".");
    }

    /** Mensaje de éxito para que la ventana principal lo muestre al cerrar. */
    public String getMensajeExito() {
        return mensajeExito;
    }

    // --------------------------- Utilidades ---------------------------

    /** Crea la subclase que corresponde según el tipo. */
    private Sesion crear(int id, TipoSesion tipo, String codigo, String descripcion, String lugar,
                         LocalDate fecha, int duracion, EstadoSesion estado, Cliente cliente) {
        return switch (tipo) {
            case RETRATO -> new Retrato(id, codigo, descripcion, lugar, fecha, duracion,
                    estado, cliente,
                    entero(txtPersonas, "Personas", 1, 10), exigirFondo());
            case BODA -> new Boda(id,codigo, descripcion, lugar, fecha, duracion,
                    estado, cliente,
                    entero(txtInvitados, "Invitados", 10, 500),
                    entero(txtFotografos, "Fotógrafos", 1, 3));
            case EVENTO_CORPORATIVO -> new Corporativo(id, codigo, descripcion, lugar, fecha, duracion,
                    estado, cliente,
                    entero(txtAsistentes, "Asistentes", 10, 1000), exigirCobertura());
        };
    }

    /** Actualiza los campos propios de la sesión que ya existe. */
    private void actualizarPropios(TipoSesion tipo, Sesion sesion) {
        switch (tipo) {
            case RETRATO -> {
                Retrato retrato = (Retrato) sesion;
                retrato.setCantPersonas(entero(txtPersonas, "Personas", 1, 10));
                retrato.setTipoFondo(exigirFondo());
            }
            case BODA -> {
                Boda boda = (Boda) sesion;
                boda.setCantInvitados(entero(txtInvitados, "Invitados", 10, 500));
                boda.setCantFotografos(entero(txtFotografos, "Fotógrafos", 1, 3));
            }
            case EVENTO_CORPORATIVO -> {
                Corporativo corporativo = (Corporativo) sesion;
                corporativo.setCantAsistentes(entero(txtAsistentes, "Asistentes", 10, 1000));
                corporativo.setTipoCobertura(exigirCobertura());
            }
        }
    }

    /** Cliente nuevo (si está marcado) o el elegido en el combo. */
    private Cliente obtenerCliente() {
        if (chkNuevoCliente.isSelected()) {
            String rut = requerido(txtRut, "El RUT");
            String nombre = requerido(txtNombre, "El nombre completo");
            String correo = requerido(txtCorreo, "El correo");
            if (!correo.matches("[\\w.+-]+@[\\w-]+\\.[\\w.]+")) {
                throw new IllegalArgumentException("El correo no tiene un formato válido.");
            }
            String telefono = requerido(txtTelefono, "El teléfono");
            if (!telefono.matches("\\d{9}")) {
                throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
            }
            if (clienteDao.existeCliente(rut)) {
                throw new IllegalArgumentException("Ya existe un cliente con el RUT " + rut + ".");
            }
            return new Cliente(0, rut, nombre, correo, telefono);
        }
        if (comboCliente.getValue() instanceof Cliente cliente) {
            return cliente;
        }
        throw new IllegalArgumentException(
                "Seleccione un cliente o marque Registrar nuevo cliente.");
    }

    /** Borra los datos de la sesión (conserva tipo y cliente) para el siguiente registro. */
    private void limpiarSesion() {
        txtCodigo.setText(proximoCodigo(comboTipo.getValue()));
        txtDescripcion.clear();
        txtLugar.clear();
        dateFecha.setValue(null);
        txtDuracion.clear();
        txtPersonas.clear();
        txtInvitados.clear();
        txtFotografos.clear();
        txtAsistentes.clear();
        comboFondo.setValue(null);
        comboCobertura.setValue(null);
    }

    // --------------------------- Validaciones ---------------------------

    private String requerido(TextField campo, String etiqueta) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(etiqueta + " es obligatorio.");
        }
        return texto;
    }

    private int entero(TextField campo, String etiqueta, int minimo, int maximo) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        int valor;
        try {
            valor = Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    etiqueta + ": ingrese un número entre " + minimo + " y " + maximo + ".");
        }
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException(
                    etiqueta + ": debe estar entre " + minimo + " y " + maximo + ".");
        }
        return valor;
    }

    private TipoFondo exigirFondo() {
        if (comboFondo.getValue() == null) {
            throw new IllegalArgumentException("Elija el tipo de fondo.");
        }
        return comboFondo.getValue();
    }

    private TipoCobertura exigirCobertura() {
        if (comboCobertura.getValue() == null) {
            throw new IllegalArgumentException("Elija el tipo de cobertura.");
        }
        return comboCobertura.getValue();
    }

    private EstadoSesion exigirEstado() {
        if (comboEstado.getValue() == null) {
            throw new IllegalArgumentException("Elija el estado de la sesión.");
        }
        return comboEstado.getValue();
    }

    // --------------------------- Códigos (C5) ---------------------------

    /** Vista previa del próximo código sin consumirlo: RET-0001. */
    private String proximoCodigo(TipoSesion tipo) {
        return String.format("%s-%04d", tipo.getPrefijo(),
                interfaceDao.siguienteNumero(tipo.getPrefijo()));
    }

    // --------------------------- Mensajes ---------------------------

    /** RET-0123 (Retrato) */
    private String describir(Sesion sesion) {
        return sesion.getCodigo() + " (" + tipoDe(sesion).getEtiqueta() + ")";
    }

    private TipoSesion tipoDe(Sesion sesion) {
        if (sesion instanceof Retrato) {
            return TipoSesion.RETRATO;
        }
        if (sesion instanceof Boda) {
            return TipoSesion.BODA;
        }
        return TipoSesion.EVENTO_CORPORATIVO;
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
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
