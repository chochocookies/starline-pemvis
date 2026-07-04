package com.app.starline.utils;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import javax.swing.JTable;
import java.awt.Color;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Generator PDF sederhana untuk laporan (pengganti JasperReports yang lebih
 * berat). Dipakai oleh setiap tab di LaporanForm (Penjualan, Pembelian,
 * Barang Terlaris, Stok Rendah) lewat satu method generik exportTable().
 *
 * Library: OpenPDF (com.github.librepdf:openpdf) — fork ringan dari iText 4
 * dengan lisensi LGPL/MPL, dependency tunggal, kompatibel Java 8.
 */
public final class PdfReportUtil {

    private static final Font FONT_TITLE   = new Font(Font.HELVETICA, 16, Font.BOLD, new Color(0, 84, 166));
    private static final Font FONT_SUB     = new Font(Font.HELVETICA, 10, Font.NORMAL, new Color(108, 117, 125));
    private static final Font FONT_HEADER  = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
    private static final Font FONT_CELL    = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.BLACK);
    private static final Font FONT_SUMMARY = new Font(Font.HELVETICA, 10, Font.BOLD, new Color(0, 84, 166));
    private static final Color WARNA_HEADER_TABEL = new Color(0, 84, 166);
    private static final Color WARNA_BARIS_GANJIL = new Color(245, 247, 250);

    private PdfReportUtil() {}

    public static class HasilExport {
        public final boolean success;
        public final String message;
        public final String filePath;
        public HasilExport(boolean success, String message, String filePath) {
            this.success = success;
            this.message = message;
            this.filePath = filePath;
        }
    }

    /**
     * Export isi sebuah JTable (yang sedang tampil di layar, lengkap dengan
     * filter yang sedang aktif) menjadi file PDF.
     *
     * @param judulLaporan  contoh: "Laporan Penjualan"
     * @param subJudul      contoh: "Periode: 01/06/2026 - 25/06/2026" (boleh null)
     * @param ringkasan     baris ringkasan di bawah tabel, contoh total/omzet (boleh null)
     * @param table         JTable sumber data (memakai model+header yang sedang tampil)
     * @param targetFile    path file tujuan (.pdf)
     */
    public static HasilExport exportTable(String judulLaporan, String subJudul, String ringkasan,
                                           JTable table, java.io.File targetFile) {
        Document document = new Document(PageSize.A4.rotate(), 30, 30, 30, 30);
        try {
            PdfWriter.getInstance(document, new FileOutputStream(targetFile));
            document.open();

            // Header Aplikasi
            Paragraph judul = new Paragraph("Starline — Smart Retail Management System", FONT_SUB);
            judul.setAlignment(Element.ALIGN_LEFT);
            document.add(judul);

            // Judul Laporan
            Paragraph title = new Paragraph(judulLaporan, FONT_TITLE);
            title.setSpacingBefore(4);
            document.add(title);

            // Subjudul (Kompatibel Java 8: mengganti .isBlank() dengan .trim().isEmpty())
            if (subJudul != null && !subJudul.trim().isEmpty()) {
                Paragraph sub = new Paragraph(subJudul, FONT_SUB);
                sub.setSpacingAfter(10);
                document.add(sub);
            } else {
                document.add(new Paragraph(" ", FONT_SUB));
            }

            // Waktu Cetak
            String dicetak = "Dicetak: " + LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            Paragraph waktu = new Paragraph(dicetak, FONT_SUB);
            waktu.setSpacingAfter(12);
            document.add(waktu);

            // Tabel
            int kolomCount = table.getColumnCount();
            PdfPTable pdfTable = new PdfPTable(kolomCount);
            pdfTable.setWidthPercentage(100);

            // Header kolom
            for (int c = 0; c < kolomCount; c++) {
                PdfPCell cell = new PdfPCell(new Phrase(table.getColumnName(c), FONT_HEADER));
                cell.setBackgroundColor(WARNA_HEADER_TABEL);
                cell.setPadding(6);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                pdfTable.addCell(cell);
            }

            // Baris data
            int rowCount = table.getRowCount();
            for (int r = 0; r < rowCount; r++) {
                for (int c = 0; c < kolomCount; c++) {
                    // Konversi indeks view ke model agar mendukung Sorting/Filtering JTable di UI
                    int modelRow = table.convertRowIndexToModel(r);
                    Object val = table.getValueAt(modelRow, c);
                    
                    PdfPCell cell = new PdfPCell(new Phrase(val != null ? val.toString() : "-", FONT_CELL));
                    cell.setPadding(5);
                    cell.setBackgroundColor(r % 2 == 0 ? Color.WHITE : WARNA_BARIS_GANJIL);
                    pdfTable.addCell(cell);
                }
            }

            // Jika tabel kosong
            if (rowCount == 0) {
                PdfPCell empty = new PdfPCell(new Phrase("Tidak ada data untuk ditampilkan", FONT_CELL));
                empty.setColspan(kolomCount);
                empty.setHorizontalAlignment(Element.ALIGN_CENTER);
                empty.setPadding(12);
                pdfTable.addCell(empty);
            }

            document.add(pdfTable);

            // Ringkasan di bawah tabel (Kompatibel Java 8: mengganti .isBlank() dengan .trim().isEmpty())
            if (ringkasan != null && !ringkasan.trim().isEmpty()) {
                Paragraph ring = new Paragraph(ringkasan, FONT_SUMMARY);
                ring.setSpacingBefore(12);
                document.add(ring);
            }

            return new HasilExport(true, "Laporan berhasil diekspor", targetFile.getAbsolutePath());

        } catch (DocumentException | IOException e) {
            return new HasilExport(false, "Gagal membuat PDF: " + e.getMessage(), null);
        } finally {
            // Memastikan dokumen ditutup untuk mencegah file-locking jika terjadi error di tengah jalan
            if (document.isOpen()) {
                document.close();
            }
        }
    }
}
