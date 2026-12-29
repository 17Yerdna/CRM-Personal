package com.crm.personal.presentation.controller;

import com.crm.personal.application.contact.command.CreateContactCommand;
import com.crm.personal.application.contact.command.UpdateContactCommand;
import com.crm.personal.application.contact.port.CreateContactUseCase;
import com.crm.personal.application.contact.port.UpdateContactUseCase;
import com.crm.personal.application.desktop.dto.DesktopCampoDinamicoDto;
import com.crm.personal.application.desktop.dto.DesktopCampoValorDto;
import com.crm.personal.application.desktop.dto.DesktopContactoDto;
import com.crm.personal.application.desktop.dto.DesktopEtiquetaDto;
import com.crm.personal.application.desktop.port.DesktopCrmUseCase;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

@Component
@Scope("prototype")
public class ContactoFormController {

    @FXML private Label    tituloLabel;
    @FXML private TextField nombreField;
    @FXML private TextField dniField;
    @FXML private TextField direccionField;
    @FXML private ImageView fotoPreview;
    @FXML private Button    btnSeleccionarFoto;
    @FXML private ListView<DesktopEtiquetaDto> etiquetasDisponibles;
    @FXML private ListView<DesktopEtiquetaDto> etiquetasSeleccionadas;
    @FXML private Button    btnAsignarEtiqueta;
    @FXML private Button    btnQuitarEtiqueta;
    @FXML private GridPane  camposDinamicosGrid;
    @FXML private Button    btnGuardar;
    @FXML private Button    btnCancelar;

    private final CreateContactUseCase    createContactUseCase;
    private final UpdateContactUseCase    updateContactUseCase;
    private final DesktopCrmUseCase       desktopCrm;

    private DesktopContactoDto contactoExistente;
    private String   fotoPath;
    private final Map<Long, Control> campoInputs = new LinkedHashMap<>();
    private final Map<Long, DesktopCampoDinamicoDto> camposPorId = new LinkedHashMap<>();

    /** Callback invocado al guardar correctamente */
    private Runnable onSuccess;

    public ContactoFormController(CreateContactUseCase createContactUseCase,
                                  UpdateContactUseCase updateContactUseCase,
                                  DesktopCrmUseCase desktopCrm) {
        this.createContactUseCase    = createContactUseCase;
        this.updateContactUseCase    = updateContactUseCase;
        this.desktopCrm              = desktopCrm;
    }

    @FXML
    public void initialize() {
        configurarListViews();
        cargarEtiquetasDisponibles();
        cargarCamposDinamicos();
    }

    private void configurarListViews() {
        etiquetasDisponibles.setCellFactory(lv -> etiquetaCell());
        etiquetasSeleccionadas.setCellFactory(lv -> etiquetaCell());
    }

    private ListCell<DesktopEtiquetaDto> etiquetaCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(DesktopEtiquetaDto item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.nombre());
                    setStyle(item.colorHex() != null
                        ? "-fx-text-fill: " + item.colorHex() + ";" : "");
                }
            }
        };
    }

    private void cargarEtiquetasDisponibles() {
        etiquetasDisponibles.getItems().setAll(desktopCrm.findAllTags());
    }

    private void cargarCamposDinamicos() {
        campoInputs.clear();
        camposPorId.clear();
        camposDinamicosGrid.getChildren().clear();
        List<DesktopCampoDinamicoDto> campos = desktopCrm.findActiveFields();
        for (int i = 0; i < campos.size(); i++) {
            DesktopCampoDinamicoDto campo = campos.get(i);
            Label lbl = new Label(campo.nombre() + ":");
            lbl.setStyle("-fx-text-fill:#c0c0d0;");
            Control input = crearInputCampo(campo);
            camposDinamicosGrid.add(lbl, 0, i);
            camposDinamicosGrid.add(input, 1, i);
            campoInputs.put(campo.id(), input);
            camposPorId.put(campo.id(), campo);
        }
    }

    private Control crearInputCampo(DesktopCampoDinamicoDto campo) {
        String tipo = campo.tipo() == null ? "TEXT" : campo.tipo().toUpperCase(Locale.ROOT);
        return switch (tipo) {
            case "DATE" -> {
                DatePicker datePicker = new DatePicker();
                datePicker.setPromptText("yyyy-MM-dd");
                datePicker.setMaxWidth(Double.MAX_VALUE);
                yield datePicker;
            }
            case "BOOLEAN" -> new CheckBox("Sí");
            case "NUMBER" -> {
                TextField tf = textFieldBase("Ingresa un número");
                tf.setTextFormatter(new TextFormatter<>(change -> {
                    String text = change.getControlNewText();
                    return text.matches("-?\\d*([.,]\\d*)?") ? change : null;
                }));
                yield tf;
            }
            default -> textFieldBase("Ingresa " + campo.nombre());
        };
    }

    private TextField textFieldBase(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color:#3d3d5c;-fx-text-fill:white;-fx-background-radius:4;");
        return tf;
    }

    public void setContacto(DesktopContactoDto contacto) {
        this.contactoExistente = contacto;
        if (contacto != null) rellenarFormulario(contacto);
    }

    public void setOnSuccess(Runnable callback) {
        this.onSuccess = callback;
    }

    private void rellenarFormulario(DesktopContactoDto c) {
        tituloLabel.setText("Editar Contacto");
        nombreField.setText(c.nombre());
        dniField.setText(c.dni());
        direccionField.setText(c.direccion());
        fotoPath = c.fotoPerfilPath();
        if (fotoPath != null) {
            try { fotoPreview.setImage(new Image("file:" + fotoPath)); }
            catch (Exception ignored) {}
        }
        // Etiquetas
        etiquetasSeleccionadas.getItems().setAll(c.etiquetas());
        etiquetasDisponibles.getItems().removeAll(c.etiquetas());
        // Campos dinámicos
        for (DesktopCampoValorDto v : c.camposDinamicos()) {
            Control input = campoInputs.get(v.campoId());
            if (input != null) setCampoValue(input, v.valor());
        }
    }

    private void setCampoValue(Control input, String value) {
        if (input instanceof DatePicker datePicker) {
            if (value != null && !value.isBlank()) {
                try { datePicker.setValue(LocalDate.parse(value.trim())); }
                catch (DateTimeParseException ignored) {}
            }
        } else if (input instanceof CheckBox checkBox) {
            checkBox.setSelected("true".equalsIgnoreCase(value) || "sí".equalsIgnoreCase(value) || "si".equalsIgnoreCase(value) || "1".equals(value));
        } else if (input instanceof TextField textField) {
            textField.setText(value == null ? "" : value);
        }
    }

    @FXML
    public void handleSeleccionarFoto() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Seleccionar foto de perfil");
        fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Imágenes", "*.jpg","*.jpeg","*.png","*.gif","*.bmp"));
        File file = fc.showOpenDialog(btnSeleccionarFoto.getScene().getWindow());
        if (file != null) {
            fotoPath = file.getAbsolutePath();
            fotoPreview.setImage(new Image("file:" + fotoPath));
        }
    }

    @FXML
    public void handleAsignarEtiqueta() {
        DesktopEtiquetaDto sel = etiquetasDisponibles.getSelectionModel().getSelectedItem();
        if (sel != null) {
            etiquetasDisponibles.getItems().remove(sel);
            etiquetasSeleccionadas.getItems().add(sel);
        }
    }

    @FXML
    public void handleQuitarEtiqueta() {
        DesktopEtiquetaDto sel = etiquetasSeleccionadas.getSelectionModel().getSelectedItem();
        if (sel != null) {
            etiquetasSeleccionadas.getItems().remove(sel);
            etiquetasDisponibles.getItems().add(sel);
        }
    }

    @FXML
    public void handleGuardar() {
        String nombre    = nombreField.getText().trim();
        String dni       = dniField.getText().trim();
        String direccion = direccionField.getText().trim();

        if (nombre.isBlank() || dni.isBlank() || direccion.isBlank()) {
            alerta("Campos requeridos", "Nombre, DNI y Dirección son obligatorios.");
            return;
        }
        if (!dni.matches("\\d{8}")) {
            alerta("DNI inválido", "El DNI debe tener exactamente 8 dígitos numéricos.");
            return;
        }

        Set<Long> etiquetaIds = new HashSet<>();
        etiquetasSeleccionadas.getItems().forEach(e -> etiquetaIds.add(e.id()));

        Map<Long, String> camposMap;
        try {
            camposMap = recolectarCamposDinamicos();
        } catch (IllegalArgumentException e) {
            alerta("Campo inválido", e.getMessage());
            return;
        }

        try {
            if (contactoExistente != null) {
                updateContactUseCase.update(new UpdateContactCommand(
                    contactoExistente.id(), nombre, dni, direccion, fotoPath, etiquetaIds, camposMap
                ));
            } else {
                createContactUseCase.create(new CreateContactCommand(
                    nombre, dni, direccion, fotoPath, etiquetaIds, camposMap
                ));
            }
            if (onSuccess != null) onSuccess.run();
            ((Stage) btnGuardar.getScene().getWindow()).close();
        } catch (Exception e) {
            alerta("Error al guardar", e.getMessage());
        }
    }

    private Map<Long, String> recolectarCamposDinamicos() {
        Map<Long, String> camposMap = new HashMap<>();
        for (Map.Entry<Long, Control> entry : campoInputs.entrySet()) {
            Long id = entry.getKey();
            DesktopCampoDinamicoDto campo = camposPorId.get(id);
            String valor = normalizarValorCampo(campo, entry.getValue());
            if (!valor.isBlank()) camposMap.put(id, valor);
        }
        return camposMap;
    }

    private String normalizarValorCampo(DesktopCampoDinamicoDto campo, Control input) {
        String tipo = campo.tipo() == null ? "TEXT" : campo.tipo().toUpperCase(Locale.ROOT);
        if (input instanceof DatePicker datePicker) {
            return datePicker.getValue() == null ? "" : datePicker.getValue().toString();
        }
        if (input instanceof CheckBox checkBox) {
            return String.valueOf(checkBox.isSelected());
        }
        String valor = input instanceof TextField textField ? textField.getText().trim() : "";
        if (valor.isBlank()) return "";

        if ("NUMBER".equals(tipo)) {
            try {
                return new BigDecimal(valor.replace(',', '.')).stripTrailingZeros().toPlainString();
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("El campo '" + campo.nombre() + "' debe ser numérico.");
            }
        }
        return valor;
    }

    @FXML
    public void handleCancelar() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }

    private void alerta(String titulo, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
