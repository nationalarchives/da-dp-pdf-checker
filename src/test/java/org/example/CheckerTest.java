package org.example;

import org.apache.pdfbox.pdfwriter.compress.CompressParameters;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class CheckerTest {

    @Test
    public void testSingleValidPdf() throws IOException {
        Path pdf = createValidPdf(Files.createTempDirectory("valid"));
        List<Result> results = new Checker().checkAllFiles(pdf.toString()).toList();
        assertEquals(1, results.size());
        assertFalse(results.getFirst().isError());
    }

    @Test
    public void testSinglePdfWithTruncatedEnd() throws IOException {
        Path pdf = createInvalidPdf(Files.createTempDirectory("invalid"));
        List<Result> results = new Checker().checkAllFiles(pdf.toString()).toList();
        assertEquals(1, results.size());
        assertTrue(results.getFirst().isError());

    }

    @Test
    public void testMultipleInvalidPdfs() {
        Path directory = mkdir("invalid");
        IntStream.range(0, 10)
                .forEach(_ -> createInvalidPdf(directory));
        List<Result> results = new Checker().checkAllFiles(directory.toString()).toList();
        assertEquals(10, results.size());
        results.forEach(result -> {
            assertEquals("Missing end of file marker '%%EOF'", ((Failure) result).errorMessage());
            assertTrue(result.isError());
        });
    }

    @Test
    public void testMultipleValidPdfs() {
        Path directory = mkdir("valid");
        IntStream.range(0, 10)
                .forEach(_ -> createValidPdf(directory));
        List<Result> results = new Checker().checkAllFiles(directory.toString()).toList();
        assertEquals(10, results.size());
        results.forEach(result -> assertFalse(result.isError()));
    }

    @Test
    public void testMixedValidAndInvalidPdfs() {
        Path directory = mkdir("valid");
        IntStream.range(0, 5).forEach(_ -> createValidPdf(directory));
        IntStream.range(0, 5).forEach(_ -> createInvalidPdf(directory));
        List<Result> results = new Checker().checkAllFiles(directory.toString()).toList();
        long errorCount = results.stream().filter(Result::isError).count();
        long successCount = results.stream().filter(r -> !r.isError()).count();
        assertEquals(10, results.size());
        assertEquals(5, errorCount);
        assertEquals(5, successCount);
    }

    @Test
    public void testInvalidPath() {
        assertThrows(RuntimeException.class, () -> new Checker().checkAllFiles("invalid"));
    }

    @Test
    public void testIncorrectPageCount() {
        try (PDDocument doc = new PDDocument()) {
            var baos = new ByteArrayOutputStream();

            doc.addPage(new PDPage());
            doc.save(baos, CompressParameters.NO_COMPRESSION);

            var directory = Files.createTempDirectory("incorrect-count");
            var tempFile = Files.createTempFile(directory,"incorrect-count", ".pdf");

            byte[] pdfAsBytes = baos.toByteArray();
            String pdfAsString = baos.toString(StandardCharsets.UTF_8);
            int idx = pdfAsString.indexOf("/Count 1");
            pdfAsBytes[idx + 7] = 50;

            FileOutputStream output =  new FileOutputStream(tempFile.toFile());
            output.write(pdfAsBytes);
            output.close();

            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> new Checker().checkAllFiles(directory.toString()).toList());
            assertEquals("1-based index not found: 2", ex.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Path mkdir(String prefix) {
        try {
            return Files.createTempDirectory(prefix);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Path createInvalidPdf(Path directory) {
        try (PDDocument doc = new PDDocument()) {
            Path tempFile = Files.createTempFile(directory,"test", ".pdf");
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            doc.addPage(new PDPage());
            doc.save(baos);
            byte[] bytes = baos.toByteArray();
            byte[] truncatedBytes = Arrays.copyOfRange(bytes, 0, bytes.length - 5);
            Files.write(tempFile, truncatedBytes);
            return tempFile;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Path createValidPdf(Path directory) {
        try (PDDocument doc = new PDDocument()) {
            Path tempFile = Files.createTempFile(directory, "test", ".pdf");
            doc.addPage(new PDPage());
            doc.save(tempFile.toFile());
            return tempFile;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
