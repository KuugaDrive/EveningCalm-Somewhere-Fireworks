package com.tokoobat.tokoobat.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IdGeneratorHelperTest {

    @Test
    @DisplayName("Jika tabel kosong, ID dimulai dari 001")
    void testKosongMulaiDari001() {
        assertEquals("OBT001", IdGeneratorHelper.generateNextId("OBT", Collections.emptyList()));
        assertEquals("SUP001", IdGeneratorHelper.generateNextId("SUP", Collections.emptyList()));
        assertEquals("TRX001", IdGeneratorHelper.generateNextId("TRX", Collections.emptyList()));
        assertEquals("PLG001", IdGeneratorHelper.generateNextId("PLG", Collections.emptyList()));
        assertEquals("DTL001", IdGeneratorHelper.generateNextId("DTL", Collections.emptyList()));
    }

    @Test
    @DisplayName("Nomor urut bertambah +1 dari ID terakhir dan berlanjut mulus setelah 999 ke 1000+")
    void testUrutDanMelewati999() {
        assertEquals("OBT027", IdGeneratorHelper.generateNextId("OBT", List.of("OBT001", "OBT026")));
        assertEquals("OBT1000", IdGeneratorHelper.generateNextId("OBT", List.of("OBT998", "OBT999")));
        assertEquals("OBT1001", IdGeneratorHelper.generateNextId("OBT", List.of("OBT999", "OBT1000")));
    }
}
