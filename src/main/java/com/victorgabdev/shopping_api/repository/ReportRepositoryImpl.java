package com.victorgabdev.shopping_api.repository;

import com.victorgabdev.shopping_api.dto.ShopReportDTO;
import com.victorgabdev.shopping_api.model.Shop;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Consultas de relatório. Filtros nulos são ignorados e as datas são inclusivas.
 */
@Slf4j
public class ReportRepositoryImpl implements ReportRepository {

    private final EntityManager entityManager;

    public ReportRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<Shop> getShopByFilters(LocalDate dataInicio, LocalDate dataFim, BigDecimal valorMinimo) {
        log.debug("Consulta de compras: dataInicio={}, dataFim={}, valorMinimo={}", dataInicio, dataFim, valorMinimo);
        return createQuery("select s from Shop s", " order by s.date, s.id", Shop.class,
                dataInicio, dataFim, valorMinimo)
                .getResultList();
    }

    @Override
    public ShopReportDTO getReportByDate(LocalDate dataInicio, LocalDate dataFim) {
        log.debug("Relatório de compras: dataInicio={}, dataFim={}", dataInicio, dataFim);
        Object[] result = createQuery("select count(s), sum(s.total) from Shop s", "", Object[].class,
                dataInicio, dataFim, null)
                .getSingleResult();

        int count = Math.toIntExact((Long) result[0]);
        // Sem compras no período, sum retorna null
        BigDecimal total = count == 0 ? BigDecimal.ZERO : (BigDecimal) result[1];
        BigDecimal mean = count == 0
                ? BigDecimal.ZERO
                : total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
        return new ShopReportDTO(count, total, mean);
    }

    private <T> TypedQuery<T> createQuery(String select, String orderBy, Class<T> type,
                                          LocalDate dataInicio, LocalDate dataFim, BigDecimal valorMinimo) {
        List<String> conditions = new ArrayList<>();
        Map<String, Object> parameters = new HashMap<>();
        if (dataInicio != null) {
            conditions.add("s.date >= :inicio");
            parameters.put("inicio", dataInicio.atStartOfDay());
        }
        if (dataFim != null) {
            conditions.add("s.date < :fim");
            parameters.put("fim", dataFim.plusDays(1).atStartOfDay());
        }
        if (valorMinimo != null) {
            conditions.add("s.total >= :valorMinimo");
            parameters.put("valorMinimo", valorMinimo);
        }

        String where = conditions.isEmpty() ? "" : " where " + String.join(" and ", conditions);
        TypedQuery<T> query = entityManager.createQuery(select + where + orderBy, type);
        parameters.forEach(query::setParameter);
        return query;
    }
}
