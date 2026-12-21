package com.kerjainaja.controller;

import com.kerjainaja.MainApp;
import com.kerjainaja.model.Role;
import com.kerjainaja.model.User;
import com.kerjainaja.service.AppContext;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

public class OnboardingDialogController {
    @FXML private VBox root;
    @FXML private Label titleLabel;
    @FXML private Label subtitleLabel;
    @FXML private TextField locationField;
    @FXML private VBox providerBox;
    @FXML private VBox clientBox;
    @FXML private TextField universityField;
    @FXML private TextField titleField;
    @FXML private TextField skillsField;
    @FXML private TextArea bioArea;
    @FXML private TextField interestsField;
    @FXML private Label errorLabel;

    private final AppContext ctx = AppContext.get();
    private Stage stage;
    private User user;
    private Consumer<User> onDone;

    public static void show(Window owner, Consumer<User> onDone) {
        try {
            URL fxml = MainApp.class.getResource("/fxml/OnboardingDialog.fxml");
            FXMLLoader loader = new FXMLLoader(fxml);
            Parent root = loader.load();
            OnboardingDialogController controller = loader.getController();
            controller.user = AppContext.get().currentUser.get();
            controller.onDone = onDone;
            if (controller.user == null) {
                return;
            }
            controller.prepare();

            Stage stage = new Stage();
            stage.setTitle("Lengkapi Profil — KerjainAja");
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
            if (onDone != null) {
                onDone.accept(AppContext.get().currentUser.get());
            }
        }
    }

    private void prepare() {
        boolean provider = user.getRole() == Role.PROVIDER;
        providerBox.setVisible(provider);
        providerBox.setManaged(provider);
        clientBox.setVisible(!provider);
        clientBox.setManaged(!provider);
        locationField.setText(user.getLocation());
        universityField.setText(user.getUniversity());
        titleField.setText(user.getProfessionalTitle());
        skillsField.setText(String.join(", ", user.getSkills()));
        bioArea.setText(user.getBio());
        interestsField.setText(String.join(", ", user.getInterests()));
        if (!provider) {
            titleLabel.setText("Kenali minatmu");
            subtitleLabel.setText("Pilih minat agar katalog terasa lebih relevan.");
        }
    }

    @FXML
    private void handleSave() {
        errorLabel.setManaged(false);
        try {
            String location = locationField.getText().trim();
            user.setLocation(location);
            if (user.getRole() == Role.PROVIDER) {
                String university = universityField.getText().trim();
                String professionalTitle = titleField.getText().trim();
                if (professionalTitle.isEmpty()) {
                    throw new IllegalArgumentException("Gelar / keahlian profesional wajib diisi.");
                }
                user.setUniversity(university);
                user.setProfessionalTitle(professionalTitle);
                user.setSkills(parseCsv(skillsField.getText()));
                user.setBio(bioArea.getText().trim());
            } else {
                List<String> interests = parseCsv(interestsField.getText());
                if (!interests.isEmpty()) {
                    user.setInterests(interests);
                }
            }
            ctx.auth.completeOnboarding(user);
            if (stage != null) {
                stage.close();
            }
            if (onDone != null) {
                onDone.accept(user);
            }
        } catch (RuntimeException e) {
            errorLabel.setText(e.getMessage() == null ? "Gagal menyimpan profil." : e.getMessage());
            errorLabel.setManaged(true);
        }
    }

    private List<String> parseCsv(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return Arrays.stream(text.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
