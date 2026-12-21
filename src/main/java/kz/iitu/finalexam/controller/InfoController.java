package kz.iitu.finalexam.controller;

import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import kz.iitu.finalexam.Service.InfoService;
import kz.iitu.finalexam.model.FaqItem;

import java.util.ArrayList;

// Экран Info / FAQ: берёт тексты из InfoService и собирает карточки
// (шаги заказа, статусы, раскрывающиеся вопросы, контакты).
public class InfoController {

    @FXML
    private Label aboutLabel;

    @FXML
    private HBox stepsBox;

    @FXML
    private Label preparingLabel;

    @FXML
    private Label readyLabel;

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
        preparingLabel.setText(infoService.getPreparingText());
        readyLabel.setText(infoService.getReadyText());

        ArrayList<String> steps = infoService.getSteps();
        for (int i = 0; i < steps.size(); i++) {
            stepsBox.getChildren().add(createStepCard(i + 1, steps.get(i)));
        }

        ArrayList<FaqItem> faq = infoService.getFaq();
        for (int i = 0; i < faq.size(); i++) {
            faqContainer.getChildren().add(createFaqCard(faq.get(i)));
        }

        phoneLabel.setText(textOrDash(infoService.getPhone()));
        addressLabel.setText(textOrDash(infoService.getAddress()));
    }

    // Карточка шага: зелёный кружок с номером и короткий текст под ним
    private VBox createStepCard(int number, String text) {
        Label numberLabel = new Label(String.valueOf(number));
        numberLabel.getStyleClass().add("info-step-number");

        Label textLabel = new Label(text);
        textLabel.getStyleClass().add("product-name");
        textLabel.setWrapText(true);

        VBox card = new VBox(10);
        card.getStyleClass().add("cart-item");
        card.setPrefWidth(150);
        card.setMaxWidth(Double.MAX_VALUE);
        card.getChildren().addAll(numberLabel, textLabel);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    // Карточка FAQ: по клику на вопрос ответ показывается или прячется
    private VBox createFaqCard(FaqItem item) {
        Label questionLabel = new Label(item.getQuestion());
        questionLabel.getStyleClass().add("product-name");
        questionLabel.setWrapText(true);
        questionLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(questionLabel, Priority.ALWAYS);

        final Label arrowLabel = new Label("+");
        arrowLabel.getStyleClass().add("info-faq-arrow");

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getChildren().addAll(questionLabel, arrowLabel);

        final Label answerLabel = new Label(item.getAnswer());
        answerLabel.getStyleClass().add("secondary-text");
        answerLabel.setWrapText(true);
        answerLabel.setVisible(false);
        answerLabel.setManaged(false);

        VBox card = new VBox(8);
        card.getStyleClass().add("cart-item");
        card.getStyleClass().add("info-faq-card");
        card.setCursor(Cursor.HAND);
        card.getChildren().addAll(header, answerLabel);

        card.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                boolean open = !answerLabel.isVisible();
                answerLabel.setVisible(open);
                answerLabel.setManaged(open);
                if (open) {
                    arrowLabel.setText("-");
                } else {
                    arrowLabel.setText("+");
                }
            }
        });
        return card;
    }

    // Если контакт не заполнен, показываем прочерк
    private String textOrDash(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "-";
        }
        return text;
    }
}
