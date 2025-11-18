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

public class UpdateDeleteDonor extends Application {

    TextField nameField, emailField, phoneField, amountField;
    TableView<Donor> table;

    // ✅ FIXED → This replaces Database.connect()
    Connection connectDB() throws Exception {
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/charitydb",
                "root",
                "1729"
        );
    }

    @Override
    public void start(Stage stage) {

        nameField = new TextField();
        emailField = new TextField();
        phoneField = new TextField();
        amountField = new TextField();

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

        Button updateBtn = new Button("Update Selected");
        Button deleteBtn = new Button("Delete Selected");

        gp.add(updateBtn, 0, 4);
        gp.add(deleteBtn, 1, 4);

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

        table.setOnMouseClicked(e -> fillForm());

        updateBtn.setOnAction(e -> updateDonor());
        deleteBtn.setOnAction(e -> deleteDonor());

        loadTable();

        stage.setScene(new Scene(gp, 650, 500));
        stage.setTitle("Update/Delete Donor");
        stage.show();
    }

    void fillForm() {
        Donor d = table.getSelectionModel().getSelectedItem();
        if (d == null) return;

        nameField.setText(d.getName());
        emailField.setText(d.getEmail());
        phoneField.setText(d.getPhone());
        amountField.setText(d.getAmount().toString());
    }

    void updateDonor() {
        Donor d = table.getSelectionModel().getSelectedItem();
        if (d == null) return;

        try (Connection con = connectDB()) {
            String sql = "UPDATE donors SET name=?, email=?, phone=?, amount=? WHERE donor_id=?";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, nameField.getText());
            pst.setString(2, emailField.getText());
            pst.setString(3, phoneField.getText());
            pst.setBigDecimal(4, new BigDecimal(amountField.getText()));
            pst.setInt(5, d.getDonorId());

            pst.executeUpdate();

            loadTable();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    void deleteDonor() {
        Donor d = table.getSelectionModel().getSelectedItem();
        if (d == null) return;

        try (Connection con = connectDB()) {
            String sql = "DELETE FROM donors WHERE donor_id=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, d.getDonorId());

            pst.executeUpdate();

            loadTable();

        } catch (Exception ex) {
            ex.printStackTrace();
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
