import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AddDonor extends Application {

    TextField nameField, emailField, phoneField, amountField;
    TableView<Donor> table;

    Connection connectDB() throws Exception {
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/charitydb",
                "root",
                "1729"
        );
    }

    @Override
    public void start(Stage stage) {

        // Form fields
        nameField = new TextField();
        emailField = new TextField();
        phoneField = new TextField();
        amountField = new TextField();

        // Add Labels and fields to layout
        GridPane gp = new GridPane();
        gp.setPadding(new Insets(20));
        gp.setVgap(10);
        gp.setHgap(10);

        gp.add(new Label("Name:"), 0, 0);
        gp.add(nameField, 1, 0);

        gp.add(new Label("Email:"), 0, 1);
        gp.add(emailField, 1, 1);

        gp.add(new Label("Phone:"), 0, 2);
        gp.add(phoneField, 1, 2);

        gp.add(new Label("Amount:"), 0, 3);
        gp.add(amountField, 1, 3);

        Button addBtn = new Button("Add Donor");
        Button delBtn = new Button("Delete Selected");

        gp.add(addBtn, 0, 4);
        gp.add(delBtn, 1, 4);

        // TableView
        table = new TableView<>();

        TableColumn<Donor, Integer> c1 = new TableColumn<>("ID");
        c1.setCellValueFactory(new PropertyValueFactory<>("donorId"));

        TableColumn<Donor, String> c2 = new TableColumn<>("Name");
        c2.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Donor, String> c3 = new TableColumn<>("Email");
        c3.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<Donor, String> c4 = new TableColumn<>("Phone");
        c4.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Donor, BigDecimal> c5 = new TableColumn<>("Amount");
        c5.setCellValueFactory(new PropertyValueFactory<>("amount"));

        table.getColumns().addAll(c1, c2, c3, c4, c5);
        table.setPrefWidth(600);

        gp.add(table, 0, 5, 2, 1);

        addBtn.setOnAction(e -> addDonor());
        delBtn.setOnAction(e -> deleteDonor());

        loadTable();

        stage.setScene(new Scene(gp, 650, 500));
        stage.setTitle("Donor Management");
        stage.show();
    }

    void addDonor() {
        try (Connection con = connectDB()) {
            String sql = "INSERT INTO donors (name, email, phone, amount) VALUES (?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, nameField.getText());
            pst.setString(2, emailField.getText());
            pst.setString(3, phoneField.getText());
            pst.setBigDecimal(4, new BigDecimal(amountField.getText()));

            pst.executeUpdate();

            loadTable();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void deleteDonor() {
        Donor selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        try (Connection con = connectDB()) {
            String sql = "DELETE FROM donors WHERE donor_id = ?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, selected.getDonorId());
            pst.executeUpdate();

            loadTable();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void loadTable() {
        table.getItems().clear();
        try (Connection con = connectDB()) {
            String sql = "SELECT * FROM donors";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            List<Donor> list = new ArrayList<>();

            while (rs.next()) {
                list.add(new Donor(
                        rs.getInt("donor_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getBigDecimal("amount")
                ));
            }

            table.getItems().addAll(list);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static class Donor {
        private int donorId;
        private String name, email, phone;
        private BigDecimal amount;

        public Donor(int donorId, String name, String email, String phone, BigDecimal amount) {
            this.donorId = donorId;
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.amount = amount;
        }

        public int getDonorId() { return donorId; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public BigDecimal getAmount() { return amount; }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
