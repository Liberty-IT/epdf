package com.example;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.canvas.parser.PdfTextExtractor;

import java.io.File;
import java.io.IOException;

public class PdfReaderApp {

    public static void main(String[] args) {
        String pdfPath = "EFTA01150379.pdf";
        File file = new File(pdfPath);

        if (!file.exists()) {
            System.err.println("Error: PDF file not found at " + file.getAbsolutePath());
            return;
        }

        try (PdfDocument pdfDoc = new PdfDocument(new PdfReader(pdfPath))) {
            int numberOfPages = pdfDoc.getNumberOfPages();
            if (numberOfPages > 0) {
                // Extract text from the first page (page numbers are 1-based)
                String text = PdfTextExtractor.getTextFromPage(pdfDoc.getPage(1));
                System.out.println("--- Text from Page 1 ---");
                System.out.println(text);
                System.out.println("------------------------");

                // Save first page to a new PDF
                com.itextpdf.kernel.pdf.WriterProperties writerProperties = new com.itextpdf.kernel.pdf.WriterProperties();
                writerProperties.setCompressionLevel(0); // NO_COMPRESSION
                try (PdfDocument newPdf = new PdfDocument(new com.itextpdf.kernel.pdf.PdfWriter("firstpage.pdf", writerProperties))) {
                    pdfDoc.copyPagesTo(1, 1, newPdf);
                    System.out.println("Saved first page to firstpage.pdf (uncompressed)");
                }
            } else {
                System.out.println("The PDF has no pages.");
            }
        } catch (IOException e) {
            System.err.println("Error reading PDF: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
