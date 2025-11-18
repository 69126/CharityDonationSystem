import javafx.stage.Stage;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Charity Donation System");

        Button addDonorBtn = new Button("Add Donor");
        addDonorBtn.setOnAction(e -> {
            new AddDonor().start(new Stage());
 // call the AddDonor form
        });

        VBox layout = new VBox(20);
        layout.getChildren().add(addDonorBtn);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");

        Scene scene = new Scene(layout, 300, 200);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
