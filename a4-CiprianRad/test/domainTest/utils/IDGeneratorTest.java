package domainTest.utils;

import domain.IDGenerator.IDGenerator;
import org.junit.jupiter.api.*;
import java.io.*;
import static org.junit.jupiter.api.Assertions.*;

public class IDGeneratorTest {

    private static final String TEST_FILE = "test_id.txt";

    @BeforeEach
    void setUp() throws IOException {
        try (FileWriter fw = new FileWriter(TEST_FILE, false)) {
            fw.write("100");
        }
    }

    @AfterEach
    void tearDown() {
        new File(TEST_FILE).delete();
    }

    @Test
    void testReadFileReturnsValue() {
        IDGenerator gen = new IDGenerator(TEST_FILE);
        assertEquals(100, gen.ReadFile());
    }

    @Test
    void testReadFileEmptyReturnsDefault() throws IOException {
        try (FileWriter fw = new FileWriter(TEST_FILE, false)) {
            fw.write("");
        }
        IDGenerator gen = new IDGenerator(TEST_FILE);
        assertEquals(100, gen.ReadFile());
    }

    @Test
    void testReadFileNegativeThrowsAndResets() throws IOException {
        try (FileWriter fw = new FileWriter(TEST_FILE, false)) {
            fw.write("-5");
        }
        IDGenerator gen = new IDGenerator(TEST_FILE);
        assertEquals(100, gen.ReadFile(), "Should reset to default for negative value");
    }

    @Test
    void testReadFileInvalidNumberResets() throws IOException {
        try (FileWriter fw = new FileWriter(TEST_FILE, false)) {
            fw.write("abc");
        }
        IDGenerator gen = new IDGenerator(TEST_FILE);
        assertEquals(100, gen.ReadFile());
    }

    @Test
    void testWriteFileWritesCorrectly() throws IOException {
        IDGenerator gen = new IDGenerator(TEST_FILE);
        gen.WriteFile(123);

        try (BufferedReader reader = new BufferedReader(new FileReader(TEST_FILE))) {
            String line = reader.readLine();
            assertEquals("123", line);
        }
    }

    @Test
    void testFileNotFoundHandledGracefully() {
        IDGenerator gen = new IDGenerator("nonexistent_path/test.txt");
        assertDoesNotThrow(gen::ReadFile);
    }
}

