package cl.duoc.afinarte.repository;

import cl.duoc.afinarte.dao.ReparacionDAO;
import cl.duoc.afinarte.model.Propietario;
import cl.duoc.afinarte.model.ReparacionInstrumento;

import java.util.List;
import java.util.stream.Collectors;

public class ReparacionRepository {
    private final ReparacionDAO reparacionDAO;

    public ReparacionRepository(ReparacionDAO reparacionDAO) {
        if (reparacionDAO == null) {
            throw new IllegalArgumentException("El DAO de reparaciones no puede ser nulo.");
        }
        this.reparacionDAO = reparacionDAO;
    }

    public void registrarReparacion(ReparacionInstrumento nueva) {
        if (nueva == null) {
            throw new IllegalArgumentException("La reparación a registrar no puede ser nula.");
        }
        boolean existeCodigo = reparacionDAO.listarTodas().stream()
                .anyMatch(r -> r.getCodigo().equalsIgnoreCase(nueva.getCodigo()));
        if (existeCodigo) {
            throw new IllegalArgumentException("Ya existe una reparación registrada con el código: " + nueva.getCodigo());
        }
        reparacionDAO.guardar(nueva);
    }

    public void actualizarReparacion(ReparacionInstrumento editada) {
        if (editada == null || editada.getId() <= 0) {
            throw new IllegalArgumentException("La reparación a actualizar no es válida.");
        }
        if ("Cerrado".equals(editada.getEstado())) {
            throw new IllegalStateException("No se puede editar una reparación en estado Cerrado.");
        }
        boolean codigoDuplicado = reparacionDAO.listarTodas().stream()
                .anyMatch(r -> r.getId() != editada.getId()
                        && r.getCodigo().equalsIgnoreCase(editada.getCodigo()));
        if (codigoDuplicado) {
            throw new IllegalArgumentException("Ya existe otra reparación con el código: " + editada.getCodigo());
        }
        reparacionDAO.actualizar(editada);
    }

    public List<ReparacionInstrumento> obtenerTodas() {
        return reparacionDAO.listarTodas();
    }

    public void avanzarEstado(ReparacionInstrumento reparacion) {
        if (reparacion == null) {
            throw new IllegalArgumentException("Debe seleccionar una reparación.");
        }
        String siguienteEstado = switch (reparacion.getEstado()) {
            case "Registrado" -> "En proceso";
            case "En proceso" -> "Listo";
            case "Listo" -> "Cerrado";
            case "Cerrado" -> throw new IllegalStateException("La reparación ya se encuentra en estado Cerrado.");
            default -> throw new IllegalStateException("Estado actual desconocido: " + reparacion.getEstado());
        };
        reparacionDAO.actualizarEstado(reparacion.getId(), siguienteEstado);
    }

    public void eliminarReparacion(ReparacionInstrumento reparacion) {
        if (reparacion == null) {
            throw new IllegalArgumentException("Debe seleccionar una reparación para eliminar.");
        }
        if ("Cerrado".equals(reparacion.getEstado())) {
            throw new IllegalStateException("No se puede eliminar una reparación que ya está en estado Cerrado.");
        }
        reparacionDAO.eliminar(reparacion.getId());
    }

    public List<Propietario> obtenerPropietarios() {
        return reparacionDAO.listarPropietarios();
    }

    public void registrarPropietario(Propietario nuevo) {
        if (nuevo == null) {
            throw new IllegalArgumentException("El propietario no puede ser nulo.");
        }
        boolean existeCodigo = reparacionDAO.listarPropietarios().stream()
                .anyMatch(p -> p.getCodigo().equalsIgnoreCase(nuevo.getCodigo()));
        if (existeCodigo) {
            throw new IllegalArgumentException("Ya existe un propietario con el código: " + nuevo.getCodigo());
        }
        reparacionDAO.guardarPropietario(nuevo);
    }

    public List<ReparacionInstrumento> filtrar(String textoBusqueda, String tipoFiltro, String estadoFiltro) {
        String termino = (textoBusqueda == null) ? "" : textoBusqueda.trim().toLowerCase();

        return reparacionDAO.listarTodas().stream()
                .filter(r -> termino.isEmpty()
                        || r.getCodigo().toLowerCase().contains(termino)
                        || r.getPropietario().getNombre().toLowerCase().contains(termino))
                .filter(r -> tipoFiltro == null || "Todos".equalsIgnoreCase(tipoFiltro)
                        || r.getTipo().equalsIgnoreCase(tipoFiltro))
                .filter(r -> estadoFiltro == null || "Todos".equalsIgnoreCase(estadoFiltro)
                        || r.getEstado().equalsIgnoreCase(estadoFiltro))
                .collect(Collectors.toList());
    }

    public double calcularMontoTotal(List<ReparacionInstrumento> lista) {
        if (lista == null || lista.isEmpty()) {
            return 0.0;
        }
        return lista.stream()
                .mapToDouble(ReparacionInstrumento::calcularValor)
                .sum();
    }
}
