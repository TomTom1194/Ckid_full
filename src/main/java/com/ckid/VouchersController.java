/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java
 */
package com.ckid;

import dao.VoucherDAO;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Voucher;

import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.event.ActionEvent;

public class VouchersController {

    @FXML
    private TableView<Voucher> tblVoucher;

    @FXML
    private TableColumn<Voucher, Integer> colId;
    @FXML
    private TableColumn<Voucher, String> colCode;
    @FXML
    private TableColumn<Voucher, String> colDiscountType;
    @FXML
    private TableColumn<Voucher, String> colDiscountValue;
    @FXML
    private TableColumn<Voucher, String> colStartDate;
    @FXML
    private TableColumn<Voucher, String> colEndDate;
    @FXML
    private TextField txtSearch;
    
    private VoucherDAO dao = new VoucherDAO();

    private FilteredList<Voucher> filteredList;

    private final ObservableList<Voucher> voucherList
            = FXCollections.observableArrayList();

    private final DateTimeFormatter formatter
            = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // ================= INITIALIZE =================
    @FXML
    public void initialize() {

        colId.setCellValueFactory(
                v -> new SimpleIntegerProperty(v.getValue().getId()).asObject()
        );
        colCode.setCellValueFactory(
                v -> new SimpleStringProperty(v.getValue().getCode())
        );
        colDiscountType.setCellValueFactory(
                v -> new SimpleStringProperty(v.getValue().getDiscountType())
        );
        colDiscountValue.setCellValueFactory(
                v -> new SimpleStringProperty(
                        String.valueOf(v.getValue().getDiscountValue())
                )
        );
        colStartDate.setCellValueFactory(
                v -> new SimpleStringProperty(
                        v.getValue().getStartDate().format(formatter)
                )
        );
        colEndDate.setCellValueFactory(
                v -> new SimpleStringProperty(
                        v.getValue().getEndDate().format(formatter)
                )
        );
        setupSearch();
        loadData();
    }

    // ================= DATA =================
    private void loadData() {
        voucherList.clear();
        List<Voucher> data = dao.getAll();
        if (data != null) {
            voucherList.addAll(data);
        }
    }

    private Voucher getSelected() {
        return tblVoucher.getSelectionModel().getSelectedItem();
    }

    // ================= ACTION =================
    @FXML
    private void handleAdd() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/add_voucher.fxml")
            );

            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Add Voucher");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            loadData();

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(
                    Alert.AlertType.ERROR,
                    "Cannot open Add Voucher form!"
            ).show();
        }
    }

    @FXML
    private void handleViewDetail() {
        Voucher v = getSelected();
        if (v == null) {
            new Alert(
                    Alert.AlertType.WARNING,
                    "Please select a voucher!"
            ).show();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/view_detail_voucher.fxml")
            );

            Parent root = loader.load();

            ViewDetailVoucherController controller
                    = loader.getController();
            controller.setVoucher(v);

            Stage stage = new Stage();
            stage.setTitle("Voucher Detail");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            loadData();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDelete() {
        Voucher v = getSelected();
        if (v == null) {
            new Alert(
                    Alert.AlertType.WARNING,
                    "Please select a voucher to delete!"
            ).show();
            return;
        }

        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete this voucher?",
                ButtonType.YES,
                ButtonType.NO
        );

        if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            if (dao.delete(v.getId())) {
                loadData();
            } else {
                new Alert(
                        Alert.AlertType.ERROR,
                        "Delete failed!"
                ).show();
            }
        }
    }

    void openEditVoucher(Voucher voucher) {
        throw new UnsupportedOperationException("Not supported yet."); 
    }

    private void setupSearch() {

        filteredList = new FilteredList<>(voucherList, p -> true);

        txtSearch.textProperty().addListener((obs, oldText, newText) -> {

            String keyword = newText.toLowerCase().trim();

            filteredList.setPredicate(v -> {

                if (keyword.isEmpty()) {
                    return true;
                }

                return String.valueOf(v.getId()).contains(keyword)
                        || (v.getCode() != null
                        && v.getCode().toLowerCase().contains(keyword))
                        || (v.getDiscountType() != null
                        && v.getDiscountType().toLowerCase().contains(keyword));
            });
        });

        SortedList<Voucher> sortedList = new SortedList<>(filteredList);
        sortedList.comparatorProperty().bind(tblVoucher.comparatorProperty());

        tblVoucher.setItems(sortedList);
    }

}
