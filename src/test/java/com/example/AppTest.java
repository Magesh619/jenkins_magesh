
package com.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AppTest {

    @Test
    void testApplicationMessage() {

        String result = App.getMessage();

        assertEquals(
            "Hello!NUX ssolution magesh.com deployed using Jenkins CI/CD!",
            result
        );
    }
}
