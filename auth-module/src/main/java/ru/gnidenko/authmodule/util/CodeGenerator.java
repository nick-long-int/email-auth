package ru.gnidenko.authmodule.util;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
@RequiredArgsConstructor
public class CodeGenerator {

    private final Random random;

    public String generate() {
        int min = 100_000;
        int max = 999_999;
        return String.valueOf(
            random.nextInt((max - min) + 1) + min
        );
    }
}
