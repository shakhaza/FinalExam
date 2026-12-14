package kz.iitu.finalexam.model;

public class Account {
    private String id;
    private String name;
    private String hash;

    public Account(String id, String name, String hash) {
        this.id = id;
        this.name = name;
        this.hash = hash;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getHash() {
        return hash;
    }
}
