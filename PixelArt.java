class PixelArt extends Program {

    // Palette : un même indice donne la lettre et les composantes R, G, B
    // (même représentation que dans le TP CTP : 4 tableaux alignés)
    final char[] CODES = new char[]{'.', 'N', 'r', 'j', 'b'};
    final int[]  RED   = new int[]{  0,    30, 230, 255, 255};
    final int[]  GREEN = new int[]{  0,    30,  50, 210, 255};
    final int[]  BLUE  = new int[]{  0,    40,  60,  60, 255};

    // Le dessin : une chaîne par ligne, une lettre par pixel ('.' = transparent)
    final String[] SPRITE = new String[]{
        "..NNNN..",
        ".NrrrrN.",
        "NrjrrjrN",
        "NrrrrrrN",
        ".NrNNrN.",
        "..NNNN.."
    };

    int colorIndex(char letter) {
        for (int i = 0; i < length(CODES); i = i + 1) {
            if (CODES[i] == letter) {
                return i;
            }
        }
        return 0; // lettre inconnue -> transparent
    }

    // Affiche un pixel : un fond coloré (foreground = false) sur "scale" espaces
    String pixel(char letter, int scale) {
        String result = "";
        int idx = colorIndex(letter);
        if (idx == 0) {
            for (int i = 0; i < scale; i = i + 1) {
                result = result + ' ';
            }
        } else {
            result = result + rgb(RED[idx], GREEN[idx], BLUE[idx], false);
            for (int i = 0; i < scale; i = i + 1) {
                result = result + ' ';
            }
            result = result + RESET;
        }
        return result;
    }

    // Un pixel du dessin = 2 caractères de large pour faire un carré
    void show(String[] sprite, int zoom) {
        for (int line = 0; line < length(sprite); line = line + 1) {
            String row = "";
            for (int column = 0; column < length(sprite[line]); column = column + 1) {
                row = row + pixel(charAt(sprite[line], column), 2 * zoom);
            }
            for (int repeat = 0; repeat < zoom; repeat = repeat + 1) {
                println(row);
            }
        }
    }

    void algorithm() {
        show(SPRITE, 1);
        println();
        show(SPRITE, 2);
    }
}
