package com.ckid;

import dao.DashboardDAO;
import java.math.BigDecimal;
import java.net.URL;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.beans.property.*;

public class DashboardController implements Initializable {

    // ===== Section 1 (cards) =====
    @FXML
    private Label lblRevenueToday;
    @FXML
    private Label lblRevenueHint;
    @FXML
    private Label lblOrdersToday;
    @FXML
    private Label lblOrdersHint;
    @FXML
    private Label lblNewCustomers7d;

    // ===== Header range selector (for bar chart) =====
    @FXML
    private ComboBox<String> cbRevenueRange;

    // ===== Section 2 (BarChart) =====
    @FXML
    private BarChart<String, Number> barRevenue30d;
    @FXML
    private CategoryAxis xDayAxis;
    @FXML
    private NumberAxis yRevenueAxis;

    // ===== Section 3 (Pie + Table) =====
    @FXML
    private PieChart pieOrdersByCategory;
    // Nếu bạn thêm custom legend trong FXML:
    private HBox boxPieLegend;

    @FXML
    private TableView<ProductRankRow> tbProductRanking;
    @FXML
    private TableColumn<ProductRankRow, Number> colRank;
    @FXML
    private TableColumn<ProductRankRow, String> colProductName;
    @FXML
    private TableColumn<ProductRankRow, Number> colOrderQty;

    private Label lblBarHint;
    @FXML
    private Label lblPieHint;
    @FXML
    private Label lblRankHint;
    @FXML
    private Label lblTableFooter;

    private DashboardDAO dashDAO = new DashboardDAO();

    private final NumberFormat nfVn = NumberFormat.getNumberInstance(new Locale("vi", "VN"));

    // Fixed colors by category
    private static final LinkedHashMap<String, String> PIE_COLORS = new LinkedHashMap<>();

    static {
        PIE_COLORS.put("MILK TEA", "#6366F1"); // Indigo
        PIE_COLORS.put("COFFEE", "#A16207"); // Brown/Amber
        PIE_COLORS.put("JUICE", "#22C55E"); // Green
        PIE_COLORS.put("SMOOTHIE", "#EC4899"); // Pink
        PIE_COLORS.put("CAKE", "#F59E0B"); // Orange
        PIE_COLORS.put("SNACK", "#0EA5E9"); // Sky
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // ===== Setup ComboBox range =====
        if (cbRevenueRange != null) {
            cbRevenueRange.getItems().setAll("Last 30 days",
                    "Last 3 months",
                    "Last 6 months",
                    "Last 9 months",
                    "Last 12 months");
            cbRevenueRange.getSelectionModel().select("Last 30 days");
            cbRevenueRange.setOnAction(e -> reloadAll());;
        }

        // ===== Setup Table columns =====
        if (colRank != null) {
            colRank.setCellValueFactory(c -> c.getValue().rankProperty());
        }
        if (colProductName != null) {
            colProductName.setCellValueFactory(c -> c.getValue().productNameProperty());
        }
        if (colOrderQty != null) {
            colOrderQty.setCellValueFactory(c -> c.getValue().orderQtyProperty());
        }

        
        loadSummaryCards();   // lấy DB
        reloadAll();

        // Some hint text (optional)
        if (lblBarHint != null) {
            lblBarHint.setText("(unit: VND)");
        }
        if (lblPieHint != null) {
            lblPieHint.setText("(quantity)");
        }
        if (lblRankHint != null) {
            lblRankHint.setText("(ranking)");
        }
        if (lblTableFooter != null) {
            lblTableFooter.setText("Ranking based on total order quantity per product name.");
        }
    }

    private void loadSummaryCards() {
        lblRevenueToday.setText(nfVn.format(dashDAO.getRevenueToday()) + " đ");
        lblOrdersToday.setText(String.valueOf(dashDAO.getOrdersToday()));
        lblNewCustomers7d.setText(String.valueOf(dashDAO.getNewCustomersLastNDays(7)));
    }

    
    

    private void buildPieLegendBox() {
        boxPieLegend.getChildren().clear();

        for (Map.Entry<String, String> e : PIE_COLORS.entrySet()) {
            String cate = e.getKey();
            String color = e.getValue();

            HBox item = new HBox(6);
            item.setStyle("-fx-alignment: CENTER_LEFT;");

            Region dot = new Region();
            dot.getStyleClass().add("legend-color");
            dot.setStyle("-fx-background-color: " + color + ";");

            Label lb = new Label(cate);
            lb.getStyleClass().add("legend-text");

            item.getChildren().addAll(dot, lb);
            boxPieLegend.getChildren().add(item);
        }
    }

    // ===================== Table Row Model =====================
    public static class ProductRankRow {

        private final IntegerProperty rank = new SimpleIntegerProperty();
        private final StringProperty productName = new SimpleStringProperty();
        private final IntegerProperty orderQty = new SimpleIntegerProperty();

        public ProductRankRow(int rank, String productName, int orderQty) {
            this.rank.set(rank);
            this.productName.set(productName);
            this.orderQty.set(orderQty);
        }

        public IntegerProperty rankProperty() {
            return rank;
        }

        public StringProperty productNameProperty() {
            return productName;
        }

        public IntegerProperty orderQtyProperty() {
            return orderQty;
        }
    }

    private void applyPieColorsAndLegend() {
        Platform.runLater(() -> {

            for (PieChart.Data d : pieOrdersByCategory.getData()) {
                String cate = d.getName();
                String color = PIE_COLORS.getOrDefault(cate, "#9CA3AF");
                if (d.getNode() != null) {
                    d.getNode().setStyle("-fx-pie-color: " + color + ";");
                }
            }

            Set<javafx.scene.Node> legendItems = pieOrdersByCategory.lookupAll(".chart-legend-item");
            for (javafx.scene.Node n : legendItems) {
                if (n instanceof javafx.scene.control.Label) {
                    javafx.scene.control.Label lb = (javafx.scene.control.Label) n;

                    String cate = lb.getText();
                    String color = PIE_COLORS.getOrDefault(cate, "#9CA3AF");

                    javafx.scene.Node g = lb.getGraphic(); // usually Region
                    if (g != null) {
                        // Force solid filled circle with same color
                        g.setStyle(
                                "-fx-background-color: " + color + ";"
                                + "-fx-background-insets: 0;"
                                + "-fx-background-radius: 100;"
                                + "-fx-padding: 6;"
                                + "-fx-border-color: transparent;"
                                + "-fx-border-radius: 100;"
                        );
                    }
                }
            }
        });
    }

    private void reloadAll() {
        LocalDate[] range = getRangeDates();
        LocalDate from = range[0];
        LocalDate to = range[1];

        reloadRevenueChart(from, to);
        loadPie(from, to);
        loadRanking(from, to);
    }
    
    private LocalDate[] getRangeDates() {
        LocalDate to = LocalDate.now();

        String choice = (cbRevenueRange == null || cbRevenueRange.getValue() == null)
                ? "Last 30 days"
                : cbRevenueRange.getValue();

        LocalDate from;
        switch (choice) {
            case "Last 3 months":
                from = to.minusMonths(3).plusDays(1);
                break;
            case "Last 6 months":
                from = to.minusMonths(6).plusDays(1);
                break;
            case "Last 9 months":
                from = to.minusMonths(9).plusDays(1);
                break;
            case "Last 12 months":
                from = to.minusMonths(12).plusDays(1);
                break;
            default:
                from = to.minusDays(29);
                break;
        }

        return new LocalDate[]{from, to};
    }

    // ===================== BarChart =====================
    private void reloadRevenueChart(LocalDate from, LocalDate to) {
        if (barRevenue30d == null) return;

        barRevenue30d.getData().clear();

        String choice = cbRevenueRange == null ? "Last 30 days" : cbRevenueRange.getValue();

        XYChart.Series<String, Number> s = new XYChart.Series<>();

        if ("Last 30 days".equals(choice)) {
            Map<LocalDate, Long> map = dashDAO.getRevenueByDay(from, to);

            // fill missing days = 0
            for (int i = 0; i < 30; i++) {
                LocalDate d = to.minusDays(29 - i);
                long revenue = map.getOrDefault(d, 0L);
                String label = String.format("%02d-%02d", d.getMonthValue(), d.getDayOfMonth());
                s.getData().add(new XYChart.Data<>(label, revenue));
            }

            if (xDayAxis != null) xDayAxis.setLabel("Day");
        } else {
            Map<YearMonth, Long> map = dashDAO.getRevenueByMonth(from, to);

            YearMonth end = YearMonth.from(to);
            YearMonth start = YearMonth.from(from);

            YearMonth cur = start;
            while (!cur.isAfter(end)) {
                long revenue = map.getOrDefault(cur, 0L);
                String label = cur.getYear() + "-" + String.format("%02d", cur.getMonthValue());
                s.getData().add(new XYChart.Data<>(label, revenue));
                cur = cur.plusMonths(1);
            }

            if (xDayAxis != null) xDayAxis.setLabel("Month");
        }

        barRevenue30d.getData().add(s);
        if (yRevenueAxis != null) yRevenueAxis.setLabel("Revenue");
    }

    // ===================== PieChart =====================
    private void loadPie(LocalDate from, LocalDate to) {
        if (pieOrdersByCategory == null) return;

        Map<String, Integer> db = dashDAO.getOrderQtyByCategory(from, to);

        ObservableList<PieChart.Data> data = FXCollections.observableArrayList();
        // giữ đúng thứ tự + luôn có đủ 6 category (kể cả =0)
        for (String cate : PIE_COLORS.keySet()) {
            data.add(new PieChart.Data(cate, db.getOrDefault(cate, 0)));
        }

        pieOrdersByCategory.setData(data);

        // bạn muốn “bỏ mấy text xung quanh” => tắt label trên miếng pie
        pieOrdersByCategory.setLabelsVisible(false);
        pieOrdersByCategory.setLegendVisible(true);

        applyPieColorsAndLegend(); // giữ hàm bạn đã sửa màu legend theo PIE_COLORS
    }

    // ===================== Ranking =====================
    private void loadRanking(LocalDate from, LocalDate to) {
        if (tbProductRanking == null) return;
        tbProductRanking.setItems(dashDAO.getProductRanking(from, to));
    }

}
