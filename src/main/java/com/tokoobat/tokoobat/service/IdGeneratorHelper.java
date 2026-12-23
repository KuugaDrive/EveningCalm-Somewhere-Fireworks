package com.tokoobat.tokoobat.service;

import java.util.List;

/**
 * Helper terpusat untuk membuat ID otomatis dengan format PREFIX + nomor urut 3 digit (atau lebih jika > 999).
 * Contoh: OBT001 .. OBT999 -> OBT1000.
 */
public final class IdGeneratorHelper {

    private IdGeneratorHelper() {
    }

    /**
     * Mengambil angka urutan terbesar dari daftar ID yang berawalan prefix tertentu.
     * Jika belum ada data yang cocok, mengembalikan 0 sehingga ID pertama menjadi 001.
     */
    public static long cariNomorTerakhir(String prefix, List<String> existingIds) {
        long max = 0;
        if (existingIds == null || existingIds.isEmpty()) {
            return 0;
        }
        int prefixLen = prefix.length();
        for (String id : existingIds) {
            if (id != null && id.startsWith(prefix) && id.length() > prefixLen) {
                String suffix = id.substring(prefixLen).trim();
                // Pastikan suffix hanya berisi digit agar aman bila ada ID non-standar
                if (suffix.matches("\\d+")) {
                    try {
                        long num = Long.parseLong(suffix);
                        if (num > max) {
                            max = num;
                        }
                    } catch (NumberFormatException ignored) {
                        // Abaikan jika melebihi kapasitas Long
                    }
                }
            }
        }
        return max;
    }

    /**
     * Memformat angka urutan menjadi PREFIX + minimal 3 digit (misal 1 -> OBT001, 1000 -> OBT1000).
     */
    public static String formatId(String prefix, long nomor) {
        return prefix + String.format("%03d", nomor);
    }

    /**
     * Menghasilkan ID berikutnya langsung dari daftar ID yang sudah ada.
     */
    public static String generateNextId(String prefix, List<String> existingIds) {
        long last = cariNomorTerakhir(prefix, existingIds);
        return formatId(prefix, last + 1);
    }
}
