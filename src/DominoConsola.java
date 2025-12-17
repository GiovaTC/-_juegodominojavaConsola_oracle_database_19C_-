import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.*;


public class DominoConsola {

    private static final String URL =
            "jdbc:oracle:thin:@//localhost:1521/orcl";
    private static final String USER = "system";
    private static final String PASSWORD = "Tapiero123";

    private static List<Ficha> pozo = new ArrayList<>();
    private static List<Ficha> jugador = new ArrayList<>();
    private static List<Ficha> cpu = new ArrayList<>();
    private static LinkedList<Ficha> mesa = new LinkedList<>();

    public static void main(String[] args) {
        inicializarFichas();
        repartir();
        jugar();
    }

    private static void inicializarFichas() {
        for (int i = 0; i<= 6; i++) {
            for (int j = i; j <= 6; j++) {
                pozo.add(new Ficha(i,j));
            }
        }
        Collections.shuffle(pozo);
    }

    private static void repartir() {
        for (int i = 0; i < 7; i++) {
            jugador.add(pozo.remove(0));
            cpu.add(pozo.remove(0));
        }
    }

    private static void jugar() {
        boolean turnoJugador = true;
        int pasesConsecutivos = 0;

        mesa.add(jugador.remove(0));

        while (true) {
            System.out.println("\nMesa: " + mesa);
            System.out.println("Tus fichas: " + jugador);

            if (turnoJugador) {
                boolean jugo = false;
                for (Iterator<Ficha> it = jugador.iterator(); it.hasNext(); ) {
                    Ficha f = it.next();
                    if (colocarFicha(f)) {
                        it.remove();
                        jugo = true;
                        pasesConsecutivos = 0;
                        break;
                    }
                }
                if (!jugo) {
                    pasesConsecutivos++;
                    System.out.println("Jugador pasa.");
                }
                if (jugador.isEmpty()) {
                    finalizar("JUGADOR");
                    return;
                }
            } else {
                boolean jugo = false;
                for (Iterator<Ficha> it = cpu.iterator(); it.hasNext(); ) {
                    Ficha f = it.next();
                    if (colocarFicha(f)) {
                        it.remove();
                        jugo = true;
                        pasesConsecutivos = 0;
                        break;
                    }
                }
                if (!jugo) {
                    pasesConsecutivos++;
                    System.out.println("Cpu pasa.");
                }
                if (cpu.isEmpty()) {
                    finalizar("CPU");
                    return;
                }
            }

            if (pasesConsecutivos >= 2) {
                finalizar("EMPATE");
                return;
            }

            turnoJugador = !turnoJugador;
        }
    }

    private static boolean colocarFicha(Ficha f) {
        int izquierdaMesa = mesa.getFirst().izquierda;
        int derechaMesa = mesa.getLast().derecha;

        if (f.derecha == izquierdaMesa) {
            mesa.addFirst(f);
            return true;
        }
        if (f.izquierda == izquierdaMesa) {
            f.voltear();
            mesa.addFirst(f);
            return true;
        }
        if (f.izquierda == derechaMesa) {
            mesa.addLast(f);
            return true;
        }
        if (f.derecha == derechaMesa) {
            f.voltear();
            mesa.addLast(f);
            return true;
        }
        return false;
    }

    private static void finalizar(String ganador) {
        System.out.println("\nJuego terminado. Ganador: " + ganador);
        System.out.println("Fichas Jugador: " + jugador.size());
        System.out.println("Fichas CPU: " + cpu.size());

        guardarResultadoBD(ganador, jugador.size(), cpu.size());
    }

    private static void guardarResultadoBD(
            String ganador,
            int fichasJugador,
            int fichasCPU) {

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             CallableStatement cs =
                     conn.prepareCall("{ call SP_GUARDAR_DOMINO(?,?,?) }")) {

            cs.setString(1, ganador);
            cs.setInt(2, fichasJugador);
            cs.setInt(3, fichasCPU);
            cs.execute();

            System.out.println("Resultado guardado en Oracle 19c.");

        } catch (Exception e) {
            System.err.println("Error BD: " + e.getMessage());
        }
    }
}