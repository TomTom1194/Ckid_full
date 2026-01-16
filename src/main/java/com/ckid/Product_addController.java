package com.ckid;

import dao.ProductDAO;
import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Product;

import java.net.URL;
import java.util.ResourceBundle;

public class Product_addController implements Initializable {

    @FXML
    private ImageView productImage;
    @FXML
    private Button btnUploadImage;

    @FXML
    private TextField proID;
    @FXML
    private TextField nameproduct;
    @FXML
    private TextField category;
    @FXML
    private TextArea desc;
    @FXML
    private TextField priceM;
    @FXML
    private TextField priceL;

    @FXML
    private Button btnSave;
    @FXML
    private Button btnCancel;

    private final ProductDAO productDAO = new ProductDAO();

    private File selectedImageFile; // file người dùng chọn

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // nothing
    }

    @FXML
    private void onUploadImage(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choose image");
        fc.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.webp")
        );

        Stage stage = (Stage) btnUploadImage.getScene().getWindow();
        File f = fc.showOpenDialog(stage);
        if (f == null) {
            return;
        }

        selectedImageFile = f;

        try {
            productImage.setImage(new Image(f.toURI().toString(), true)); // preview
        } catch (Exception ex) {
            ex.printStackTrace();
            new Alert(AlertType.ERROR, "Cannot preview this image!").show();
        }
    }

    @FXML
    private void onSave(ActionEvent event) {
        String id = proID.getText() == null ? "" : proID.getText().trim();
        String name = nameproduct.getText() == null ? "" : nameproduct.getText().trim();
        String cate = category.getText() == null ? "" : category.getText().trim();
        String des = desc.getText() == null ? "" : desc.getText().trim();

        if (id.isEmpty()) {
            new Alert(AlertType.WARNING, "Product ID cannot be empty").show();
            return;
        }
        if (name.isEmpty()) {
            new Alert(AlertType.WARNING, "Name cannot be empty").show();
            return;
        }

        BigDecimal m, l;
        try {
            String mTxt = priceM.getText().trim();
            String lTxt = priceL.getText().trim();

            if (mTxt.isEmpty() || lTxt.isEmpty()) {
                new Alert(Alert.AlertType.WARNING,
                        "Please enter price for size (M and L)").show();
                return;
            }

            if (!mTxt.isEmpty()) {
                m = new BigDecimal(mTxt);
                if (m.signum() <= 0) {
                    throw new NumberFormatException();
                }
            } else {
                m = null;
            }

            if (!lTxt.isEmpty()) {
                l = new BigDecimal(lTxt);
                if (l.signum() <= 0) {
                    throw new NumberFormatException();
                }
            } else {
                l = null;
            }

        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Price must be a number greater than 0.").show();
            return;
        }

        Alert confirm = new Alert(AlertType.CONFIRMATION);
        confirm.setTitle("Confirm");
        confirm.setHeaderText("Add product?");
        confirm.setContentText(id + " - " + name);

        Optional<ButtonType> rs = confirm.showAndWait();
        if (rs.isEmpty() || rs.get() != ButtonType.OK) {
            return;
        }

        Product p = new Product(id, name, null, cate, des);

        if (selectedImageFile != null && selectedImageFile.exists()) {
            try {
                Path uploadDir = Path.of(System.getProperty("user.dir"), "uploads");
                Files.createDirectories(uploadDir);

                // lấy extension từ file thật
                String original = selectedImageFile.getName();
                String ext = "";
                int dot = original.lastIndexOf('.');
                if (dot >= 0) {
                    ext = original.substring(dot);
                }

                // đổi tên để tránh cache + trùng
                String savedName = id + "_" + System.currentTimeMillis() + ext;

                Path target = uploadDir.resolve(savedName);
                Files.copy(selectedImageFile.toPath(), target, StandardCopyOption.REPLACE_EXISTING);

                p.setImage(savedName);

            } catch (Exception ex) {
                ex.printStackTrace();
                new Alert(AlertType.ERROR, "Copy image failed!").show();
                return;
            }
        }

        boolean ok = productDAO.addProduct(p);
        if (!ok) {
            new Alert(AlertType.ERROR, "Add product failed! (ID may already exist)").show();
            return;
        }

        // save sizes
        boolean okSize = true;
        if (m != null) {
            okSize &= productDAO.upsertProductSize(id, Product.Size.M, m);
        }
        if (l != null) {
            okSize &= productDAO.upsertProductSize(id, Product.Size.L, l);
        }

        if (okSize) {
            new Alert(AlertType.INFORMATION, "Add product successful!").showAndWait();
        } else {
            new Alert(AlertType.WARNING, "Product added, but saving sizes failed!").showAndWait();
        }

        // close window
        ((Stage) btnSave.getScene().getWindow()).close();
    }

    @FXML
    private void onCancel(ActionEvent event) {
        ((Stage) btnCancel.getScene().getWindow()).close();
    }
}
