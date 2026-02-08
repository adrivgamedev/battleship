import java.util.random.RandomGenerator;
import java.time.Duration;
import java.time.Instant;

public class Core {

    public static final int CASELLA_DESTAPADA = 0; // 🟩
    public static final int CASELLA_TAPADA = -1;// 🟦
    public static final int MINA_HACK = -3;// 🧨
    public static final int MINA = 9; // 💣
    public static final int EXPLOSIO = -2; // 💥
    // CASELLA DESTAPADA AMB NUMERO DE MINAS ADJACENTS :
    // "1️⃣/2️⃣/3️⃣/4️⃣/5️⃣/6️⃣/7️⃣/8️⃣");

    // --------------------------------------------------METODES MENUS

    // Mostra el menú principal i demana una selecció a l'usuari.
    public static int menuPrincipal() {
        int select = 0;
        boolean valid = false;

        System.out.println("\n===== BUSCAMINES =====");
        System.out.println("1. Jugar");
        System.out.println("2. Sortir del Joc");
        while (!valid) {
            select = Utils.nextInt("Seleccio: ");
            if (select == 1 || select == 2) {
                valid = true;
            } else {
                System.out.println("Error(SELECCIÓ INVALIDA): Selecciona la opció (1) o la (2).");
            }
        }
        return select;
    }

    // Mostra el menú de mode de joc i demana una selecció a l'usuari
    public static int menuModeDeJoc() {
        int select = 0;
        boolean valid = false;

        System.out.println("\n===== MODE DE JOC =====");
        System.out.println("1. Nivell 1 [INFO---(Tauler 8x8 i 10 Minas)---]");
        System.out.println("2. Nivell 2 [INFO---(Tauler 16x20 i 50 Minas)---]");
        System.out.println("3. Nivell [PERSONALITZAT]");
        System.out.println("4. Tornar al Menu Principal <--");
        while (!valid) {
            select = Utils.nextInt("Selecció: ");
            if (select == 1 || select == 2 || select == 3 || select == 4) {
                valid = true;
            } else {
                System.out.println("Error(SELECCIÓ INVALIDA): Selecciona l'opció correcta  (1),(2),(3) o (4).");
            }
        }
        System.out.println();
        return select;
    }

    // Retorna el tauler configurat segons l'opció triada.
    public static Tauler configModeDeJoc(int select) {
        if (select == 1) {
            return configTaulerNivell1();
        } else if (select == 2) {
            return configTaulerNivell2();
        } else {
            return configTaulerNivellPersonalitzat();
        }
    }

    // Mostra un missatge de sortida i acaba el joc.
    public static void sortirDelJoc() {
        System.out.println("BUSCAMINAS FINALITZAT (Has sortit del joc.)");
    }
    // --------------------------------------------------

    // --------------------------------------------------METODES CONFIGURACIO TAULER

    // Configura un tauler per al nivell 1 (8x8 amb 10 mines).
    public static Tauler configTaulerNivell1() {
        int numfilas = 8;
        int numColum = 8;
        int numMines = 10;
        Tauler taulerNivell1 = createTauler(numfilas, numColum, numMines);

        return taulerNivell1;
    }

    // Configura un tauler per al nivell 2 (16x20 amb 50 mines).
    public static Tauler configTaulerNivell2() {
        int numfilas = 16;
        int numColum = 20;
        int numMines = 50;
        Tauler taulerNivell2 = createTauler(numfilas, numColum, numMines);

        return taulerNivell2;
    }

    // Configura un tauler personalitzat demanant dimensions i nombre de mines a
    // l'usuari.
    public static Tauler configTaulerNivellPersonalitzat() {
        boolean valid = false;
        int numFilas = 0;
        int numColum = 0;
        int numMinas = 0;

        while (!valid) {
            numFilas = Utils.nextInt("Introdueix el numero de Filas: ");
            if (numFilas >= 3 && numFilas <= 99) {
                valid = true;
            } else {
                System.out.println("ERROR:(FILAS) maximes:99 minimes 3");
            }
        }
        valid = false;

        while (!valid) {
            numColum = Utils.nextInt("Introdueix el numero de Columnes (Min:3, Max:99); ");
            if (numColum >= 3 && numColum <= 99) {
                valid = true;
            } else {
                System.out.println("ERROR:(COLUMNES) maximes:99 minimes 3");
            }
        }
        valid = false;

        int minasMin = 1;
        int minasMax = (numFilas * numColum) - 1;
        while (!valid) {
            numMinas = Utils.nextInt("Introdueix el numero de Minas: ");
            if (numMinas >= minasMin && numMinas <= minasMax) {
                valid = true;
            } else {
                System.out.printf("ERROR: Num de minas [Max: %d, Min: %d\n", minasMax, minasMin);
            }
        }

        Tauler taulerPersonalitzat = createTauler(numFilas, numColum, numMinas);

        return taulerPersonalitzat;
    }

    // Crea un tauler amb les dimensions i nombre de mines especificats.
    public static Tauler createTauler(int filas, int columnas, int minas) {
        Tauler taulerLogica = new Tauler();
        taulerLogica.numFilasTauler = filas;
        taulerLogica.numColumTauler = columnas;
        taulerLogica.numMinasTauler = new Mina[minas];
        taulerLogica.totalCaselles = filas * columnas;
        taulerLogica.casellesLliuresRestants = taulerLogica.totalCaselles - minas;
        taulerLogica.puntuacio = 0;
        taulerLogica.tauler = new int[filas][columnas];
        for (int i = 0; i < taulerLogica.tauler.length; i++) {
            for (int j = 0; j < taulerLogica.tauler[i].length; j++) {
                taulerLogica.tauler[i][j] = -1; // -1 significa casella no descoberta
            }
        }
        return taulerLogica;
    }

    // Dibuixa el tauler en la consola, mostrant les caselles amb emojis.
    public static void dibuixarTauler(Tauler tauler) {
        // Primer imprimir index de columnes
        System.out.print("   ");// 3 ESPAIS ABANS DE COMNENÇAR A DIBUIXAR L'INDEX
        for (int j = 0; j < tauler.tauler[0].length; j++) {
            System.out.printf("%3d", j + 1);
        }
        System.out.println();

        for (int i = 0; i < tauler.tauler.length; i++) {
            // Despres imprimir filas amb index
            System.out.printf("%3d", i + 1); // Index de fila
            for (int j = 0; j < tauler.tauler[i].length; j++) {
                // Mostrar
                int valor = tauler.tauler[i][j];

                if (valor == CASELLA_TAPADA) {
                    System.out.printf("%3s", "🟦");
                } else if (valor == MINA_HACK) {
                    System.out.printf("%3s", "🧨");
                } else if (valor == EXPLOSIO) {
                    System.out.printf("%3s", "💥");
                } else if (valor == CASELLA_DESTAPADA) {
                    System.out.printf("%3s", "🟩");
                } else if (valor == 1) {
                    System.out.printf(" %s ", "1️⃣");
                } else if (valor == 2) {
                    System.out.printf(" %s ", "2️⃣");
                } else if (valor == 3) {
                    System.out.printf(" %s ", "3️⃣");
                } else if (valor == 4) {
                    System.out.printf(" %s ", "4️⃣");
                } else if (valor == 5) {
                    System.out.printf(" %s ", "5️⃣");
                } else if (valor == 6) {
                    System.out.printf(" %s ", "6️⃣");
                } else if (valor == 7) {
                    System.out.printf(" %s ", "7️⃣");
                } else if (valor == 8) {
                    System.out.printf(" %s ", "8️⃣");
                } else if (valor == MINA) {
                    System.out.printf("%3s", "💣");
                }
            }
            System.out.println();
        }
    }
    // --------------------------------------------------

    // --------------------------------------------------METODES LOGICA DE JOC
    // Coloca les mines aleatòriament.
    public static void colocarMinas(Tauler tauler) {
        RandomGenerator rg = RandomGenerator.getDefault();
        int minasColocades = 0;

        while (minasColocades < tauler.numMinasTauler.length) {
            int fila = rg.nextInt(tauler.numFilasTauler);
            int columna = rg.nextInt(tauler.numColumTauler);
            // VERIFICAR QUE NO HI HA MINA JA EN AQUESTA POSICIÓ
            boolean jaTeMina = false;
            for (int i = 0; i < minasColocades && !jaTeMina; i++) {
                if (tauler.numMinasTauler[i].posFilaX == fila && tauler.numMinasTauler[i].posColumY == columna) {
                    jaTeMina = true;
                }
            }
            if (!jaTeMina) {
                tauler.numMinasTauler[minasColocades] = new Mina();
                tauler.numMinasTauler[minasColocades].posFilaX = fila;
                tauler.numMinasTauler[minasColocades].posColumY = columna;
                minasColocades++;
            }
        }
    }

    // Comprova si a la posició (fila, columna) hi ha una mina.
    public static boolean esMina(Tauler tauler, int fila, int columna) {
        for (int i = 0; i < tauler.numMinasTauler.length; i++) {
            if (tauler.numMinasTauler[i].posFilaX == fila &&
                    tauler.numMinasTauler[i].posColumY == columna) {
                return true;
            }
        }
        return false;
    }

    // Compta quantes mines hi ha adjacentment a la casella (fila, columna).
    public static int contarMinasAdjacents(Tauler tauler, int fila, int columna) {
        int contador = 0;

        // Definir els limits de l'area adjacent de la casella
        int filaInici, filaFinal, colInici, colFinal;

        // Per les files: desde la fila anterior fins la seguent, pero sense sortit del
        // tauler
        if (fila == 0) {
            filaInici = 0; // Si esta en la primera fila, no hi ha fila anterior
        } else {
            filaInici = fila - 1;
        }

        if (fila == tauler.numFilasTauler - 1) {
            filaFinal = fila; // Si esta en la ultima fila, no hi ha fila seguent
        } else {
            filaFinal = fila + 1;
        }

        // Per les columnas: desde la columna anterior fins a la seguent, sense sortir
        // del tauler
        if (columna == 0) {
            colInici = 0; // Si esta en la primera columna, no hi ha columna anterior
        } else {
            colInici = columna - 1;
        }

        if (columna == tauler.numColumTauler - 1) {
            colFinal = columna; // Si esta en la ultima columna, no hi ha columna seguent
        } else {
            colFinal = columna + 1;
        }

        // Recorrer l'area definida
        for (int i = filaInici; i <= filaFinal; i++) {
            for (int j = colInici; j <= colFinal; j++) {
                // Excluir la casella central
                if (!(i == fila && j == columna) && esMina(tauler, i, j)) {
                    contador++;
                }
            }
        }

        return contador;
    }

    // Descobreix la casella (fila, columna) del tauler. Si hi ha una mina, posa un
    // 9. Sinó, posa el nombre de mines adjacents, de manera recursiva.
    public static void descobrirCasella(Tauler tauler, int fila, int columna) {
        System.out.printf("descobrirCasella(%2d, %2d)\n", fila, columna);
        if (tauler.tauler[fila][columna] == CASELLA_TAPADA || tauler.tauler[fila][columna] == MINA_HACK) {
            if (esMina(tauler, fila, columna)) {
                tauler.tauler[fila][columna] = MINA;
            } else {
                int minasAdjacents = contarMinasAdjacents(tauler, fila, columna);
                tauler.tauler[fila][columna] = minasAdjacents;
                tauler.puntuacio = tauler.puntuacio + minasAdjacents; // Sumem el valor de la casella com a puntuacio.
                tauler.casellesLliuresRestants--; // Restar casellas restants per la victoria.
                if (minasAdjacents == 0) {
                    for (int i = Math.max(0, fila - 1); i < Math.min(tauler.tauler.length, fila + 2); i++) {
                        for (int j = Math.max(0, columna - 1); j < Math.min(tauler.tauler[0].length,
                                columna + 2); j++) {
                            if (tauler.tauler[i][j] == CASELLA_TAPADA) {
                                System.out.printf("[][]descobrirCasella(%2d, %2d)\n", i, j);
                                descobrirCasella(tauler, i, j);
                            }
                        }
                    }
                }
            }
        }
    }
    // ---------------------------------------------------

    // --------------------------------------------------METODES PIRATA(HACK)
    public static Tauler activarHack(Tauler tauler) {
        for (int i = 0; i < tauler.numMinasTauler.length; i++) {
            int fila = tauler.numMinasTauler[i].posFilaX;
            int col = tauler.numMinasTauler[i].posColumY;
            tauler.tauler[fila][col] = MINA_HACK;
        }
        return tauler;
    }

    public static Tauler desactivarHack(Tauler tauler) {
        for (int i = 0; i < tauler.numMinasTauler.length; i++) {
            int fila = tauler.numMinasTauler[i].posFilaX;
            int col = tauler.numMinasTauler[i].posColumY;
            tauler.tauler[fila][col] = CASELLA_TAPADA;
        }
        return tauler;
    }
    // ---------------------------------------------------

    // --------------------------------------------------METODE DE JOC
    // Inicia una partida de buscamines amb el tauler especificat.
    public static void iniciarPartida(Tauler tauler) {
        int posFinalMinaX = 0;
        int posFinalMinaY = 0;

        double formatRellotge = 0.00;

        colocarMinas(tauler);

        boolean partidaActivada = true;
        boolean haPerdut = false;
        boolean haGuanyat = false;
        boolean hack = false;

        Instant inici = Instant.now();
        while (partidaActivada && !haPerdut && !haGuanyat) {

            System.out.println("\n======================================");

            System.out.printf("⏱️  Temps desde l'inici: %.2f\n", formatRellotge);
            System.out.printf("📊 PUNTUACIO: %d\n", tauler.puntuacio);
            if (hack) {
                System.out.println("✅ Mode pirata activat.");
            }
            System.out.println();

            dibuixarTauler(tauler);
            boolean coordeadaValida = false;
            boolean coordenadaSenseHack = false;
            int fila = -1;
            int columna = -1;

            while (!coordeadaValida) {
                fila = Utils.nextInt("Introdueix coordena (FILA): ") - 1;
                columna = Utils.nextInt("Introdueix coordena (COLUMNA): ") - 1;

                if (fila >= 0 && fila < tauler.numFilasTauler && columna >= 0 && columna < tauler.numColumTauler) {

                    if (tauler.tauler[fila][columna] == CASELLA_TAPADA || tauler.tauler[fila][columna] == MINA_HACK) {
                        coordeadaValida = true;
                        coordenadaSenseHack = true;

                    } else {
                        System.out.println("Error: Aquesta casella ja està descoberta. Tria un altre.");
                    }
                } else if (fila == -2 || columna == -2) {
                    if (!hack) {
                        System.out.println("test hack true");
                        activarHack(tauler);
                        coordeadaValida = true;
                        hack = true;
                    } else if (hack) {
                        System.out.println("test hack false");
                        desactivarHack(tauler);
                        coordeadaValida = true;
                        hack = false;
                    }

                } else {
                    System.out.println("Error: Coordenades no valides.");
                }
            }
            Duration transcorregut = Duration.between(inici, Instant.now());
            long min = transcorregut.toMinutes();
            int seg = transcorregut.toSecondsPart();
            formatRellotge = min + (seg / 60.0);

            if (coordeadaValida && coordenadaSenseHack) {
                descobrirCasella(tauler, fila, columna);
                if (tauler.tauler[fila][columna] == MINA) {
                    System.out.println("¡BOOM! Has activat una mina.");
                    posFinalMinaX = fila;
                    posFinalMinaY = columna;
                    haPerdut = true;
                    partidaActivada = false;
                } else if (tauler.casellesLliuresRestants == 0) {
                    System.out.println("¡ENHORABONA! Has guanyat.");
                    haGuanyat = true;
                    partidaActivada = false;
                }
            } else if (hack && coordeadaValida) {
                System.out.println("HACK ACTIVAT! ETS UN PIRATA!");
            }
        }

        System.out.println("\n=== PARTIDA FINALITZADA ===\n");

        if (haPerdut) {
            for (int i = 0; i < tauler.numMinasTauler.length; i++) {
                int filaMina = tauler.numMinasTauler[i].posFilaX;
                int columnaMina = tauler.numMinasTauler[i].posColumY;
                tauler.tauler[filaMina][columnaMina] = MINA;
                tauler.tauler[posFinalMinaX][posFinalMinaY] = EXPLOSIO;
            }
        }

        dibuixarTauler(tauler);

        System.out.println("\n[PUNTUACIÓ FINAL]");
        if (haPerdut) {
            System.out.println("Has perdut. Una mina ha explotat.\n");
            System.out.printf("🟩 Caselles restants: %d\n", tauler.casellesLliuresRestants);
        } else if (haGuanyat) {
            System.out.println("Has guanyat!\n");
        }

        System.out.printf("⏱️  Temps de partida: %.2f \n", formatRellotge);
        System.out.printf("📊 PUNTUACIÓ OBTINGUDA: %d \n", tauler.puntuacio);

    }
    // --------------------------------------------------

    // Executa el bucle principal del joc: mostra el menú principal, crea un tauler
    // si es vol juga
    public static void main(String[] args) {
        while (menuPrincipal() == 1) {
            int selectMode = menuModeDeJoc();
            if (selectMode != 4) {
                Tauler taulerJoc = configModeDeJoc(selectMode);
                iniciarPartida(taulerJoc);
            }
            // Torna al menu Principal si la selecció es == 4.
        }
        System.out.println("\nGràcies per jugar :)\n");
        System.out.println("Desarollat per: Adrià Vargas Jimenez");
        System.out.println("CFGS DAM [IES Carles Vallbona]");
        System.out.println("Programació: Tema 2 Programació Estructurada i Disseny Modular");
        System.out.println("Professor: Romà Bejar Vilà");
        sortirDelJoc();
    }
}