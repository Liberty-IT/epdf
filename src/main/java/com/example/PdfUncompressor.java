package com.example;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfObject;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.PdfStream;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.PdfName;
import com.itextpdf.kernel.pdf.WriterProperties;

import java.io.File;
import java.io.IOException;
import java.util.zip.Inflater;
import java.io.ByteArrayOutputStream;

public class PdfUncompressor {

    public static void main(String[] args) {
        String src = "firstpage.pdf";
        String dest = "firstpage_readable.pdf";

        File file = new File(src);
        if (!file.exists()) {
            System.err.println("Source file not found: " + src);
            return;
        }

        try {
            WriterProperties wp = new WriterProperties().setCompressionLevel(0);
            PdfDocument pdfDoc = new PdfDocument(new PdfReader(src), new PdfWriter(dest, wp));

            long numberOfObjects = pdfDoc.getNumberOfPdfObjects();
            System.out.println("Processing " + numberOfObjects + " objects...");

            for (int i = 1; i <= numberOfObjects; i++) {
                PdfObject obj = pdfDoc.getPdfObject(i);
                if (obj != null && obj.isStream()) {
                    PdfStream stream = (PdfStream) obj;
                PdfObject filter = stream.get(PdfName.Filter);

                    if (PdfName.FlateDecode.equals(filter) || (filter instanceof com.itextpdf.kernel.pdf.PdfArray && ((com.itextpdf.kernel.pdf.PdfArray)filter).contains(PdfName.FlateDecode))) {
                        try {
                            // Use iText's built-in decoding
                            byte[] decompressed = stream.getBytes(true); // true = decoded
                            
                            if (decompressed != null && decompressed.length > 0) {
                                System.out.println("Decompressed object " + i + " size=" + decompressed.length);
                                stream.setData(decompressed);
                                stream.remove(PdfName.Filter);
                                stream.remove(PdfName.Length); 
                                stream.remove(PdfName.DecodeParms);
                                System.out.println("Uncompressed object " + i);
                            } else {
                                System.out.println("Failed to uncompress object " + i + " (decoded empty or null)");
                            }
                        } catch (Exception e) {
                            System.out.println("Failed to uncompress object " + i + ": " + e.getMessage());
                            e.printStackTrace();
                        }
                    } else if (filter != null) {
                        System.out.println("Skipping object " + i + " with filter " + filter);
                    }
                }
            }

            pdfDoc.close();
            System.out.println("Saved uncompressed PDF to " + dest);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static byte[] decompress(byte[] data) {
        // Try with standard ZLIB header
        byte[] result = decompressWithInflater(data, new Inflater());
        if (result == null) {
            // Try with raw Deflate (no header)
            result = decompressWithInflater(data, new Inflater(true));
        }
        return result;
    }

    private static byte[] decompressWithInflater(byte[] data, Inflater inflater) {
        inflater.setInput(data);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream(data.length);
        byte[] buffer = new byte[1024];
        try {
            while (!inflater.finished()) {
                int count = inflater.inflate(buffer);
                outputStream.write(buffer, 0, count);
                if (count == 0 && !inflater.finished()) {
                    if (inflater.needsInput()) {
                        break;
                    }
                }
            }
            outputStream.close();
            return outputStream.toByteArray();
        } catch (Exception e) {
             // e.printStackTrace();
            return null;
        } finally {
            inflater.end();
        }
    }
}
