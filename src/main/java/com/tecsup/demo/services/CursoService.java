package com.tecsup.demo.services;

import com.tecsup.demo.domain.entities.Curso;
import java.util.List;

public interface CursoService {

    public List<Curso> findAll();

    public void save(Curso curso);

    public Curso findOne(Integer id);

    public void delete(Integer id);
}
