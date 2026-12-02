package com.example.SpringDataFinal.dao;

import com.example.SpringDataFinal.entidad.Tarea;
import java.util.List;
import java.util.Optional;

/**
 * Mismos métodos que usábamos del CrudRepository (findAll, findById, save, delete),
 * pero implementados a mano con una lista porque no hay base de datos.
 */
public interface TareaDao {

    List<Tarea> findAll();

    Optional<Tarea> findById(Long idt);

    Tarea save(Tarea tarea);

    void delete(Tarea tarea);

}
