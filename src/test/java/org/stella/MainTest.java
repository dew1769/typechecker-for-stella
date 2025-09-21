package org.stella;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.nio.file.*;
import java.util.stream.*;

class MainTest {


    static Stream<String> wellTypedFiles() throws IOException {
        return Files.walk(Paths.get("tests", "well-typed"))
                .filter(p -> p.toString().endsWith(".stella"))
                .map(Path::toString);
    }

    static Stream<String> illTypedFiles() throws IOException {
        return Files.walk(Paths.get("tests", "ill-typed"))
                .filter(p -> p.toString().endsWith(".stella"))
                .map(Path::toString);
    }

    @ParameterizedTest(name = "{index} Typechecking well-typed program {0}")
    @MethodSource("wellTypedFiles")
    void testWellTyped(String filepath) throws Exception {
        String[] args = new String[0];
        final InputStream original = System.in;
        final FileInputStream fips = new FileInputStream(filepath);
        System.setIn(fips);
        try {
            Assertions.assertDoesNotThrow(() -> Main.main(args));
        } catch (Exception e) {
            System.err.println("FAILED WELL-TYPED TEST: " + filepath);
            System.err.println("Error: " + e.getMessage());
            throw e;
        }
        System.setIn(original);
    }

    @ParameterizedTest(name = "{index} Typechecking ill-typed program {0}")
    @MethodSource("illTypedFiles")
    void testIllTyped(String filepath) throws Exception {
        String[] args = new String[0];
        final FileInputStream fips = new FileInputStream(filepath);
        System.setIn(fips);

        try {
            // Change Exception class to your specific
            Exception exception = assertThrows(Exception.class, () -> Main.main(args), "Expected the type checker to fail!");
            System.out.println("Type Error: " + exception.getMessage());
        } catch (AssertionError e) {
            System.err.println("FAILED ILL-TYPED TEST (should have thrown exception): " + filepath);
            System.err.println("Error: " + e.getMessage());
            throw e;
        }
    }
}
