package kz.iitu.finalexam.service;

import kz.iitu.finalexam.model.user.InviteCode;

import java.security.SecureRandom;
import java.util.Objects;
import java.util.Random;

/**
 * Генерирует случайные коды приглашения из заглавных букв и цифр без похожих символов (0/O, 1/I).
 */
public class InviteCodeGenerator {

    static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final Random random;

    public InviteCodeGenerator() {
        this(new SecureRandom());
    }

    public InviteCodeGenerator(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    public String next() {
        StringBuilder code = new StringBuilder(InviteCode.LENGTH);
        for (int i = 0; i < InviteCode.LENGTH; i++) {
            code.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return code.toString();
    }
}
