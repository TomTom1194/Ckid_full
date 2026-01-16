/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.ckid;

import dao.CustomersDAO;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Customers;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class CustomersController {

    @FXML
    private TableView<Customers> tblCustomers;

    @FXML
    private TableColumn<Customers, Integer> colId;
    @FXML
    private TableColumn<Customers, String> colName;
    @FXML
    private TableColumn<Customers, String> colPhone;
    @FXML
    private TableColumn<Customers, String> colEmail;
    @FXML
    private TableColumn<Customers, Integer> colPoints;
    @FXML
    private TableColumn<Customers, String> colMembership;
    @FXML
    private TableColumn<Customers, String> colRegisterDate;

    @FXML
    private TextField txtSearch;

    @FXML
    private Button btnAdd;
    @FXML
    private Button btnView;
    
    private final CustomersDAO customersDAO = new CustomersDAO();

    // ✅ MASTER LIST cho search
    private final ObservableList<Customers> masterList
            = FXCollections.observableArrayList();

    private FilteredList<Customers> filteredList;

    private final DateTimeFormatter formatter
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ================= INITIALIZE =================
    @FXML
    public void initialize() {

        colId.setCellValueFactory(
                c -> new SimpleIntegerProperty(c.getValue().getId()).asObject()
        );
        colName.setCellValueFactory(
                c -> new SimpleStringProperty(c.getValue().getName())
        );
        colPhone.setCellValueFactory(
                c -> new SimpleStringProperty(c.getValue().getPhone())
        );
        colEmail.setCellValueFactory(
                c -> new SimpleStringProperty(c.getValue().getEmail())
        );
        colPoints.setCellValueFactory(
                c -> new SimpleIntegerProperty(c.getValue().getPoints()).asObject()
        );
        colMembership.setCellValueFactory(
                c -> new SimpleStringProperty(
                        c.getValue().getMembershipLevel()
                )
        );
        colRegisterDate.setCellValueFactory(
                c -> new SimpleStringProperty(
                        c.getValue().getRegisterDate().format(formatter)
                )
        );

        setupSearch();
        loadData();

        btnAdd.setOnAction(e -> openAdd());
        btnView.setOnAction(e -> openView());
    }

    // ================= DATA =================
    public void loadData() {
        masterList.clear();
        List<Customers> data = customersDAO.getAll();;
        if (data != null) {
            masterList.addAll(data);
        }
    }

    private Customers getSelected() {
        return tblCustomers.getSelectionModel().getSelectedItem();
    }

    // ================= SEARCH =================
    private void setupSearch() {

        filteredList = new FilteredList<>(masterList, p -> true);

        txtSearch.textProperty().addListener((obs, oldText, newText) -> {

            String keyword = newText.toLowerCase().trim();

            filteredList.setPredicate(c -> {

                if (keyword.isEmpty()) {
                    return true;
                }

                return String.valueOf(c.getId()).contains(keyword)
                        || (c.getName() != null && c.getName().toLowerCase().contains(keyword))
                        || (c.getPhone() != null && c.getPhone().contains(keyword))
                        || (c.getEmail() != null && c.getEmail().toLowerCase().contains(keyword));
            });
        });

        SortedList<Customers> sortedList = new SortedList<>(filteredList);
        sortedList.comparatorProperty().bind(tblCustomers.comparatorProperty());

        tblCustomers.setItems(sortedList);
    }

    // ================= ACTION =================
    private void openAdd() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/add_customer.fxml")
            );

            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Add New Customer");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            loadData();

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(
                    Alert.AlertType.ERROR,
                    "Cannot open Add Customer form!"
            ).show();
        }
    }

    private void openView() {
        Customers c = getSelected();
        if (c == null) {
            new Alert(
                    Alert.AlertType.WARNING,
                    "Please select a customer!"
            ).show();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/view_detail_customers.fxml")
            );

            Parent root = loader.load();

            ViewDetailCustomersController controller
                    = loader.getController();
            controller.setCustomer(c);
            controller.setParent(this);

            Stage stage = new Stage();
            stage.setTitle("Customer Detail");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            loadData();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
