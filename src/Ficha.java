public class Ficha {
    int izquierda;
    int derecha;

    public Ficha(int i, int d) {
        this.izquierda = i;
        this.derecha = d;
    }

    public boolean encaja(int valor) {
        return izquierda == valor || derecha == valor;
    }

    public void voltear() {
        int tmp = izquierda;
        izquierda = derecha;
        derecha = tmp;
    }

    @Override
    public String toString() {
        return "[" + izquierda + "|" + derecha + "]";
    }
}
