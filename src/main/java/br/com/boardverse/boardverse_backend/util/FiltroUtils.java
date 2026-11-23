package br.com.boardverse.boardverse_backend.util;

import java.util.List;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;

public final class FiltroUtils {

    private FiltroUtils() {
    }

    public static void likeIgnoreCase(List<Predicate> p, CriteriaBuilder cb, Expression<String> campo, String valor) {
        if (valor != null && !valor.isBlank()) {
            p.add(cb.like(cb.lower(campo), "%" + valor.trim().toLowerCase() + "%"));
        }
    }
}
