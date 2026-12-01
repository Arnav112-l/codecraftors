import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.io.*;
import java.nio.file.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for the Shell implementation.
 * Focuses on unit tests of core methods that can be reliably tested.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ShellTest {

    @TempDir
    Path tempDir;

    // Unit Tests - Direct method testing

    @Test
    @Order(1)
    @DisplayName("Test tokenize method with single quotes")
    void testTokenizeSingleQuotes() {
        List<String> tokens = Main.tokenize("echo 'hello world'");
        assertEquals(2, tokens.size(), "Should have 2 tokens");
        assertEquals("echo", tokens.get(0));
        assertEquals("hello world", tokens.get(1));
    }

    @Test
    @Order(2)
    @DisplayName("Test tokenize method with double quotes")
    void testTokenizeDoubleQuotes() {
        List<String> tokens = Main.tokenize("echo \"hello world\"");
        assertEquals(2, tokens.size(), "Should have 2 tokens");
        assertEquals("echo", tokens.get(0));
        assertEquals("hello world", tokens.get(1));
    }

    @Test
    @Order(3)
    @DisplayName("Test tokenize method with backslash escaping")
    void testTokenizeEscape() {
        List<String> tokens = Main.tokenize("echo hello\\ world");
        assertEquals(2, tokens.size(), "Should have 2 tokens");
        assertEquals("echo", tokens.get(0));
        assertEquals("hello world", tokens.get(1));
    }

    @Test
    @Order(4)
    @DisplayName("Test tokenize method with multiple words")
    void testTokenizeMultiple() {
        List<String> tokens = Main.tokenize("echo foo bar baz");
        assertEquals(4, tokens.size(), "Should have 4 tokens");
        assertEquals("echo", tokens.get(0));
        assertEquals("foo", tokens.get(1));
        assertEquals("bar", tokens.get(2));
        assertEquals("baz", tokens.get(3));
    }

    @Test
    @Order(5)
    @DisplayName("Test tokenize with empty string")
    void testTokenizeEmpty() {
        List<String> tokens = Main.tokenize("");
        assertEquals(0, tokens.size(), "Empty string should produce no tokens");
    }

    @Test
    @Order(6)
    @DisplayName("Test tokenize with only spaces")
    void testTokenizeSpaces() {
        List<String> tokens = Main.tokenize("   ");
        assertEquals(0, tokens.size(), "Only spaces should produce no tokens");
    }

    @Test
    @Order(7)
    @DisplayName("Test double quote escaping in tokenizer")
    void testDoubleQuoteEscaping() {
        List<String> tokens = Main.tokenize("echo \"hello\\\"world\"");
        assertEquals(2, tokens.size());
        assertEquals("echo", tokens.get(0));
        assertEquals("hello\"world", tokens.get(1), "Should preserve escaped quote");
    }

    @Test
    @Order(8)
    @DisplayName("Test double quote with backslash escaping")
    void testDoubleQuoteBackslash() {
        List<String> tokens = Main.tokenize("echo \"line\\\\break\"");
        assertEquals(2, tokens.size());
        assertEquals("echo", tokens.get(0));
        assertEquals("line\\break", tokens.get(1), "Should preserve escaped backslash");
    }

    @Test
    @Order(9)
    @DisplayName("Test tokenize with multiple quoted sections")
    void testTokenizeMultipleQuoted() {
        List<String> tokens = Main.tokenize("echo 'first' \"second\" third");
        assertEquals(4, tokens.size());
        assertEquals("echo", tokens.get(0));
        assertEquals("first", tokens.get(1));
        assertEquals("second", tokens.get(2));
        assertEquals("third", tokens.get(3));
    }

    @Test
    @Order(10)
    @DisplayName("Test splitOnPipes method")
    void testSplitOnPipes() {
        List<String> segments = Main.splitOnPipes("echo hello | cat | grep h");
        assertEquals(3, segments.size(), "Should have 3 segments");
        assertEquals("echo hello", segments.get(0));
        assertEquals("cat", segments.get(1));
        assertEquals("grep h", segments.get(2));
    }

    @Test
    @Order(11)
    @DisplayName("Test splitOnPipes with single command")
    void testSplitOnPipesSingle() {
        List<String> segments = Main.splitOnPipes("echo hello");
        assertEquals(1, segments.size(), "Should have 1 segment");
        assertEquals("echo hello", segments.get(0));
    }

    @Test
    @Order(12)
    @DisplayName("Test splitOnPipes preserves pipes in single quotes")
    void testSplitOnPipesInSingleQuotes() {
        List<String> segments = Main.splitOnPipes("echo 'hello | world' | cat");
        assertEquals(2, segments.size(), "Should have 2 segments");
        assertTrue(segments.get(0).contains("'hello | world'"), "Pipe in quotes should be preserved");
        assertEquals("cat", segments.get(1));
    }

    @Test
    @Order(13)
    @DisplayName("Test splitOnPipes preserves pipes in double quotes")
    void testSplitOnPipesInDoubleQuotes() {
        List<String> segments = Main.splitOnPipes("echo \"hello | world\" | cat");
        assertEquals(2, segments.size(), "Should have 2 segments");
        assertTrue(segments.get(0).contains("\"hello | world\""), "Pipe in quotes should be preserved");
    }

    @Test
    @Order(14)
    @DisplayName("Test splitOnPipes with escaped pipe")
    void testSplitOnPipesEscaped() {
        List<String> segments = Main.splitOnPipes("echo hello\\| | cat");
        assertEquals(2, segments.size(), "Should have 2 segments");
        assertTrue(segments.get(0).contains("hello\\|"), "Escaped pipe should be preserved");
    }

    @Test
    @Order(15)
    @DisplayName("Test isBuiltin method for builtin commands")
    void testIsBuiltinTrue() {
        assertTrue(Main.isBuiltin("echo"), "echo should be builtin");
        assertTrue(Main.isBuiltin("exit"), "exit should be builtin");
        assertTrue(Main.isBuiltin("type"), "type should be builtin");
        assertTrue(Main.isBuiltin("pwd"), "pwd should be builtin");
        assertTrue(Main.isBuiltin("cd"), "cd should be builtin");
        assertTrue(Main.isBuiltin("jobs"), "jobs should be builtin");
    }

    @Test
    @Order(16)
    @DisplayName("Test isBuiltin method for external commands")
    void testIsBuiltinFalse() {
        assertFalse(Main.isBuiltin("ls"), "ls should not be builtin");
        assertFalse(Main.isBuiltin("cat"), "cat should not be builtin");
        assertFalse(Main.isBuiltin("grep"), "grep should not be builtin");
        assertFalse(Main.isBuiltin("sed"), "sed should not be builtin");
    }

    @Test
    @Order(17)
    @DisplayName("Test isBuiltin with non-existent command")
    void testIsBuiltinNonExistent() {
        assertFalse(Main.isBuiltin("nonexistentcommand"), "non-existent should not be builtin");
    }

    @Test
    @Order(18)
    @DisplayName("Test findInPath finds common commands")
    void testFindInPathSuccess() {
        String lsPath = Main.findInPath("ls");
        assertNotNull(lsPath, "Should find ls in PATH");
        assertTrue(lsPath.contains("ls"), "Path should contain ls");
        assertTrue(new File(lsPath).exists(), "Path should exist");
        assertTrue(new File(lsPath).canExecute(), "File should be executable");
    }

    @Test
    @Order(19)
    @DisplayName("Test findInPath returns null for non-existent command")
    void testFindInPathFailure() {
        String nonExistent = Main.findInPath("nonexistentcommand123xyz");
        assertNull(nonExistent, "Should not find nonexistent command");
    }

    @Test
    @Order(20)
    @DisplayName("Test findInPath finds cat command")
    void testFindInPathCat() {
        String catPath = Main.findInPath("cat");
        assertNotNull(catPath, "Should find cat in PATH");
        assertTrue(catPath.contains("cat"), "Path should contain cat");
    }

    // Integration Tests - Basic functionality

    @Test
    @Order(21)
    @DisplayName("Integration: Test shell can be instantiated")
    void testShellInstantiation() {
        // This just tests that Main class exists and can be loaded
        assertDoesNotThrow(() -> {
            Class<?> mainClass = Class.forName("Main");
            assertNotNull(mainClass);
        });
    }

    @Test
    @Order(22)
    @DisplayName("Integration: Test shell has main method")
    void testShellHasMainMethod() throws Exception {
        Class<?> mainClass = Class.forName("Main");
        var method = mainClass.getMethod("main", String[].class);
        assertNotNull(method, "Main method should exist");
        assertTrue(java.lang.reflect.Modifier.isPublic(method.getModifiers()), 
                  "Main method should be public");
        assertTrue(java.lang.reflect.Modifier.isStatic(method.getModifiers()), 
                  "Main method should be static");
    }

    @Test
    @Order(23)
    @DisplayName("Integration: Test tokenize handles complex nested quotes")
    void testTokenizeComplexQuoting() {
        // Test a complex real-world scenario
        List<String> tokens = Main.tokenize("echo \"It's a 'nice' day\" 'He said \"hello\"' world");
        assertEquals(4, tokens.size());
        assertEquals("echo", tokens.get(0));
        assertEquals("It's a 'nice' day", tokens.get(1));
        assertEquals("He said \"hello\"", tokens.get(2));
        assertEquals("world", tokens.get(3));
    }

    @Test
    @Order(24)
    @DisplayName("Integration: Test splitOnPipes with complex pipeline")
    void testSplitPipesComplex() {
        String cmd = "cat file.txt | grep 'pattern with | pipe' | wc -l | cat";
        List<String> segments = Main.splitOnPipes(cmd);
        assertEquals(4, segments.size());
        assertTrue(segments.get(1).contains("'pattern with | pipe'"), 
                  "Quoted pipe should be preserved");
    }

    @Test
    @Order(25)
    @DisplayName("Integration: Test tokenize with redirections")
    void testTokenizeWithRedirections() {
        List<String> tokens = Main.tokenize("echo hello > output.txt");
        assertTrue(tokens.size() >= 3, "Should have at least 3 tokens");
        assertTrue(tokens.contains("echo"), "Should contain echo");
        assertTrue(tokens.contains("hello"), "Should contain hello");
        assertTrue(tokens.contains(">") || tokens.stream().anyMatch(t -> t.contains(">")), 
                  "Should contain > operator");
    }
}
