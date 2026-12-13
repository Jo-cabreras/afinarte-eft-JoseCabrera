package cl.duoc.afinarte.model;

public abstract class ReparacionInstrumento implements IValorizable{
    private int id;
    private String codigo;
    private String descripcion;
    private String fechaRegistro;
    private String estado;
    private Propietario propietario;

    protected ReparacionInstrumento() {
        this.estado = "Registrado";
    }

    public ReparacionInstrumento(String codigo, String descripcion,
                                 String fechaRegistro, Propietario propietario) {
        setCodigo(codigo);
        setDescripcion(descripcion);
        setFechaRegistro(fechaRegistro);
        setEstado("Registrado");
        setPropietario(propietario);
    }

    public ReparacionInstrumento(int id, String codigo, String descripcion,
                                 String fechaRegistro, String estado, Propietario propietario) {
        setId(id);
        setCodigo(codigo);
        setDescripcion(descripcion);
        setFechaRegistro(fechaRegistro);
        setEstado(estado);
        setPropietario(propietario);
    }

    public abstract String getTipo();

    public abstract String getDetalleTecnico();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código de reparación no puede ser nulo ni vacío.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!limpio.matches("^MUS-\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener formato MUS-0000 (ej: MUS-0001).");
        }
        this.codigo = limpio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción de la reparación no puede ser nula ni vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public String getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(String fechaRegistro) {
        if (fechaRegistro == null || fechaRegistro.trim().isEmpty()) {
            throw new IllegalArgumentException("La fecha de registro no puede ser nula ni vacía.");
        }
        this.fechaRegistro = fechaRegistro.trim();
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || (!"Registrado".equals(estado) && !"En proceso".equals(estado)
                && !"Listo".equals(estado) && !"Cerrado".equals(estado))) {
            throw new IllegalArgumentException("Estado no válido. Debe ser: Registrado, En proceso, Listo o Cerrado.");
        }
        this.estado = estado;
    }

    public Propietario getPropietario() {
        return propietario;
    }

    public void setPropietario(Propietario propietario) {
        if (propietario == null) {
            throw new IllegalArgumentException("Debe asociar un propietario válido.");
        }
        this.propietario = propietario;
    }

    @Override
    public String toString() {
        return "Código: " + codigo + " | Tipo: " + getTipo() + " | Estado: " + estado;
    }
}
