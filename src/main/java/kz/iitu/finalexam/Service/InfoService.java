package kz.iitu.finalexam.Service;

import kz.iitu.finalexam.model.FaqItem;

import java.util.ArrayList;

// Тексты для экрана Info / FAQ: о кофейне, как заказать, статусы заказа, вопросы и контакты.
// Всё хранится прямо здесь, база данных не нужна.
public class InfoService {

    // Контакты кофейни; пустая строка значит, что значение ещё не заполнено
    private String phone = "+77076592007 or +77788491585 or +77056177841";
    private String address = "Almaty, st.Manasa/34";

    public String getAbout() {
        return "Coffee House: order your drink and pick it up when it is ready.";
    }

    // Шаги заказа, каждый с новой строки
    public String getHowToOrder() {
        return "1) Pick a drink and size.\n"
                + "2) Add it to the cart.\n"
                + "3) Press ORDERING.\n"
                + "4) Get your receipt.";
    }

    public String getStatusesText() {
        return "Preparing: your drink is being made.\n"
                + "Ready: your drink is ready, see it in History.";
    }

    public ArrayList<FaqItem> getFaq() {
        ArrayList<FaqItem> faq = new ArrayList<>();
        faq.add(new FaqItem("Where can I see my orders?",
                "Active orders are in Ordery, finished ones in History."));
        faq.add(new FaqItem("How long does preparation take?",
                "About 5 seconds in this demo."));
        faq.add(new FaqItem("Can I cancel an order?",
                "Not yet, this feature is coming soon."));
        faq.add(new FaqItem("What if a drink is sold out?",
                "Sold out drinks are marked and cannot be added to the cart."));
        faq.add(new FaqItem("How do I see my account details?",
                "Open Profile in the menu."));
        return faq;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }
}
