package com.higienesalud.smartsys.dao;

import com.higienesalud.smartsys.model.*;
import com.higienesalud.smartsys.exception.*;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SolicitudMaterialDao extends JpaRepository<SolicitudMaterial, Long> {
    List<SolicitudMaterial> findAllByOrderByFechaSolicitudDesc();
    Optional<SolicitudMaterial> findFirstByOrdenId(Long ordenId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SolicitudMaterial s where s.id = :id")
    Optional<SolicitudMaterial> findByIdForUpdate(@Param("id") Long id);
}
