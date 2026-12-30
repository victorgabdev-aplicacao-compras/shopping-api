package com.victorgabdev.shopping_api.repository;

import com.victorgabdev.shopping_api.dto.ShopReportDTO;
import com.victorgabdev.shopping_api.model.Shop;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Usa datas de 1990 para não colidir com dados do banco; a transação é desfeita ao fim de cada teste
@SpringBootTest
@Transactional
class ReportRepositoryTest {

    private static final LocalDate INICIO = LocalDate.of(1990, 1, 1);
    private static final LocalDate FIM = LocalDate.of(1990, 1, 31);

    @Autowired
    private ShopRepository shopRepository;

    private Shop primeira;
    private Shop segunda;
    private Shop terceira;

    @BeforeEach
    void setUp() {
        save(INICIO.atStartOfDay().minusSeconds(1), "1000.00");
        primeira = save(INICIO.atStartOfDay(), "10.00");
        segunda = save(LocalDateTime.of(1990, 1, 15, 12, 0), "20.00");
        terceira = save(FIM.atTime(23, 59, 59), "20.01");
        save(FIM.plusDays(1).atStartOfDay(), "1000.00");
    }

    @Test
    void filtraPorPeriodoIncluindoOsDiasDasPontas() {
        var shops = shopRepository.getShopByFilters(INICIO, FIM, null);

        assertEquals(java.util.List.of(primeira, segunda, terceira), shops);
    }

    @Test
    void filtraPorValorMinimoInclusivo() {
        var shops = shopRepository.getShopByFilters(INICIO, FIM, new BigDecimal("20.00"));

        assertEquals(java.util.List.of(segunda, terceira), shops);
    }

    @Test
    void ignoraFiltrosNulos() {
        var shops = shopRepository.getShopByFilters(null, null, null);

        assertEquals(shopRepository.count(), shops.size());
    }

    @Test
    void calculaQuantidadeTotalEMedia() {
        ShopReportDTO report = shopRepository.getReportByDate(INICIO, FIM);

        assertEquals(3, report.count());
        assertEquals(new BigDecimal("50.01"), report.total());
        assertEquals(new BigDecimal("16.67"), report.mean());
    }

    @Test
    void retornaZerosQuandoNaoHaCompras() {
        ShopReportDTO report = shopRepository.getReportByDate(LocalDate.of(1980, 1, 1), LocalDate.of(1980, 1, 2));

        assertEquals(new ShopReportDTO(0, BigDecimal.ZERO, BigDecimal.ZERO), report);
    }

    private Shop save(LocalDateTime date, String total) {
        Shop shop = new Shop();
        shop.setUserIdentifier("teste-relatorio");
        shop.setDate(date);
        shop.setTotal(new BigDecimal(total));
        return shopRepository.save(shop);
    }
}
