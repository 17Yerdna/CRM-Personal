package com.crm.personal.presentation.controller;

import com.crm.personal.application.desktop.command.DesktopCrearRelacionCommand;
import com.crm.personal.application.desktop.dto.DesktopContactoDto;
import com.crm.personal.application.desktop.port.DesktopCrmUseCase;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Scope("prototype")
public class RelacionarContactoController {

    @FXML private Label origenLabel;
    @FXML private TextField buscarField;
    @FXML private ListView<DesktopContactoDto> contactosList;
    @FXML private ComboBox<String> tipoRelacionCombo;
    @FXML private TextField descripcionField;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private final DesktopCrmUseCase desktopCrm;
    private DesktopContactoDto contactoOrigen;
    private Runnable onSuccess;

    public RelacionarContactoController(DesktopCrmUseCase desktopCrm) {
        this.desktopCrm = desktopCrm;
    }

    @FXML
    public void initialize() {
        configurarListView();
        tipoRelacionCombo.getItems().addAll("Familia", "Trabajo", "Amistad", "Cliente", "Proveedor", "Otro");
        tipoRelacionCombo.setValue("Familia");
        buscarField.textProperty().addListener((obs, old, value) -> filtrarContactos(value));
    }

    public void setContactoOrigen(DesktopContactoDto contactoOrigen) {
        this.contactoOrigen = contactoOrigen;
        origenLabel.setText("Desde: " + contactoOrigen.nombre());
        cargarContactos();
    }

    public void setOnSuccess(Runnable onSuccess) {
        this.onSuccess = onSuccess;
    }

    private void configurarListView() {
        contactosList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(DesktopContactoDto item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.nombre() + " - DNI: " + item.dni());
                }
            }
        });
    }

    private void cargarContactos() {
        if (contactoOrigen == null) return;
        List<DesktopContactoDto> contactos = desktopCrm.findAllContacts().stream()
            .filter(contacto -> !contacto.id().equals(contactoOrigen.id()))
            .toList();
        contactosList.getItems().setAll(contactos);
    }

    private void filtrarContactos(String filtro) {
        if (contactoOrigen == null) return;
        String normalizado = filtro == null ? "" : filtro.trim().toLowerCase();
        List<DesktopContactoDto> contactos = desktopCrm.findAllContacts().stream()
            .filter(contacto -> !contacto.id().equals(contactoOrigen.id()))
            .filter(contacto -> normalizado.isBlank()
                || contacto.nombre().toLowerCase().contains(normalizado)
                || contacto.dni().toLowerCase().contains(normalizado))
            .toList();
        contactosList.getItems().setAll(contactos);
    }

    @FXML
    public void handleGuardar() {
        DesktopContactoDto destino = contactosList.getSelectionModel().getSelectedItem();
        String tipo = tipoRelacionCombo.getEditor().getText().trim();

        if (destino == null) {
            alerta(Alert.AlertType.WARNING, "Selecciona un contacto destino.");
            return;
        }
        if (tipo.isBlank()) {
            alerta(Alert.AlertType.WARNING, "Indica el tipo de relación.");
            return;
        }

        try {
            desktopCrm.crearRelacion(new DesktopCrearRelacionCommand(
                contactoOrigen.id(),
                destino.id(),
                tipo,
                descripcionField.getText().trim()
            ));
            if (onSuccess != null) onSuccess.run();
            cerrar(btnGuardar);
        } catch (Exception e) {
            alerta(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    @FXML
    public void handleCancelar() {
        cerrar(btnCancelar);
    }

    private void cerrar(Button button) {
        ((Stage) button.getScene().getWindow()).close();
    }

    private void alerta(Alert.AlertType type, String msg) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
