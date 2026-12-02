import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.Random;


/**
 * Botón de Swing con colores personalizados y realce al pasar el ratón.
 *
 * <p>La clase conserva el color de fondo original y muestra una variante más
 * luminosa mientras el cursor permanece sobre el botón.</p>
 *
 * @author Sergio García Ramiro
 */
class BotonJuego extends JButton {
    /** Color de fondo que se restaura al salir el cursor. */
    private Color colorBase;
    /** Variante luminosa usada durante el paso del cursor. */
    private Color colorHover;

    /**
     * Crea un botón con el texto y color indicados y configura su aspecto.
     *
     * @param texto texto que se muestra en el botón
     * @param fondo color base del botón
     */
    public BotonJuego(String texto, Color fondo) {
        super(texto);
        this.colorBase = fondo;
        this.colorHover = fondo.brighter();

        setFont(new Font("SansSerif", Font.BOLD, 14));
        setBackground(colorBase);
        setForeground(Color.WHITE);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(true);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(colorHover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(colorBase);
            }
        });
    }

    /**
     * Cambia el color base y actualiza también el color de realce.
     *
     * @param c nuevo color base
     */
    public void setColorFondo(Color c) {
        this.colorBase = c;
        this.colorHover = c.brighter();
        setBackground(c);
    }
}

/**
 * Elemento gráfico del juego con posición, tamaño, velocidad y colisiones.
 * También intenta cargar una imagen y usa un color alternativo si no está
 * disponible.
 */
class ElementoJuego extends JLabel {
    /** Cantidad de píxeles que se desplaza el elemento en cada movimiento. */
    protected int velocidad;

    /**
     * Crea un elemento, fija sus límites e intenta cargar su imagen.
     *
     * @param rutaImagen ruta del archivo de imagen
     * @param colorFallback color de fondo si no se puede cargar la imagen
     * @param x posición horizontal inicial
     * @param y posición vertical inicial
     * @param ancho ancho del elemento en píxeles
     * @param alto alto del elemento en píxeles
     * @param vel velocidad de desplazamiento
     */
    public ElementoJuego(String rutaImagen, Color colorFallback, int x, int y, int ancho, int alto, int vel) {
        super();
        this.velocidad = vel;
        setBounds(x, y, ancho, alto);

        boolean cargada = false;
        File f = new File(rutaImagen);
        if (f.exists()) {
            ImageIcon icono = new ImageIcon(f.getAbsolutePath());
            if (icono.getIconWidth() > 0) {
                Image img = icono.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
                setIcon(new ImageIcon(img));
                cargada = true;
            }
        }

        if (!cargada) {
            setOpaque(true);
            setBackground(colorFallback);
            setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));
        }
    }

    /**
     * Desplaza el elemento respecto a su posición actual.
     *
     * @param dx desplazamiento horizontal, en píxeles
     * @param dy desplazamiento vertical, en píxeles
     */
    public void mover(int dx, int dy) {
        setLocation(getX() + dx, getY() + dy);
    }

    /**
     * Comprueba si los límites de este elemento se cruzan con los de otro.
     *
     * @param otro elemento que se va a comprobar
     * @return {@code true} si hay intersección; {@code false} en caso contrario
     */
    public boolean colisionaCon(ElementoJuego otro) {
        return getBounds().intersects(otro.getBounds());
    }
}

/** Pala controlada por la persona que juega. */
class PalaJugador extends ElementoJuego {
    /**
     * Crea la pala del jugador en la posición y con las dimensiones indicadas.
     *
     * @param x posición horizontal inicial
     * @param y posición vertical inicial
     * @param ancho ancho de la pala
     * @param alto alto de la pala
     */
    public PalaJugador(int x, int y, int ancho, int alto) {
        super("mbappe.jpg", new Color(30, 144, 255), x, y, ancho, alto, 24);
    }

    /** Mueve la pala a la izquierda sin permitir que salga del escenario. */
    public void moverIzquierda() {
        if (getX() - velocidad >= 0) {
            mover(-velocidad, 0);
        } else {
            setLocation(0, getY());
        }
    }

    /**
     * Mueve la pala a la derecha sin permitir que salga del escenario.
     *
     * @param anchoEscenario ancho disponible para el movimiento
     */
    public void moverDerecha(int anchoEscenario) {
        if (getX() + getWidth() + velocidad <= anchoEscenario) {
            mover(velocidad, 0);
        } else {
            setLocation(anchoEscenario - getWidth(), getY());
        }
    }
}

/** Pala rival que sigue horizontalmente la posición de la pelota. */
class PalaRival extends ElementoJuego {
    /**
     * Crea la pala rival en la posición y con las dimensiones indicadas.
     *
     * @param x posición horizontal inicial
     * @param y posición vertical inicial
     * @param ancho ancho de la pala
     * @param alto alto de la pala
     */
    public PalaRival(int x, int y, int ancho, int alto) {
        super("rival.jpg", new Color(220, 50, 50), x, y, ancho, alto, 4);
    }

    /**
     * Desplaza la pala hacia el centro horizontal de la pelota, manteniéndola
     * dentro del escenario.
     *
     * @param centroPelotaX coordenada horizontal del centro de la pelota
     * @param anchoEscenario ancho disponible para la pala
     */
    public void seguirPelota(int centroPelotaX, int anchoEscenario) {
        int centroRival = getX() + (getWidth() / 2);
        int distancia = centroPelotaX - centroRival;

        if (distancia > 6) {
            int nuevoX = Math.min(getX() + velocidad, anchoEscenario - getWidth());
            setLocation(nuevoX, getY());
        } else if (distancia < -6) {
            int nuevoX = Math.max(0, getX() - velocidad);
            setLocation(nuevoX, getY());
        }
    }
}

/** Pelota del juego, con movimiento, rebotes y reinicio entre puntos. */
class Pelota extends ElementoJuego {
    /** Desplazamiento horizontal aplicado en cada actualización. */
    private int dx = 4;
    /** Desplazamiento vertical aplicado en cada actualización. */
    private int dy = 4;

    /**
     * Crea una pelota cuadrada en la posición inicial indicada.
     *
     * @param x posición horizontal inicial
     * @param y posición vertical inicial
     * @param diametro ancho y alto de la pelota
     */
    public Pelota(int x, int y, int diametro) {
        super("pelota.png", new Color(255, 215, 0), x, y, diametro, diametro, 4);
    }

    /**
     * Avanza la pelota y cambia su dirección si alcanza un borde lateral.
     *
     * @param anchoEscenario ancho disponible para el movimiento
     */
    public void actualizar(int anchoEscenario) {
        mover(dx, dy);

        if (getX() <= 0) {
            setLocation(0, getY());
            dx = Math.abs(dx);
        } else if (getX() + getWidth() >= anchoEscenario) {
            setLocation(anchoEscenario - getWidth(), getY());
            dx = -Math.abs(dx);
        }
    }

    /** Invierte el sentido vertical para que la pelota suba. */
    public void rebotarHaciaArriba() {
        dy = -Math.abs(dy);
    }

    /** Invierte el sentido vertical para que la pelota baje. */
    public void rebotarHaciaAbajo() {
        dy = Math.abs(dy);
    }

    /**
     * Comprueba si la pelota ha rebasado el borde inferior del jugador.
     *
     * @param altoEscenario altura del escenario
     * @return {@code true} si la pelota ha llegado al fondo; {@code false} si no
     */
    public boolean pasoFondoJugador(int altoEscenario) {
        return getY() >= altoEscenario;
    }

    /**
     * Comprueba si la pelota ha rebasado el borde superior del rival.
     *
     * @return {@code true} si ha pasado el borde superior; {@code false} si no
     */
    public boolean pasoFondoRival() {
        return getY() + getHeight() <= 0;
    }

    /**
     * Sitúa de nuevo la pelota y asigna una dirección inicial aleatoria.
     *
     * @param x coordenada horizontal de la esquina superior izquierda
     * @param y coordenada vertical de la esquina superior izquierda
     * @param sacaJugador {@code true} para iniciar hacia arriba; {@code false}
     *                    para iniciar hacia abajo
     */
    public void reiniciar(int x, int y, boolean sacaJugador) {
        setLocation(x, y);
        Random r = new Random();
        dx = (r.nextBoolean() ? 1 : -1) * 4;
        dy = sacaJugador ? -4 : 4;
    }

    /**
     * Obtiene la coordenada horizontal del centro de la pelota.
     *
     * @return coordenada horizontal central
     */
    public int getCentroX() {
        return getX() + (getWidth() / 2);
    }
}

/**
 * Ventana principal del videojuego Pong, con controles por botones,
 * marcador, rival automático y ciclo de actualización temporizado.
 */
public class PongBotones extends JFrame {

    /** Estados posibles del ciclo de una partida. */
    private enum EstadoJuego {
        /** La partida todavía no ha comenzado. */
        INICIO,
        /** La partida está avanzando. */
        JUGANDO,
        /** La partida está detenida temporalmente. */
        PAUSA,
        /** El jugador ha perdido todas sus vidas. */
        GAME_OVER,
        /** El jugador ha alcanzado la puntuación necesaria para ganar. */
        VICTORIA
    }
    /** Estado actual de la partida. */
    private EstadoJuego estadoActual = EstadoJuego.INICIO;

    /** Ancho de referencia de la ventana y del escenario, en píxeles. */
    private final int ANCHO = 600;
    /** Alto de referencia del escenario, en píxeles. */
    private final int ALTO = 440;

    /** Panel donde se dibujan y mueven los elementos del juego. */
    private JPanel escenario;
    /** Pala controlada por el jugador. */
    private PalaJugador jugador;
    /** Pala controlada por la lógica rival. */
    private PalaRival rival;
    /** Pelota que se mueve durante la partida. */
    private Pelota pelota;

    /** Etiqueta con vidas, puntuaciones y estado de la partida. */
    private JLabel etiquetaMarcador;
    /** Mensaje mostrado en el centro del escenario. */
    private JLabel etiquetaMensajeCentro;

    /** Botón para desplazar la pala del jugador a la izquierda. */
    private BotonJuego btnIzquierda;
    /** Botón para desplazar la pala del jugador a la derecha. */
    private BotonJuego btnDerecha;
    /** Botón que cambia según la acción disponible en el estado actual. */
    private BotonJuego btnAccion;

    /** Vidas restantes del jugador. */
    private int vidas = 3;
    /** Puntuación acumulada por el jugador. */
    private int puntosJugador = 0;
    /** Puntuación acumulada por el rival. */
    private int puntosRival = 0;
    /** Puntuación que debe alcanzar el jugador para ganar. */
    private final int PUNTOS_PARA_GANAR = 50;

    /** Temporizador que ejecuta periódicamente el bucle de juego. */
    private Timer temporizador;

    /** Construye la ventana, sus componentes y los controles de la partida. */
    public PongBotones() {
        setTitle("Pong 2D - Sergio García Ramiro");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        etiquetaMarcador = new JLabel("Vidas: 3    Tú: 0  -  Rival: 0    Estado: INICIO");
        etiquetaMarcador.setFont(new Font("SansSerif", Font.BOLD, 15));
        etiquetaMarcador.setForeground(Color.WHITE);
        etiquetaMarcador.setBackground(new Color(20, 20, 25));
        etiquetaMarcador.setOpaque(true);
        etiquetaMarcador.setHorizontalAlignment(SwingConstants.CENTER);
        etiquetaMarcador.setPreferredSize(new Dimension(ANCHO, 36));
        add(etiquetaMarcador, BorderLayout.NORTH);

        escenario = new JPanel(null);
        escenario.setPreferredSize(new Dimension(ANCHO, ALTO));
        escenario.setBackground(new Color(15, 15, 18));

        rival = new PalaRival(250, 20, 100, 24);
        jugador = new PalaJugador(250, 390, 100, 24);
        pelota = new Pelota(285, 200, 30);

        etiquetaMensajeCentro = new JLabel("PULSA 'JUGAR' PARA EMPEZAR", SwingConstants.CENTER);
        etiquetaMensajeCentro.setFont(new Font("SansSerif", Font.BOLD, 22));
        etiquetaMensajeCentro.setForeground(Color.YELLOW);
        etiquetaMensajeCentro.setBounds(50, 180, 500, 40);

        escenario.add(etiquetaMensajeCentro);
        escenario.add(rival);
        escenario.add(jugador);
        escenario.add(pelota);
        add(escenario, BorderLayout.CENTER);

        JPanel panelControles = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panelControles.setBackground(new Color(30, 30, 35));

        btnIzquierda = new BotonJuego("◀ IZQUIERDA", new Color(40, 110, 200));
        btnAccion = new BotonJuego("JUGAR", new Color(40, 160, 80));
        btnDerecha = new BotonJuego("DERECHA ▶", new Color(40, 110, 200));

        btnIzquierda.addActionListener(e -> {
            if (estadoActual == EstadoJuego.JUGANDO) {
                jugador.moverIzquierda();
            }
        });

        btnDerecha.addActionListener(e -> {
            if (estadoActual == EstadoJuego.JUGANDO) {
                jugador.moverDerecha(escenario.getWidth());
            }
        });

        btnAccion.addActionListener(e -> gestionarBotonAccion());

        panelControles.add(btnIzquierda);
        panelControles.add(btnAccion);
        panelControles.add(btnDerecha);
        add(panelControles, BorderLayout.SOUTH);

        temporizador = new Timer(16, e -> bucleJuego());

        pack();
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }

    /** Ejecuta la acción correspondiente al estado actual de la partida. */
    private void gestionarBotonAccion() {
        switch (estadoActual) {
            case INICIO:
                iniciarPartida();
                break;
            case JUGANDO:
                pausarPartida();
                break;
            case PAUSA:
                reanudarPartida();
                break;
            case GAME_OVER:
            case VICTORIA:
                reiniciarPartida();
                break;
        }
    }

    /** Inicia una partida nueva desde el estado inicial. */
    private void iniciarPartida() {
        estadoActual = EstadoJuego.JUGANDO;
        etiquetaMensajeCentro.setVisible(false);
        btnAccion.setText("PAUSAR");
        btnAccion.setColorFondo(new Color(220, 140, 20));
        actualizarMarcador();
        temporizador.start();
    }

    /** Detiene el temporizador y muestra el estado de pausa. */
    private void pausarPartida() {
        estadoActual = EstadoJuego.PAUSA;
        temporizador.stop();
        etiquetaMensajeCentro.setText("PARTIDA PAUSADA");
        etiquetaMensajeCentro.setForeground(Color.CYAN);
        etiquetaMensajeCentro.setVisible(true);
        btnAccion.setText("REANUDAR");
        btnAccion.setColorFondo(new Color(40, 160, 80));
        actualizarMarcador();
    }

    /** Reanuda el temporizador después de una pausa. */
    private void reanudarPartida() {
        estadoActual = EstadoJuego.JUGANDO;
        etiquetaMensajeCentro.setVisible(false);
        btnAccion.setText("PAUSAR");
        btnAccion.setColorFondo(new Color(220, 140, 20));
        actualizarMarcador();
        temporizador.start();
    }

    /** Restablece vidas, puntos y posiciones antes de comenzar otra partida. */
    private void reiniciarPartida() {
        vidas = 3;
        puntosJugador = 0;
        puntosRival = 0;
        jugador.setLocation(250, 390);
        rival.setLocation(250, 20);
        pelota.reiniciar(285, 200, true);
        iniciarPartida();
    }

    /** Actualiza posiciones, detecta colisiones y comprueba el resultado. */
    private void bucleJuego() {
        if (estadoActual != EstadoJuego.JUGANDO) return;

        pelota.actualizar(escenario.getWidth());
        rival.seguirPelota(pelota.getCentroX(), escenario.getWidth());

        if (pelota.colisionaCon(jugador)) {
            pelota.rebotarHaciaArriba();
            puntosJugador += 10;
            actualizarMarcador();

            if (puntosJugador >= PUNTOS_PARA_GANAR) {
                partidaGanada();
                return;
            }
        }

        if (pelota.colisionaCon(rival)) {
            pelota.rebotarHaciaAbajo();
        }

        if (pelota.pasoFondoRival()) {
            puntosJugador += 20;
            actualizarMarcador();
            if (puntosJugador >= PUNTOS_PARA_GANAR) {
                partidaGanada();
            } else {
                pelota.reiniciar(escenario.getWidth() / 2, escenario.getHeight() / 2, false);
            }
            return;
        }

        if (pelota.pasoFondoJugador(escenario.getHeight())) {
            vidas--;
            puntosRival += 10;
            actualizarMarcador();

            if (vidas <= 0) {
                gameOver();
            } else {
                pelota.reiniciar(escenario.getWidth() / 2, escenario.getHeight() / 2, true);
            }
        }
    }

    /** Detiene la partida y presenta el mensaje de victoria. */
    private void partidaGanada() {
        estadoActual = EstadoJuego.VICTORIA;
        temporizador.stop();
        etiquetaMensajeCentro.setText("¡VICTORIA! Puntos: " + puntosJugador);
        etiquetaMensajeCentro.setForeground(new Color(50, 220, 90));
        etiquetaMensajeCentro.setVisible(true);
        btnAccion.setText("REINTENTAR");
        btnAccion.setColorFondo(new Color(40, 160, 80));
        actualizarMarcador();
    }

    /** Detiene la partida cuando el jugador pierde todas sus vidas. */
    private void gameOver() {
        estadoActual = EstadoJuego.GAME_OVER;
        temporizador.stop();
        etiquetaMensajeCentro.setText("GAME OVER");
        etiquetaMensajeCentro.setForeground(new Color(240, 60, 60));
        etiquetaMensajeCentro.setVisible(true);
        btnAccion.setText("REINTENTAR");
        btnAccion.setColorFondo(new Color(200, 50, 50));
        actualizarMarcador();
    }

    /** Actualiza la etiqueta con los valores actuales de la partida. */
    private void actualizarMarcador() {
        etiquetaMarcador.setText("Vidas: " + vidas + "    Tú: " + puntosJugador + "  -  Rival: " + puntosRival + "    Estado: " + estadoActual);
    }

    /**
     * Crea y muestra la ventana principal en el hilo de eventos de Swing.
     *
     * @param args argumentos de línea de comandos, no utilizados
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PongBotones());
    }
}
