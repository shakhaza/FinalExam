package kz.iitu.finalexam.service;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InviteCodeGeneratorTest {

    @Test
    void codesHaveEightReadableCharacters() {
        InviteCodeGenerator generator = new InviteCodeGenerator();

        for (int i = 0; i < 200; i++) {
            String code = generator.next();
            assertTrue(code.matches("[A-Z0-9]{8}"), code);
            assertTrue(code.chars().noneMatch(c -> c == '0' || c == 'O' || c == '1' || c == 'I'), code);
        }
    }

    @Test
    void codesAreRandom() {
        InviteCodeGenerator generator = new InviteCodeGenerator();
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            codes.add(generator.next());
        }
        assertEquals(1000, codes.size());
    }

    @Test
    void sameSeedGivesSameCodes() {
        assertEquals(new InviteCodeGenerator(new Random(7)).next(), new InviteCodeGenerator(new Random(7)).next());
    }
}
