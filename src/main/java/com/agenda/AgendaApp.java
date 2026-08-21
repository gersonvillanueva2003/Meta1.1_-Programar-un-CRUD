package com.agenda;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.Arrays;

public class AgendaApp extends Application {
    private AgendaDAO dao = new AgendaDAO();
    private TableView<Persona> tabla = new TableView<>();
    private TextField txtId = new TextField(), txtNombre = new TextField(), txtDir = new TextField(), txtTels = new TextField();

    @Override
    public void start(Stage stage) {
        // Configurar columnas de la tabla
        TableColumn<Persona, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        TableColumn<Persona, String> colNom = new TableColumn<>("Nombre");
        colNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        TableColumn<Persona, String> colDir = new TableColumn<>("Dirección");
        colDir.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDireccion()));
        TableColumn<Persona, String> colTel = new TableColumn<>("Teléfonos");
        colTel.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefonosComoString()));

        tabla.getColumns().addAll(colId, colNom, colDir, colTel);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        actualizarTabla();

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, old, newSel) -> {
            if (newSel != null) {
                txtId.setText(String.valueOf(newSel.getId()));
                txtNombre.setText(newSel.getNombre());
                txtDir.setText(newSel.getDireccion());
                txtTels.setText(newSel.getTelefonosComoString());
            }
        });

        GridPane form = new GridPane();
        form.setPadding(new Insets(10)); form.setVgap(10); form.setHgap(10);
        txtId.setDisable(true); txtTels.setPromptText("Ej: 555-111, 555-222");

        form.add(new Label("ID:"), 0, 0); form.add(txtId, 1, 0);
        form.add(new Label("Nombre:"), 0, 1); form.add(txtNombre, 1, 1);
        form.add(new Label("Dirección:"), 0, 2); form.add(txtDir, 1, 2);
        form.add(new Label("Teléfonos:"), 0, 3); form.add(txtTels, 1, 3);

        Button btnAdd = new Button("Agregar");
        Button btnUpd = new Button("Actualizar");
        Button btnDel = new Button("Eliminar");
        Button btnClear = new Button("Limpiar");

        form.add(new HBox(10, btnAdd, btnUpd, btnDel, btnClear), 0, 4, 2, 1);

        btnAdd.setOnAction(e -> {
            dao.insertarPersona(new Persona(0, txtNombre.getText(), txtDir.getText(), Arrays.asList(txtTels.getText().split(","))));
            actualizarTabla(); limpiar();
        });
        btnUpd.setOnAction(e -> {
            if(!txtId.getText().isEmpty()) {
                dao.actualizarPersona(new Persona(Integer.parseInt(txtId.getText()), txtNombre.getText(), txtDir.getText(), Arrays.asList(txtTels.getText().split(","))));
                actualizarTabla(); limpiar();
            }
        });
        btnDel.setOnAction(e -> {
            if(!txtId.getText().isEmpty()) {
                dao.eliminarPersona(Integer.parseInt(txtId.getText()));
                actualizarTabla(); limpiar();
            }
        });
        btnClear.setOnAction(e -> limpiar());

        BorderPane root = new BorderPane();
        root.setCenter(tabla);
        root.setRight(form);

        stage.setScene(new Scene(root, 900, 400));
        stage.setTitle("Gestión de Agenda");
        stage.show();
    }

    private void actualizarTabla() {
        tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodas()));
    }

    private void limpiar() {
        txtId.clear(); txtNombre.clear(); txtDir.clear(); txtTels.clear();
        tabla.getSelectionModel().clearSelection();
    }

    public static void main(String[] args) { launch(args); }
}
