package kz.iitu.finalexam.Service;

import kz.iitu.finalexam.model.FaqItem;

import java.util.ArrayList;

// Тексты для экрана Info / FAQ: о кофейне, шаги заказа, статусы, вопросы и контакты.
// Всё хранится прямо здесь, база данных не нужна.
public class InfoService {

    // Контакты кофейни
    private String phone = "+77076592007 or +77788491585 or +77056177841";
    private String address = "Almaty, st.Manasa/34";

    public String getAbout() {
        return "Order your drink and pick it up when it is ready.";
    }

    // Шаги заказа: каждый шаг показывается отдельной карточкой с номером
    public ArrayList<String> getSteps() {
        ArrayList<String> steps = new ArrayList<>();
        steps.add("Pick a drink and size");
        steps.add("Add it to the cart");
        steps.add("Press ORDERING");
        steps.add("Get your receipt");
        return steps;
    }

    public String getPreparingText() {
        return "Your drink is being made.";
    }

    public String getReadyText() {
        return "Your drink is ready to pick up.";
    }

    public ArrayList<FaqItem> getFaq() {
        ArrayList<FaqItem> faq = new ArrayList<>();
        faq.add(new FaqItem("Where can I see my orders?",
                "All your orders are in History."));
        faq.add(new FaqItem("How long does preparation take?",
                "About 5 seconds in this demo. Open History to see the status."));
        faq.add(new FaqItem("Can I cancel an order?",
                "Not yet, this feature is coming soon."));
        faq.add(new FaqItem("What if a drink is sold out?",
                "Sold out drinks are marked and cannot be added to the cart."));
        faq.add(new FaqItem("How do I see my account details?",
                "Click your name at the top right."));
        return faq;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }
}
