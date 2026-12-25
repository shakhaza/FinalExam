package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import kz.iitu.finalexam.model.OrderItem;
import kz.iitu.finalexam.model.Receipt;

import java.util.ArrayList;


public class ReceiptController {

    @FXML
    private VBox receiptBox;

    private DashboardController dashboard;

    public void showReceipt(Receipt receipt, DashboardController dashboard) {
        this.dashboard = dashboard;

        addLine("Order " + receipt.getNumber(), "product-name");
        addLine(receipt.getCreatedAt(), "secondary-text");
        addLine("Customer: " + receipt.getCustomerName(), "product-stock");

        ArrayList<OrderItem> items = receipt.getItems();
        for (int i = 0; i < items.size(); i++)
            addLine(receipt.getItemLine(items.get(i)), "product-stock");

        addLine("Total: " + receipt.getTotal() + " KZT", "product-price");
    }

    // Кнопка New order: убираем чек, снова показываем корзину
    @FXML
    private void newOrder() {
        dashboard.closeReceipt();
    }

    private void addLine(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        receiptBox.getChildren().add(label);
    }
}
