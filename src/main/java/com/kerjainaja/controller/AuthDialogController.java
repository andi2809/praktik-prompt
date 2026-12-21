package com.kerjainaja.controller;

import com.kerjainaja.MainApp;
import com.kerjainaja.model.Role;
import com.kerjainaja.model.User;
import com.kerjainaja.service.AppContext;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.net.URL;
import java.util.function.Consumer;

public class AuthDialogController {
    @FXML private VBox root;
    @FXML private Label headingLabel;
    @FXML private Label subheadingLabel;
    @FXML private Button modeLoginBtn;
    @FXML private Button modeRegisterBtn;
    @FXML private StackPane formStack;
    @FXML private VBox loginPane;
    @FXML private VBox registerPane;
    @FXML private TextField loginEmail;
    @FXML private PasswordField loginPassword;
    @FXML private TextField registerName;
    @FXML private TextField registerEmail;
    @FXML private PasswordField registerPassword;
    @FXML private ComboBox<Role> registerRole;
    @FXML private Label errorLabel;
    @FXML private Button submitBtn;

    private final AppContext ctx = AppContext.get();
    private Stage stage;
    private Consumer<User> onSuccess;
    private boolean registerMode;

    @FXML
    private void initialize() {
        registerRole.getItems().setAll(Role.CLIENT, Role.PROVIDER);
        registerRole.getSelectionModel().select(Role.CLIENT);
    }

    public static void show(Window owner, boolean registerMode, Consumer<User> onSuccess) {
        try {
            URL fxml = MainApp.class.getResource("/fxml/AuthDialog.fxml");
            FXMLLoader loader = new FXMLLoader(fxml);
            Parent root = loader.load();
            AuthDialogController controller = loader.getController();
            controller.onSuccess = onSuccess;
            if (registerMode) {
                controller.showRegisterMode();
            } else {
                controller.showLoginMode();
            }

            Stage stage = new Stage();
            stage.setTitle(registerMode ? "Daftar — KerjainAja" : "Masuk — KerjainAja");
            if (owner != null) {
                stage.initOwner(owner);
            }
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            Scene scene = new Scene(root);
            URL css = MainApp.class.getResource("/css/kerjainaja.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }
            stage.setScene(scene);
            controller.stage = stage;
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void clearError() {
        errorLabel.setText("");
        errorLabel.setManaged(false);
    }

    private void showError(String message) {
        errorLabel.setText(message == null ? "Terjadi kesalahan." : message);
        errorLabel.setManaged(true);
    }

    @FXML
    private void showLoginMode() {
        registerMode = false;
        headingLabel.setText("Masuk ke akunmu");
        submitBtn.setText("Masuk");
        modeLoginBtn.getStyleClass().add("active");
        modeRegisterBtn.getStyleClass().remove("active");
        loginPane.setVisible(true);
        loginPane.setManaged(true);
        registerPane.setVisible(false);
        registerPane.setManaged(false);
        clearError();
    }

    @FXML
    private void showRegisterMode() {
        registerMode = true;
        headingLabel.setText("Buat akun KerjainAja");
        submitBtn.setText("Daftar & lanjutkan");
        modeRegisterBtn.getStyleClass().add("active");
        modeLoginBtn.getStyleClass().remove("active");
        loginPane.setVisible(false);
        loginPane.setManaged(false);
        registerPane.setVisible(true);
        registerPane.setManaged(true);
        clearError();
    }

    @FXML
    private void fillClientDemo() {
        loginEmail.setText("client@kerjainaja.demo");
        loginPassword.setText("Demo1234");
        clearError();
    }

    @FXML
    private void fillProviderDemo() {
        loginEmail.setText("provider@kerjainaja.demo");
        loginPassword.setText("Demo1234");
        clearError();
    }

    @FXML
    private void handleSubmit() {
        clearError();
        try {
            User user;
            if (registerMode) {
                Role role = registerRole.getValue() == null ? Role.CLIENT : registerRole.getValue();
                user = ctx.auth.register(registerName.getText(), registerEmail.getText(),
                        registerPassword.getText(), role);
            } else {
                user = ctx.auth.login(loginEmail.getText(), loginPassword.getText());
            }
            if (stage != null) {
                stage.close();
            }
            if (onSuccess != null) {
                onSuccess.accept(user);
            }
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (RuntimeException e) {
            showError("Tidak dapat memproses akun: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        if (stage != null) {
            stage.close();
        }
    }
}
