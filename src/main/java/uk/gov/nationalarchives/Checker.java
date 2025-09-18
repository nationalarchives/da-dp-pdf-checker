package uk.gov.nationalarchives;

import org.apache.commons.io.output.NullOutputStream;
import org.apache.pdfbox.io.RandomAccessReadBufferedFile;
import org.apache.pdfbox.pdfparser.PDFParser;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.rendering.PDFRenderer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Gatherers;
import java.util.stream.Stream;

public class Checker {

    public Stream<Result> checkAllFiles(String path) {
        try {
            return Files.walk(Path.of(path))
                    .filter(Files::isRegularFile)
                    .gather(Gatherers.mapConcurrent(100, Checker::check));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static Result check(Path file) {
        try {
            PDFParser parser = new PDFParser(new RandomAccessReadBufferedFile(file));
            PDDocument doc = parser.parse(false);
            PDFRenderer renderer = new PDFRenderer(doc);
            for (int i = 0; i < doc.getNumberOfPages(); i++) {
                try(NullOutputStream nos = NullOutputStream.INSTANCE) {
                    PDRectangle rectangle = doc.getPage(i).getBBox();
                    BufferedImage image = new BufferedImage(Math.round(rectangle.getWidth()), Math.round(rectangle.getHeight()), BufferedImage.TYPE_INT_RGB);
                    renderer.renderPageToGraphics(i, image.createGraphics());
                    ImageIO.write(image, "png", nos);
                }
            }
            return new Success(file);
        } catch (IOException | IndexOutOfBoundsException e) {
            return new Failure(file, e.getMessage());
        }
    }
}
