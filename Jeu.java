import java.io.FileInputStream;
import java.io.InputStream;

/**
 * SAE Game - Partie d'Ainis : personnage de test, déplacement aux flèches,
 * inventaire et potion de soin liée à une commande Linux.
 *
 * Écrit en iJava : la classe étend Program et le point d'entrée est algorithm().
 *
 * Deux modes, comme prévu dans le projet :
 *   - EXPLORATION : flèches pour se déplacer, "t" ouvre le terminal, "x" quitte.
 *   - TERMINAL    : on tape de vraies commandes (ls, man, mv, rm...).
 *
 * Si le terminal ne permet pas de lire les flèches (pas de /dev/tty, Windows...),
 * le jeu bascule tout seul en mode secours : on tape z/q/s/d (ou w/a/s/d) puis Entrée.
 */
public class Jeu extends Program {

    // ------------------------------------------------------------------
    // RÉGLAGES FACILES À CHANGER
    // ------------------------------------------------------------------

    /** Commande Linux qui sert à utiliser la potion : "rm potion" (on la consomme).
     *  À changer ici si l'équipe préfère autre chose (ex : "cat"). */
    static final String COMMANDE_POTION = "rm";
    static final int SOIN_POTION = 40;
    static final int DEGATS_PIEGE = 20;
    static final int PV_MAX = 100;
    static final int TAILLE_INVENTAIRE = 5;

    // Touches renvoyées par lireTouche()
    static final int HAUT = 1001;
    static final int BAS = 1002;
    static final int GAUCHE = 1003;
    static final int DROITE = 1004;
    static final int RIEN = -1;

    // Carte de test (Théo fournira les vraies cartes) :
    // # mur   . sol   ^ piège   N pnj
    static final String[] CARTE = {
        "##############################",
        "#............#...............#",
        "#..N.........#...............#",
        "#............#...........^...#",
        "#.....^......#...............#",
        "#............................#",
        "#............................#",
        "#...^........#...............#",
        "#............#.......N.......#",
        "#............#...............#",
        "##############################"
    };

    // ------------------------------------------------------------------
    // DONNÉES DU JEU
    // ------------------------------------------------------------------

    /** Un objet posé sur la carte (ou dans l'inventaire une fois ramassé). */
    static class Objet {
        String nom;
        int x;
        int y;
        boolean ramasse;

        Objet(String nom, int x, int y) {
            this.nom = nom;
            this.x = x;
            this.y = y;
            this.ramasse = false;
        }
    }

    // Joueur (perso de test)
    int px = 2;
    int py = 5;
    int pv = PV_MAX;

    // Objets de la carte
    Objet[] objets = {
        new Objet("potion", 6, 5),
        new Objet("potion", 20, 6)
    };

    // Manuel : commandes connues, et si le chevalier s'en souvient déjà
    String[] cmdNoms = {"ls", "man", "mv", "rm", "cat", "cd", "pwd", "grep", "find", "chmod", "ps", "kill", "tail", "cp"};
    String[] cmdDesc = {
        "ls [inventaire/]  : liste les objets autour de toi, ou ceux de ton inventaire",
        "man [commande]    : affiche le manuel des commandes dont tu te souviens",
        "mv objet inventaire/ : ramasse un objet proche et le range dans ton inventaire",
        "rm objet          : supprime un objet (une potion bue disparait !)",
        "cat", "cd", "pwd", "grep", "find", "chmod", "ps", "kill", "tail", "cp"
    };
    boolean[] cmdOk = {true, true, true, true, false, false, false, false, false, false, false, false, false, false};

    // Entrées / sorties
    InputStream tty = null;          // lecture des touches (mode flèches)
    String fileSecours = "";         // touches en attente en mode secours
    String message = "Bienvenue, chevalier. Tu ne te souviens de rien...";
    boolean enMarche = true;

    // ------------------------------------------------------------------
    // POINT D'ENTRÉE
    // ------------------------------------------------------------------

    void algorithm() {
        boolean fleches = activerModeTouches();
        try {
            if (!fleches) {
                message = message + " (mode secours : z/q/s/d + Entrée)";
            }
            while (enMarche) {
                afficher();
                int touche = lireTouche();
                if (touche == RIEN) {
                    // rien à faire
                } else if (touche == HAUT) {
                    deplacer(0, -1);
                } else if (touche == BAS) {
                    deplacer(0, 1);
                } else if (touche == GAUCHE) {
                    deplacer(-1, 0);
                } else if (touche == DROITE) {
                    deplacer(1, 0);
                } else if (touche == 't') {
                    ouvrirTerminal();
                } else if (touche == 'x') {
                    enMarche = false;
                }
                if (pv <= 0) {
                    afficher();
                    println("Le chevalier s'évanouit... FIN DU TEST.");
                    enMarche = false;
                }
            }
        } finally {
            restaurerTerminal();
        }
        println("À bientôt, chevalier !");
    }

    // ------------------------------------------------------------------
    // DÉPLACEMENT
    // ------------------------------------------------------------------

    void deplacer(int dx, int dy) {
        int nx = px + dx;
        int ny = py + dy;
        char c = CARTE[ny].charAt(nx);

        if (c == '#') {
            message = "Un mur bloque le passage.";
        } else if (c == 'N') {
            message = parlerPnj(nx, ny);
        } else {
            px = nx;
            py = ny;
            message = "";
            if (c == '^') {
                pv = pv - DEGATS_PIEGE;
                if (pv < 0) {
                    pv = 0;
                }
                message = "Aïe ! Un piège ! -" + DEGATS_PIEGE + " PV.";
            }
            Objet o = objetAutour(0);
            if (o != null) {
                message = message + " Tu vois une " + o.nom + " ! (t pour ouvrir le terminal)";
            }
        }
    }

    String parlerPnj(int nx, int ny) {
        if (nx < 15) {
            return "Vieux sage : \"Appuie sur t pour ouvrir ton terminal. Essaie la commande man.\"";
        }
        return "Forgeron : \"Une potion trainait par ici... utilise ls pour voir ce qu'il y a autour de toi.\"";
    }

    // ------------------------------------------------------------------
    // INVENTAIRE
    // ------------------------------------------------------------------

    /** Cherche un objet non ramassé à une distance <= rayon du joueur. */
    Objet objetAutour(int rayon) {
        return objetAutour(rayon, "");
    }

    Objet objetAutour(int rayon, String nom) {
        for (int i = 0; i < objets.length; i = i + 1) {
            Objet o = objets[i];
            if (!o.ramasse) {
                int dx = o.x - px;
                int dy = o.y - py;
                if (dx < 0) {
                    dx = -dx;
                }
                if (dy < 0) {
                    dy = -dy;
                }
                boolean proche = dx <= rayon && dy <= rayon;
                if (proche && (nom.equals("") || o.nom.equals(nom))) {
                    return o;
                }
            }
        }
        return null;
    }

    /** Premier objet de l'inventaire portant ce nom (ou null). */
    Objet dansInventaire(String nom) {
        for (int i = 0; i < objets.length; i = i + 1) {
            if (objets[i].ramasse && objets[i].nom.equals(nom)) {
                return objets[i];
            }
        }
        return null;
    }

    int tailleInventaire() {
        int n = 0;
        for (int i = 0; i < objets.length; i = i + 1) {
            if (objets[i].ramasse) {
                n = n + 1;
            }
        }
        return n;
    }

    /** Supprime l'objet de l'inventaire : il est consommé. */
    void consommer(Objet o) {
        o.ramasse = false;
        o.x = -100;
        o.y = -100;
    }

    String contenuInventaire() {
        String s = "";
        for (int i = 0; i < objets.length; i = i + 1) {
            if (objets[i].ramasse) {
                s = s + objets[i].nom + "  ";
            }
        }
        if (s.equals("")) {
            s = "(vide)";
        }
        return s;
    }

    // ------------------------------------------------------------------
    // TERMINAL (mode saisie de commandes)
    // ------------------------------------------------------------------

    void ouvrirTerminal() {
        passerEnModeLigne();
        println("");
        println(BOLD + "Terminal du chevalier" + RESET + " (tape 'exit' pour revenir à l'aventure)");
        boolean ouvert = true;
        while (ouvert) {
            print(GREEN + "chevalier@donjon" + RESET + ":" + BLUE + "~" + RESET + "$ ");
            String ligne = null;
            try {
                ligne = readString();
            } catch (Exception e) {
                ligne = "exit";
                enMarche = false;
            }
            if (ligne == null || ligne.trim().equals("exit")) {
                ouvert = false;
            } else {
                executer(ligne.trim());
            }
        }
        message = "Tu refermes ton terminal.";
        passerEnModeTouches();
    }

    void executer(String ligne) {
        if (ligne.equals("")) {
            return;
        }
        String[] mots = ligne.split("\\s+");
        String cmd = mots[0];
        String arg1 = "";
        String arg2 = "";
        if (mots.length > 1) {
            arg1 = mots[1];
        }
        if (mots.length > 2) {
            arg2 = mots[2];
        }

        int idx = indexCommande(cmd);
        if (idx == -1) {
            println("bash: " + cmd + ": commande introuvable");
        } else if (!cmdOk[idx]) {
            println("Tu sens que '" + cmd + "' existe, mais tu ne t'en souviens pas encore...");
        } else if (cmd.equals("ls")) {
            cmdLs(arg1);
        } else if (cmd.equals("man")) {
            cmdMan(arg1);
        } else if (cmd.equals("mv")) {
            cmdMv(arg1, arg2);
        } else if (cmd.equals("rm")) {
            cmdRm(arg1);
        }
    }

    int indexCommande(String nom) {
        for (int i = 0; i < cmdNoms.length; i = i + 1) {
            if (cmdNoms[i].equals(nom)) {
                return i;
            }
        }
        return -1;
    }

    /** Débloque une commande (appelé quand un donjon est terminé). */
    void debloquer(String nom) {
        int idx = indexCommande(nom);
        if (idx != -1) {
            cmdOk[idx] = true;
        }
    }

    void cmdLs(String arg) {
        if (arg.equals("inventaire/") || arg.equals("inventaire")) {
            println(contenuInventaire());
        } else if (arg.equals("")) {
            String s = "";
            for (int i = 0; i < objets.length; i = i + 1) {
                Objet o = objets[i];
                if (!o.ramasse && objetAutour(1, o.nom) == o) {
                    s = s + o.nom + "  ";
                }
            }
            if (s.equals("")) {
                s = "(rien à proximité)";
            }
            println(s);
        } else {
            println("ls: impossible d'accéder à '" + arg + "': Aucun fichier ou dossier de ce type");
        }
    }

    void cmdMan(String arg) {
        if (arg.equals("")) {
            println(BOLD + "MANUEL" + RESET);
            for (int i = 0; i < cmdNoms.length; i = i + 1) {
                if (cmdOk[i]) {
                    println("  " + cmdDesc[i]);
                }
            }
        } else {
            int idx = indexCommande(arg);
            if (idx != -1 && cmdOk[idx]) {
                println(cmdDesc[idx]);
            } else {
                println("Aucune entrée du manuel pour " + arg);
            }
        }
    }

    void cmdMv(String objet, String destination) {
        if (objet.equals("") || destination.equals("")) {
            println("mv: opérande manquant (essaie : mv potion inventaire/)");
        } else if (!destination.equals("inventaire/") && !destination.equals("inventaire")) {
            println("mv: tu ne peux déplacer les objets que vers inventaire/");
        } else {
            Objet o = objetAutour(1, objet);
            if (o == null) {
                println("mv: impossible d'évaluer '" + objet + "': Aucun fichier de ce type ici");
            } else if (tailleInventaire() >= TAILLE_INVENTAIRE) {
                println("mv: inventaire/ est plein (" + TAILLE_INVENTAIRE + " objets maximum)");
            } else {
                o.ramasse = true;
                println("'" + objet + "' -> 'inventaire/" + objet + "'");
            }
        }
    }

    void cmdRm(String objet) {
        if (objet.equals("")) {
            println("rm: opérande manquant");
            return;
        }
        Objet o = dansInventaire(objet);
        if (o == null) {
            println("rm: impossible de supprimer '" + objet + "': Aucun fichier de ce type dans inventaire/");
        } else if (objet.equals("potion") && COMMANDE_POTION.equals("rm")) {
            utiliserPotion(o);
        } else {
            consommer(o);
            println("'" + objet + "' supprimé.");
        }
    }

    void utiliserPotion(Objet potion) {
        consommer(potion);
        int avant = pv;
        pv = pv + SOIN_POTION;
        if (pv > PV_MAX) {
            pv = PV_MAX;
        }
        println(GREEN + "Tu bois la potion : +" + (pv - avant) + " PV (" + pv + "/" + PV_MAX + ")" + RESET);
    }

    // ------------------------------------------------------------------
    // AFFICHAGE
    // ------------------------------------------------------------------

    void afficher() {
        StringBuilder sb = new StringBuilder();
        sb.append("\u001b[2J\u001b[H"); // efface l'écran
        sb.append(BOLD + "=== LE CHEVALIER OUBLIÉ - test ===" + RESET + "\n\n");

        for (int y = 0; y < CARTE.length; y = y + 1) {
            for (int x = 0; x < CARTE[y].length(); x = x + 1) {
                sb.append(caseA(x, y));
            }
            sb.append("\n");
        }

        sb.append("\n");
        sb.append("PV  " + barrePv() + " " + pv + "/" + PV_MAX + "\n");
        sb.append("Inventaire (" + tailleInventaire() + "/" + TAILLE_INVENTAIRE + ") : " + contenuInventaire() + "\n");
        sb.append("\nFlèches : bouger | t : terminal | x : quitter\n");
        if (!message.equals("")) {
            sb.append("\n" + YELLOW + message + RESET + "\n");
        }
        print(sb.toString());
    }

    String caseA(int x, int y) {
        if (x == px && y == py) {
            return BOLD + CYAN + "@" + RESET;
        }
        for (int i = 0; i < objets.length; i = i + 1) {
            if (!objets[i].ramasse && objets[i].x == x && objets[i].y == y) {
                return PINK + "!" + RESET;
            }
        }
        char c = CARTE[y].charAt(x);
        if (c == '#') {
            return BRIGHT_BLACK + "#" + RESET;
        } else if (c == '^') {
            return RED + "^" + RESET;
        } else if (c == 'N') {
            return YELLOW + "N" + RESET;
        }
        return DIM + "." + RESET;
    }

    String barrePv() {
        int plein = pv / 10;
        String s = "[";
        for (int i = 0; i < 10; i = i + 1) {
            if (i < plein) {
                s = s + GREEN + "#" + RESET;
            } else {
                s = s + "-";
            }
        }
        return s + "]";
    }

    // ------------------------------------------------------------------
    // LECTURE DES TOUCHES (flèches) + MODE SECOURS
    // ------------------------------------------------------------------

    /** Tente de lire les touches une par une (flèches). Renvoie false si impossible. */
    boolean activerModeTouches() {
        try {
            tty = new FileInputStream("/dev/tty");
            if (!stty("-icanon -echo min 1 time 0")) {
                tty = null;
                return false;
            }
            return true;
        } catch (Exception e) {
            tty = null;
            return false;
        }
    }

    boolean stty(String options) {
        try {
            ProcessBuilder pb = new ProcessBuilder("sh", "-c", "stty " + options + " < /dev/tty");
            pb.inheritIO();
            return pb.start().waitFor() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    void passerEnModeLigne() {
        if (tty != null) {
            stty("icanon echo");
        }
    }

    void passerEnModeTouches() {
        if (tty != null) {
            stty("-icanon -echo min 1 time 0");
        }
    }

    void restaurerTerminal() {
        if (tty != null) {
            stty("sane");
        }
    }

    int lireTouche() {
        if (tty == null) {
            return lireToucheSecours();
        }
        try {
            int b = tty.read();
            if (b == 27) { // début d'une séquence de flèche : ESC [ A/B/C/D
                if (tty.available() > 0) {
                    int b2 = tty.read();
                    if ((b2 == '[' || b2 == 'O') && tty.available() > 0) {
                        return traduireFleche(tty.read());
                    }
                }
                return RIEN;
            }
            return traduireLettre(b);
        } catch (Exception e) {
            tty = null; // on bascule en secours
            return RIEN;
        }
    }

    int traduireFleche(int code) {
        if (code == 'A') {
            return HAUT;
        } else if (code == 'B') {
            return BAS;
        } else if (code == 'C') {
            return DROITE;
        } else if (code == 'D') {
            return GAUCHE;
        }
        return RIEN;
    }

    int traduireLettre(int b) {
        char c = Character.toLowerCase((char) b);
        if (c == 'z' || c == 'w') {
            return HAUT;
        } else if (c == 's') {
            return BAS;
        } else if (c == 'q' || c == 'a') {
            return GAUCHE;
        } else if (c == 'd') {
            return DROITE;
        } else if (c == 't' || c == 'x') {
            return c;
        }
        return RIEN;
    }

    /** Mode secours : on lit une ligne, puis on rend les lettres une par une. */
    int lireToucheSecours() {
        if (fileSecours.equals("")) {
            try {
                fileSecours = readString();
            } catch (Exception e) {
                enMarche = false;
                return RIEN;
            }
            if (fileSecours == null) {
                enMarche = false;
                fileSecours = "";
                return RIEN;
            }
        }
        if (fileSecours.equals("")) {
            return RIEN;
        }
        char c = fileSecours.charAt(0);
        fileSecours = fileSecours.substring(1);
        return traduireLettre(c);
    }
}
