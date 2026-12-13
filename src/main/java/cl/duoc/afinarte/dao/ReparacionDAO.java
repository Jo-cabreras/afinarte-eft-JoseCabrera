package cl.duoc.afinarte.dao;

import cl.duoc.afinarte.model.Propietario;
import cl.duoc.afinarte.model.ReparacionInstrumento;

import java.util.List;

public interface ReparacionDAO {
    void guardar(ReparacionInstrumento reparacion);

    void actualizar(ReparacionInstrumento reparacion);

    List<ReparacionInstrumento> listarTodas();

    void actualizarEstado(int id, String nuevoEstado);

    void eliminar(int id);

    List<Propietario> listarPropietarios();

    void guardarPropietario(Propietario propietario);
}
