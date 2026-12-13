package cl.duoc.afinarte.model;

public class Propietario {
    private int id;
    private String codigo;
    private String nombre;

    public Propietario() {
    }

    public Propietario(String codigo, String nombre) {
        setCodigo(codigo);
        setNombre(nombre);
    }

    public Propietario(int id, String codigo, String nombre) {
        setId(id);
        setCodigo(codigo);
        setNombre(nombre);
    }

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
        if(codigo==null||codigo.trim().isEmpty()){
            throw new IllegalArgumentException("El codigo no puede ser ni nulo ni estar vacio");
        }
        this.codigo = codigo.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if(nombre==null||nombre.trim().isEmpty()){
            throw new IllegalArgumentException("El nombre no puede ser ni nulo ni estar vacio");
        }
        this.nombre = nombre.trim();
    }

    @Override
    public String toString() {
        return codigo + " - "+nombre;
    }
}
