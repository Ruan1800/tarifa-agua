package com.ruan.tarifaagua.repository;

import com.ruan.tarifaagua.domain.Categoria;
import com.ruan.tarifaagua.domain.CategoriaTarifaria;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CategoriaTarifariaRepository extends JpaRepository<CategoriaTarifaria, Long> {

    @Query("""
            SELECT c FROM CategoriaTarifaria c
            JOIN c.tabela t
            WHERE c.categoria = :categoria
              AND t.ativo = true
            ORDER BY t.dataVigencia DESC, t.id DESC
            """)
    List<CategoriaTarifaria> buscarVigentePorCategoria(
            @Param("categoria") Categoria categoria, Pageable pageable);

    default Optional<CategoriaTarifaria> buscarVigentePorCategoria(Categoria categoria) {
        return buscarVigentePorCategoria(categoria, Pageable.ofSize(1)).stream().findFirst();
    }
}
