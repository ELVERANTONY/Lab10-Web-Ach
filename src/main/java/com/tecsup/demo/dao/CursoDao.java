package com.tecsup.demo.dao;

import com.tecsup.demo.domain.entities.Curso;
import org.springframework.data.repository.CrudRepository;

public interface CursoDao extends CrudRepository<Curso, Integer> {
}
