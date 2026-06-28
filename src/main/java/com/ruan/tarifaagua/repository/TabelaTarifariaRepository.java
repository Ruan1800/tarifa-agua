package com.ruan.tarifaagua.repository;

import com.ruan.tarifaagua.domain.TabelaTarifaria;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TabelaTarifariaRepository extends JpaRepository<TabelaTarifaria, Long> {

    List<TabelaTarifaria> findByAtivoTrue();

    Optional<TabelaTarifaria> findByIdAndAtivoTrue(Long id);
}
