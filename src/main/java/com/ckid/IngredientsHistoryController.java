package com.ckid;

import dao.IngredientsHistoryDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;
import model.IngredientHistory;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class IngredientsHistoryController implements Initializable {

    @FXML private DatePicker dpFrom;
    @FXML private DatePicker dpTo;
    @FXML private ComboBox<String> cbType;

    @FXML private TableView<IngredientHistory> tblHistory;
    @FXML private TableColumn<IngredientHistory, String> colType;
    @FXML private TableColumn<IngredientHistory, LocalDateTime> colDate;
    @FXML private TableColumn<IngredientHistory, String> colIngId;
    @FXML private TableColumn<IngredientHistory, String> colName;
    @FXML private TableColumn<IngredientHistory, String> colUnit;
    @FXML private TableColumn<IngredientHistory, Double> colQty;
    @FXML private TableColumn<IngredientHistory, String> colEmp;

    private final IngredientsHistoryDAO dao = new IngredientsHistoryDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // ComboBox: All / Import / Export
        cbType.setItems(FXCollections.observableArrayList("All", "Import", "Export"));
        cbType.setValue("All");

        // Map table columns (phải khớp getter trong model.IngredientHistory)
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("action_date"));
        colIngId.setCellValueFactory(new PropertyValueFactory<>("ingredient_id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("ingredient_name"));
        colUnit.setCellValueFactory(new PropertyValueFactory<>("unit"));
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colEmp.setCellValueFactory(new PropertyValueFactory<>("employee_id"));

        // Format Date cột
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
         LocalDateTime now = LocalDateTime.now(); // thời gian thực trên máy
        String formattedTime = now.format(fmt);
        colDate.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.format(fmt));
            }
        });

        tblHistory.setPlaceholder(new Label("No history found"));

        // Load lần đầu
        loadTable(null, null, "All");
    }

    @FXML
    private void handleSearch() {
        LocalDate fromD = dpFrom.getValue();
        LocalDate toD = dpTo.getValue();

        if (fromD != null && toD != null && fromD.isAfter(toD)) {
            new Alert(Alert.AlertType.WARNING, "From date must be before To date.").show();
            return;
        }

        LocalDateTime from = (fromD == null) ? null : fromD.atStartOfDay();
        LocalDateTime to = (toD == null) ? null : toD.atTime(LocalTime.MAX);

        String type = cbType.getValue(); // All / Import / Export
        loadTable(from, to, type);
    }

    private void loadTable(LocalDateTime from, LocalDateTime to, String type) {
        ObservableList<IngredientHistory> data =
                FXCollections.observableArrayList(dao.getHistory(from, to, type));
        tblHistory.setItems(data);
    }

    @FXML
    private void handleBack() throws Exception {
        // contentPane là StackPane trong main_layout.fxml (fx:id="contentPane")
        StackPane contentPane = (StackPane) tblHistory.getScene().lookup("#contentPane");

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ingredients.fxml"));
        Parent root = loader.load();

        contentPane.getChildren().setAll(root);
    }
}
