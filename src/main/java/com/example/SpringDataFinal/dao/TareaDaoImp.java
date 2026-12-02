package com.example.SpringDataFinal.dao;

import com.example.SpringDataFinal.entidad.Tarea;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * SIN BASE DE DATOS: las tareas se guardan en una lista en memoria.
 * Mientras la aplicación esté encendida los datos se mantienen;
 * al reiniciarla vuelven los datos de ejemplo.
 */
@Repository
public class TareaDaoImp implements TareaDao {

    private final List<Tarea> tareas = new ArrayList<>();
    private long siguienteId = 1;

    public TareaDaoImp() {
        // Datos FICTICIOS de ejemplo. Las fechas se calculan desde hoy
        // para que siempre haya tareas próximas, urgentes y vencidas.
        // Si quieres empezar con la lista vacía, borra esta línea.
        cargarDatosDeEjemplo();
    }

    @Override
    public synchronized List<Tarea> findAll() {
        return new ArrayList<>(tareas);
    }

    @Override
    public synchronized Optional<Tarea> findById(Long idt) {
        return tareas.stream().filter(t -> t.getIdt().equals(idt)).findFirst();
    }

    @Override
    public synchronized Tarea save(Tarea tarea) {
        if (tarea.getIdt() == null) {
            // Tarea nueva: le damos un id y la agregamos
            tarea.setIdt(siguienteId++);
            tareas.add(tarea);
        } else {
            // Tarea existente: la reemplazamos en su misma posición
            for (int i = 0; i < tareas.size(); i++) {
                if (tareas.get(i).getIdt().equals(tarea.getIdt())) {
                    tareas.set(i, tarea);
                }
            }
        }
        return tarea;
    }

    @Override
    public synchronized void delete(Tarea tarea) {
        tareas.removeIf(t -> t.getIdt().equals(tarea.getIdt()));
    }

    private void cargarDatosDeEjemplo() {
        agregar("Ingeniería de Software", "Informe de requerimientos",
                "Documento de requerimientos funcionales y no funcionales en PDF.", 1, false);
        agregar("Diseño y Evaluación de Proyectos", "Flujo de caja del proyecto",
                "Flujo de caja proyectado a 5 años con VAN y TIR.", 3, false);
        agregar("Programación basada en plataformas", "Proyecto final: sitio web con API",
                "Exponer la página web y explicar la API.", 6, false);
        agregar("Programación de Computadoras 2", "Práctica calificada en NetBeans",
                "CRUD con Spring Boot y arquitectura por capas.", 12, false);
        agregar("Estadística y Probabilidad", "Práctica de distribución normal",
                "Resolver los ejercicios de la tabla Z.", -2, false);
        agregar("Ingeniería de Software", "Diagrama de casos de uso",
                "Casos de uso del sistema en Enterprise Architect.", -5, true);
    }

    private void agregar(String curso, String titulo, String descripcion, int diasDesdeHoy, boolean completada) {
        Tarea t = new Tarea();
        t.setCurso(curso);
        t.setTitulo(titulo);
        t.setDescripcion(descripcion);
        t.setFechaEntrega(LocalDate.now().plusDays(diasDesdeHoy).toString());
        t.setCompletada(completada);
        save(t);
    }

}
