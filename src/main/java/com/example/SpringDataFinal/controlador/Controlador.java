package com.example.SpringDataFinal.controlador;

import com.example.SpringDataFinal.entidad.Tarea;
import com.example.SpringDataFinal.servicio.TareaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@CrossOrigin(origins = "*")
@Controller
public class Controlador {

    @Autowired
    private TareaService tarserv;

    // ============================ VISTA ============================

    @GetMapping("/login")
    public String Login() {
        return "login";
    }

    // Cada opcion del menu abre su propia pagina (templates/NombrePagina.html)

    @GetMapping("/")
    public String Iniciar(Model model, @AuthenticationPrincipal OAuth2User usuario) {
        model.addAttribute("nombre", usuario != null ? usuario.getAttribute("name") : "");
        return "Inicio";
    }

    @GetMapping("/registrar")
    public String Registrar(Model model, @AuthenticationPrincipal OAuth2User usuario) {
        model.addAttribute("nombre", usuario != null ? usuario.getAttribute("name") : "");
        return "RegistrarTarea";
    }

    @GetMapping("/pendientes")
    public String Pendientes(Model model, @AuthenticationPrincipal OAuth2User usuario) {
        model.addAttribute("nombre", usuario != null ? usuario.getAttribute("name") : "");
        return "Pendientes";
    }

    @GetMapping("/completadas")
    public String Completadas(Model model, @AuthenticationPrincipal OAuth2User usuario) {
        model.addAttribute("nombre", usuario != null ? usuario.getAttribute("name") : "");
        return "Completadas";
    }

    // ============================= API =============================

    @Operation(summary = "Listar todas las tareas",
            description = "Retorna en JSON todas las tareas: primero las pendientes y luego las completadas, "
            + "ordenadas por fecha de entrega. Cada tarea trae los días que faltan (diasRestantes).")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de tareas (puede estar vacía)",
                content = @Content(mediaType = "application/json",
                        array = @ArraySchema(schema = @Schema(implementation = Tarea.class))))
    })
    @GetMapping("/api/tareas")
    public ResponseEntity<List<Tarea>> ListarAPI() {
        return ResponseEntity.ok(tarserv.ListaTareas());
    }

    @Operation(summary = "Listar tareas pendientes",
            description = "Retorna solo las tareas que aún no se completan, de la entrega más próxima a la más lejana.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de tareas pendientes (puede estar vacía)",
                content = @Content(mediaType = "application/json",
                        array = @ArraySchema(schema = @Schema(implementation = Tarea.class))))
    })
    @GetMapping("/api/tareas/pendientes")
    public ResponseEntity<List<Tarea>> PendientesAPI() {
        return ResponseEntity.ok(tarserv.ListaPendientes());
    }

    @Operation(summary = "Buscar una tarea por su id")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Tarea encontrada",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = Tarea.class))),
        @ApiResponse(responseCode = "404", description = "No existe una tarea con ese id", content = @Content)
    })
    @GetMapping("/api/tareas/{idt}")
    public ResponseEntity<Tarea> BuscarAPI(@PathVariable Long idt) {
        return ResponseEntity.ok(tarserv.Buscar(idt));
    }

    @Operation(summary = "Registrar una tarea",
            description = "Recibe curso, título, descripción y fecha de entrega (yyyy-MM-dd). La tarea nueva empieza pendiente.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Tarea registrada",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = Tarea.class))),
        @ApiResponse(responseCode = "400", description = "Falta el curso, el título o la fecha, o la fecha no es válida",
                content = @Content)
    })
    @PostMapping("/api/tareas")
    public ResponseEntity<Tarea> GrabarAPI(@RequestBody Tarea tarea) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tarserv.Grabar(tarea));
    }

    @Operation(summary = "Corregir una tarea", description = "Actualiza curso, título, descripción y fecha de entrega.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Tarea corregida",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = Tarea.class))),
        @ApiResponse(responseCode = "400", description = "Datos incompletos o fecha no válida", content = @Content),
        @ApiResponse(responseCode = "404", description = "No existe una tarea con ese id", content = @Content)
    })
    @PutMapping("/api/tareas/{idt}")
    public ResponseEntity<Tarea> ActualizarAPI(@PathVariable Long idt, @RequestBody Tarea tarea) {
        return ResponseEntity.ok(tarserv.Actualizar(idt, tarea));
    }

    @Operation(summary = "Marcar una tarea como completada o pendiente",
            description = "Ejemplo: PUT /api/tareas/3/estado?completada=true")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Estado actualizado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = Tarea.class))),
        @ApiResponse(responseCode = "404", description = "No existe una tarea con ese id", content = @Content)
    })
    @PutMapping("/api/tareas/{idt}/estado")
    public ResponseEntity<Tarea> EstadoAPI(@PathVariable Long idt, @RequestParam boolean completada) {
        return ResponseEntity.ok(tarserv.CambiarEstado(idt, completada));
    }

    @Operation(summary = "Borrar una tarea")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Tarea borrada", content = @Content),
        @ApiResponse(responseCode = "404", description = "No existe una tarea con ese id", content = @Content)
    })
    @DeleteMapping("/api/tareas/{idt}")
    public ResponseEntity<Void> BorrarAPI(@PathVariable Long idt) {
        tarserv.Borrar(idt);
        return ResponseEntity.noContent().build();
    }

}
