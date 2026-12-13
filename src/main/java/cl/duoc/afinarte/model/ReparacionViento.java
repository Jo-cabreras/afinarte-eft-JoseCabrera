package cl.duoc.afinarte.model;

public class ReparacionViento extends ReparacionInstrumento {
    private static final double TARIFA_BASE = 14000.0;
    private static final double COSTO_POR_LLAVE = 2500.0;
    private static final double RECARGO_MADERA = 4000.0;

    private String material;
    private int llavesRevisadas;

    public ReparacionViento() {
        super();
    }

    public ReparacionViento(String codigo, String descripcion, String fechaRegistro,
                            Propietario propietario, String material, int llavesRevisadas) {
        super(codigo, descripcion, fechaRegistro, propietario);
        setMaterial(material);
        setLlavesRevisadas(llavesRevisadas);
    }

    public ReparacionViento(int id, String codigo, String descripcion, String fechaRegistro,
                            String estado, Propietario propietario,
                            String material, int llavesRevisadas) {
        super(id, codigo, descripcion, fechaRegistro, estado, propietario);
        setMaterial(material);
        setLlavesRevisadas(llavesRevisadas);
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        if (material == null || (!"Madera".equals(material) && !"Metal".equals(material))) {
            throw new IllegalArgumentException("Material inválido. Debe ser: Madera o Metal.");
        }
        this.material = material;
    }

    public int getLlavesRevisadas() {
        return llavesRevisadas;
    }

    public void setLlavesRevisadas(int llavesRevisadas) {
        if (llavesRevisadas < 1 || llavesRevisadas > 24) {
            throw new IllegalArgumentException("Las llaves revisadas deben estar entre 1 y 24.");
        }
        this.llavesRevisadas = llavesRevisadas;
    }

    @Override
    public String getTipo() {
        return "Viento";
    }

    @Override
    public String getDetalleTecnico() {
        return "Material: " + material + " | Llaves: " + llavesRevisadas;
    }

    @Override
    public double calcularValor() {
        double total = TARIFA_BASE + (llavesRevisadas * COSTO_POR_LLAVE);
        if ("Madera".equals(material)) {
            total += RECARGO_MADERA;
        }
        return total;
    }
}
