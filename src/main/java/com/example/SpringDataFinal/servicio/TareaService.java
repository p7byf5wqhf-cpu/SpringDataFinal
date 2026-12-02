package com.example.SpringDataFinal.servicio;

import com.example.SpringDataFinal.entidad.Tarea;
import java.util.List;

public interface TareaService {

    public List<Tarea> ListaTareas();

    public List<Tarea> ListaPendientes();

    public Tarea Buscar(Long idt);

    public Tarea Grabar(Tarea tarea);

    public Tarea Actualizar(Long idt, Tarea tarea);

    public Tarea CambiarEstado(Long idt, boolean completada);

    public void Borrar(Long idt);

}
