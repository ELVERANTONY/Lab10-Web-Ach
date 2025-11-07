package com.tecsup.demo.services;

import com.tecsup.demo.dao.CursoDao;
import com.tecsup.demo.domain.entities.Curso;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CursoServiceImpl implements CursoService {

    @Autowired
    private CursoDao cursoDao;

    @Override
    @Transactional(readOnly = true)
    public List<Curso> findAll() {
        return (List<Curso>) cursoDao.findAll();
    }

    @Override
    @Transactional
    public void save(Curso curso) {
        cursoDao.save(curso);
    }

    @Override
    @Transactional(readOnly = true)
    public Curso findOne(Integer id) {
        return cursoDao.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        cursoDao.deleteById(id);
    }
}
