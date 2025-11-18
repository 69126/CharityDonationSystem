import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SearchDonor extends Application {

    TableView<Donor> table;
    TextField searchField;

    Connection connectDB() throws Exception {
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/charity",
                "root",
                ""
        );
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Search Donor");

        Label label = new Label("Enter Donor Name:");
        searchField = new TextField();
        searchField.setPromptText("Donor name");

        Button searchBtn = new Button("Search");
        searchBtn.setOnAction(e -> searchDonor());

        table = new TableView<>();

        TableColumn<Donor, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Donor, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Donor, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<Donor, Double> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));

        table.getColumns().addAll(idCol, nameCol, emailCol, amountCol);

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.getChildren().addAll(label, searchField, searchBtn, table);

        Scene scene = new Scene(root, 600, 400);
        stage.setScene(scene);
        stage.show();
    }

    private void searchDonor() {
        table.getItems().clear();
        String name = searchField.getText();

        try (Connection conn = connectDB()) {
            String sql = "SELECT * FROM donors WHERE name LIKE ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, "%" + name + "%");

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                table.getItems().add(new Donor(
                        rs.getInt("donor_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getDouble("amount")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
