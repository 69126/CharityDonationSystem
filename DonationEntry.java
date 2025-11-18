import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;

public class DonationEntry extends Application {

    ComboBox<Donor> donorCombo;
    TextField amountField, purposeField;
    DatePicker datePicker;
    TableView<Donation> table;

    Connection connectDB() throws Exception {
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/charitydb", "root", "1729"
        );
    }

    @Override
    public void start(Stage stage) {
        GridPane gp = new GridPane();
        gp.setPadding(new Insets(20));
        gp.setHgap(10);
        gp.setVgap(10);

        donorCombo = new ComboBox<>();
        loadDonors();

        amountField = new TextField();
        purposeField = new TextField();
        datePicker = new DatePicker(LocalDate.now());

        Button addBtn = new Button("Add Donation");

        gp.add(new Label("Select Donor:"), 0, 0);
        gp.add(donorCombo, 1, 0);

        gp.add(new Label("Amount:"), 0, 1);
        gp.add(amountField, 1, 1);

        gp.add(new Label("Date:"), 0, 2);
        gp.add(datePicker, 1, 2);

        gp.add(new Label("Purpose:"), 0, 3);
        gp.add(purposeField, 1, 3);

        gp.add(addBtn, 1, 4);

        table = new TableView<>();
        TableColumn<Donation, Integer> c1 = new TableColumn<>("ID");
        c1.setCellValueFactory(new PropertyValueFactory<>("donationId"));

        TableColumn<Donation, String> c2 = new TableColumn<>("Donor");
        c2.setCellValueFactory(new PropertyValueFactory<>("donorName"));

        TableColumn<Donation, Double> c3 = new TableColumn<>("Amount");
        c3.setCellValueFactory(new PropertyValueFactory<>("amount"));

        TableColumn<Donation, String> c4 = new TableColumn<>("Date");
        c4.setCellValueFactory(new PropertyValueFactory<>("date"));

        TableColumn<Donation, String> c5 = new TableColumn<>("Purpose");
        c5.setCellValueFactory(new PropertyValueFactory<>("purpose"));

        table.getColumns().addAll(c1, c2, c3, c4, c5);
        table.setPrefWidth(600);
        gp.add(table, 0, 5, 2, 1);

        addBtn.setOnAction(e -> addDonation());

        loadDonations();

        Scene scene = new Scene(gp, 650, 500);
        stage.setScene(scene);
        stage.setTitle("Donation Entry");
        stage.show();
    }

    void loadDonors() {
        try (Connection con = connectDB()) {
            String sql = "SELECT donor_id, name FROM donors";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();
            ObservableList<Donor> list = FXCollections.observableArrayList();
            while (rs.next()) {
                list.add(new Donor(rs.getInt("donor_id"), rs.getString("name")));
            }
            donorCombo.setItems(list);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void addDonation() {
        Donor selected = donorCombo.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        try (Connection con = connectDB()) {
            String sql = "INSERT INTO donations (donor_id, amount, date, purpose) VALUES (?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, selected.getId());
            pst.setDouble(2, Double.parseDouble(amountField.getText()));
            pst.setDate(3, Date.valueOf(datePicker.getValue()));
            pst.setString(4, purposeField.getText());
            pst.executeUpdate();

            loadDonations();

            amountField.clear();
            purposeField.clear();
            datePicker.setValue(LocalDate.now());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void loadDonations() {
        table.getItems().clear();
        try (Connection con = connectDB()) {
            String sql = "SELECT d.donation_id, r.name, d.amount, d.date, d.purpose " +
                         "FROM donations d JOIN donors r ON d.donor_id = r.donor_id";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                table.getItems().add(new Donation(
                        rs.getInt("donation_id"),
                        rs.getString("name"),
                        rs.getDouble("amount"),
                        rs.getDate("date").toString(),
                        rs.getString("purpose")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static class Donor {
        private int id;
        private String name;
        public Donor(int id, String name) { this.id = id; this.name = name; }
        public int getId() { return id; }
        public String getName() { return name; }
        @Override
        public String toString() { return name; } // For ComboBox display
    }

    public static class Donation {
        private int donationId;
        private String donorName;
        private double amount;
        private String date;
        private String purpose;

        public Donation(int donationId, String donorName, double amount, String date, String purpose) {
            this.donationId = donationId;
            this.donorName = donorName;
            this.amount = amount;
            this.date = date;
            this.purpose = purpose;
        }

        public int getDonationId() { return donationId; }
        public String getDonorName() { return donorName; }
        public double getAmount() { return amount; }
        public String getDate() { return date; }
        public String getPurpose() { return purpose; }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
