package com.manucha.mutantdetector2025;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class MutantDetector2025ApplicationTest {

    @Test
    void mainShouldStartWithoutExceptions() {
        assertDoesNotThrow(() -> {
            MutantDetector2025Application.main(new String[]{});
        });
    }
}
