import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReceiptGenerator extends Application {

    @Override
    public void start(Stage stage) {
        // Form fields
        TextField idField = new TextField();
        TextField nameField = new TextField();
        TextField emailField = new TextField();
        TextField phoneField = new TextField();
        TextField amountField = new TextField();

        Button generateBtn = new Button("Generate Receipt");

        // Layout
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Donor ID:"), 0, 0);
        grid.add(idField, 1, 0);

        grid.add(new Label("Name:"), 0, 1);
        grid.add(nameField, 1, 1);

        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);

        grid.add(new Label("Phone:"), 0, 3);
        grid.add(phoneField, 1, 3);

        grid.add(new Label("Amount:"), 0, 4);
        grid.add(amountField, 1, 4);

        grid.add(generateBtn, 1, 5);

        // Button action
        generateBtn.setOnAction(e -> {
            String id = idField.getText();
            String name = nameField.getText();
            String email = emailField.getText();
            String phone = phoneField.getText();
            String amount = amountField.getText();

            String dateTime = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));

            // Receipt text
            String receiptText =
                    "----- Donation Receipt -----\n" +
                    "Donor ID: " + id + "\n" +
                    "Name: " + name + "\n" +
                    "Email: " + email + "\n" +
                    "Phone: " + phone + "\n" +
                    "Amount: ₹" + amount + "\n" +
                    "Date & Time: " + dateTime + "\n\n" +
                    "Thank you for your donation!";

            // Show receipt window
            Stage receiptStage = new Stage();
            VBox box = new VBox(15);
            box.setPadding(new Insets(20));
            box.getChildren().add(new Label(receiptText));

            receiptStage.setScene(new Scene(box, 350, 300));
            receiptStage.setTitle("Donation Receipt");
            receiptStage.show();
        });

        stage.setScene(new Scene(grid, 400, 300));
        stage.setTitle("Generate Receipt");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
