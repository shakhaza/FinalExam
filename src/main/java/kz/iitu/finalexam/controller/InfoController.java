package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import kz.iitu.finalexam.Service.InfoService;
import kz.iitu.finalexam.model.FaqItem;

import java.util.ArrayList;

// Экран Info / FAQ: берёт тексты из InfoService и раскладывает их по секциям,
// а каждый вопрос FAQ рисует отдельной карточкой.
public class InfoController {

    @FXML
    private Label aboutLabel;

    @FXML
    private Label howToOrderLabel;

    @FXML
    private Label statusesLabel;

    @FXML
    private VBox faqContainer;

    @FXML
    private Label phoneLabel;

    @FXML
    private Label addressLabel;

    private InfoService infoService = new InfoService();

    @FXML
    public void initialize() {
        aboutLabel.setText(infoService.getAbout());
        howToOrderLabel.setText(infoService.getHowToOrder());
        statusesLabel.setText(infoService.getStatusesText());

        ArrayList<FaqItem> faq = infoService.getFaq();
        for (int i = 0; i < faq.size(); i++) {
            faqContainer.getChildren().add(createFaqCard(faq.get(i)));
        }

        // Если значение пустое, остаётся только подпись "Phone:" / "Address:"
        phoneLabel.setText("Phone: " + infoService.getPhone());
        addressLabel.setText("Address: " + infoService.getAddress());
    }

    // Карточка FAQ: вопрос жирным, ответ серым текстом под ним
    private VBox createFaqCard(FaqItem item) {
        Label questionLabel = new Label(item.getQuestion());
        questionLabel.getStyleClass().add("product-name");
        questionLabel.setWrapText(true);

        Label answerLabel = new Label(item.getAnswer());
        answerLabel.getStyleClass().add("secondary-text");
        answerLabel.setWrapText(true);

        VBox card = new VBox(4);
        card.getStyleClass().add("cart-item");
        card.getChildren().addAll(questionLabel, answerLabel);
        return card;
    }
}
