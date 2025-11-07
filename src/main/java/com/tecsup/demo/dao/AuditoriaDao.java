package com.tecsup.demo.dao;

import com.tecsup.demo.domain.entities.Auditoria;
import org.springframework.data.repository.CrudRepository;

public interface AuditoriaDao extends CrudRepository<Auditoria, Long> {
}
