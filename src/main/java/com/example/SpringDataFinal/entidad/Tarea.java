package com.example.SpringDataFinal.entidad;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Una tarea o entrega académica.
 * No lleva @Entity ni @Table porque NO usamos base de datos:
 * los objetos se guardan en una lista en memoria (ver TareaDaoImp).
 */
@Data
@NoArgsConstructor
public class Tarea {

    private Long idt;
    private String curso;
    private String titulo;
    private String descripcion;
    private String fechaEntrega;   // formato yyyy-MM-dd (el mismo del <input type="date">)
    private boolean completada;

    // No se escribe: lo calcula el servicio cada vez que se consulta
    // (negativo = vencida, 0 = vence hoy, 1 = mañana...)
    private Long diasRestantes;

}
