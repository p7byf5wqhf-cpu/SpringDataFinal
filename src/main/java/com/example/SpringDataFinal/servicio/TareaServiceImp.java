package com.example.SpringDataFinal.servicio;

import com.example.SpringDataFinal.dao.TareaDao;
import com.example.SpringDataFinal.entidad.Tarea;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TareaServiceImp implements TareaService {

    @Autowired
    private TareaDao tardao;

    // Primero las pendientes y después las completadas; dentro de cada grupo, por fecha de entrega
    private static final Comparator<Tarea> POR_ESTADO_Y_FECHA = Comparator
            .comparing(Tarea::isCompletada)
            .thenComparing(Tarea::getFechaEntrega);

    @Override
    public List<Tarea> ListaTareas() {
        List<Tarea> lista = tardao.findAll();
        lista.forEach(this::calcularDiasRestantes);
        lista.sort(POR_ESTADO_Y_FECHA);
        return lista;
    }

    @Override
    public List<Tarea> ListaPendientes() {
        // Las que NO están completadas, de la más próxima a la más lejana
        return ListaTareas().stream()
                .filter(t -> !t.isCompletada())
                .toList();
    }

    @Override
    public Tarea Buscar(Long idt) {
        Tarea tarea = tardao.findById(idt)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No existe la tarea con id " + idt));
        calcularDiasRestantes(tarea);
        return tarea;
    }

    @Override
    public Tarea Grabar(Tarea tarea) {
        validar(tarea);
        tarea.setIdt(null);          // el id lo asigna el DAO
        tarea.setCompletada(false);  // toda tarea nueva empieza pendiente
        Tarea grabada = tardao.save(tarea);
        calcularDiasRestantes(grabada);
        return grabada;
    }

    @Override
    public Tarea Actualizar(Long idt, Tarea datos) {
        validar(datos);
        Tarea tarea = Buscar(idt);   // si no existe lanza 404
        tarea.setCurso(datos.getCurso());
        tarea.setTitulo(datos.getTitulo());
        tarea.setDescripcion(datos.getDescripcion());
        tarea.setFechaEntrega(datos.getFechaEntrega());
        tardao.save(tarea);
        calcularDiasRestantes(tarea);
        return tarea;
    }

    @Override
    public Tarea CambiarEstado(Long idt, boolean completada) {
        Tarea tarea = Buscar(idt);
        tarea.setCompletada(completada);
        tardao.save(tarea);
        return tarea;
    }

    @Override
    public void Borrar(Long idt) {
        Tarea tarea = Buscar(idt);   // si no existe lanza 404
        tardao.delete(tarea);
    }

    // ===================== reglas del negocio =====================

    /** Días que faltan para la entrega: negativo = vencida, 0 = hoy. */
    private void calcularDiasRestantes(Tarea tarea) {
        LocalDate entrega = LocalDate.parse(tarea.getFechaEntrega());
        tarea.setDiasRestantes(ChronoUnit.DAYS.between(LocalDate.now(), entrega));
    }

    /** Si falta un dato obligatorio la API responde 400 (Bad Request) con el mensaje. */
    private void validar(Tarea tarea) {
        if (tarea.getCurso() == null || tarea.getCurso().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El curso es obligatorio");
        }
        if (tarea.getTitulo() == null || tarea.getTitulo().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El título de la tarea es obligatorio");
        }
        if (tarea.getFechaEntrega() == null || tarea.getFechaEntrega().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha de entrega es obligatoria");
        }
        try {
            LocalDate.parse(tarea.getFechaEntrega().trim());
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La fecha de entrega debe tener el formato yyyy-MM-dd");
        }
        tarea.setCurso(tarea.getCurso().trim());
        tarea.setTitulo(tarea.getTitulo().trim());
        tarea.setFechaEntrega(tarea.getFechaEntrega().trim());
        tarea.setDescripcion(tarea.getDescripcion() == null ? "" : tarea.getDescripcion().trim());
    }

}
