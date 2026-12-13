package cl.duoc.afinarte.model;

public class ReparacionCuerda extends ReparacionInstrumento{
    private static final double TARIFA_BASE = 10000.0;
    private static final double COSTO_POR_PIEZA = 4000.0;
    private static final double RECARGO_CELLO = 3000.0;

    private String familia;
    private int piezasReemplazadas;

    public ReparacionCuerda() {
        super();
    }

    public ReparacionCuerda(String codigo, String descripcion, String fechaRegistro,
                            Propietario propietario, String familia, int piezasReemplazadas) {
        super(codigo, descripcion, fechaRegistro, propietario);
        setFamilia(familia);
        setPiezasReemplazadas(piezasReemplazadas);
    }

    public ReparacionCuerda(int id, String codigo, String descripcion, String fechaRegistro,
                            String estado, Propietario propietario,
                            String familia, int piezasReemplazadas) {
        super(id, codigo, descripcion, fechaRegistro, estado, propietario);
        setFamilia(familia);
        setPiezasReemplazadas(piezasReemplazadas);
    }

    public String getFamilia() {
        return familia;
    }

    public void setFamilia(String familia) {
        if (familia == null || (!"Guitarra".equals(familia) && !"Violin".equals(familia)
                && !"Cello".equals(familia))) {
            throw new IllegalArgumentException("Familia inválida. Debe ser: Guitarra, Violin o Cello.");
        }
        this.familia = familia;
    }

    public int getPiezasReemplazadas() {
        return piezasReemplazadas;
    }

    public void setPiezasReemplazadas(int piezasReemplazadas) {
        if (piezasReemplazadas < 0 || piezasReemplazadas > 5) {
            throw new IllegalArgumentException("Las piezas reemplazadas deben estar entre 0 y 5.");
        }
        this.piezasReemplazadas = piezasReemplazadas;
    }

    @Override
    public String getTipo() {
        return "Cuerda";
    }

    @Override
    public String getDetalleTecnico() {
        return "Familia: " + familia + " | Piezas: " + piezasReemplazadas;
    }

    @Override
    public double calcularValor() {
        double total = TARIFA_BASE + (piezasReemplazadas * COSTO_POR_PIEZA);
        if ("Cello".equals(familia)) {
            total += RECARGO_CELLO;
        }
        return total;
    }
}
