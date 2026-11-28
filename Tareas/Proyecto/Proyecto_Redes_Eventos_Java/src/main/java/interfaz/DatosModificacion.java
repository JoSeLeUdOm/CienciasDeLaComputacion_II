package interfaz;

import util.Par;

/**
 * Datos ingresados por el usuario en el diálogo de simulación.
 *
 * <p>Reemplaza al diccionario de resultado que el diálogo devuelve en el
 * proyecto en Python. Según la acción elegida, se completan unos u otros
 * campos; el controlador los interpreta.</p>
 */
public final class DatosModificacion {

    /** Acción elegida: "ancho", "capacidad", "agregar", "mover" o "propuesta". */
    private String accion;
    /** Primer valor numérico (como texto). */
    private String valor = "";
    /** Segundo valor numérico (como texto; coordenada y al mover). */
    private String valor2 = "";
    /** Si se debe reconectar el acceso a la intersección más cercana. */
    private boolean reconectar;
    /** Camino seleccionado (origen, destino) para "ancho"/"capacidad". */
    private Par<String, String> camino;
    /** Nodo de origen para "agregar". */
    private String origen;
    /** Nodo de destino para "agregar". */
    private String destino;
    /** Acceso seleccionado para "mover". */
    private String acceso;
    /** Id de la propuesta seleccionada para "propuesta". */
    private String propuesta;

    /** @return la acción elegida. */
    public String getAccion() {
        return accion;
    }

    /** @param accion acción elegida. */
    public void setAccion(String accion) {
        this.accion = accion;
    }

    /** @return el primer valor numérico (texto). */
    public String getValor() {
        return valor;
    }

    /** @param valor primer valor numérico (texto). */
    public void setValor(String valor) {
        this.valor = valor;
    }

    /** @return el segundo valor numérico (texto). */
    public String getValor2() {
        return valor2;
    }

    /** @param valor2 segundo valor numérico (texto). */
    public void setValor2(String valor2) {
        this.valor2 = valor2;
    }

    /** @return si se debe reconectar el acceso. */
    public boolean isReconectar() {
        return reconectar;
    }

    /** @param reconectar si se debe reconectar el acceso. */
    public void setReconectar(boolean reconectar) {
        this.reconectar = reconectar;
    }

    /** @return el camino seleccionado. */
    public Par<String, String> getCamino() {
        return camino;
    }

    /** @param camino camino seleccionado. */
    public void setCamino(Par<String, String> camino) {
        this.camino = camino;
    }

    /** @return el nodo de origen. */
    public String getOrigen() {
        return origen;
    }

    /** @param origen nodo de origen. */
    public void setOrigen(String origen) {
        this.origen = origen;
    }

    /** @return el nodo de destino. */
    public String getDestino() {
        return destino;
    }

    /** @param destino nodo de destino. */
    public void setDestino(String destino) {
        this.destino = destino;
    }

    /** @return el acceso seleccionado. */
    public String getAcceso() {
        return acceso;
    }

    /** @param acceso acceso seleccionado. */
    public void setAcceso(String acceso) {
        this.acceso = acceso;
    }

    /** @return el id de la propuesta seleccionada. */
    public String getPropuesta() {
        return propuesta;
    }

    /** @param propuesta id de la propuesta seleccionada. */
    public void setPropuesta(String propuesta) {
        this.propuesta = propuesta;
    }
}
