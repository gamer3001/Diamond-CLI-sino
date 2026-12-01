
import java.util.Scanner;

public class CasinoEducatif {

    static Scanner scanner = new Scanner(System.in);
    static int score = 0;

    static String[] questions = {
        "Quelle est la probabilite d'obtenir un 6 avec un de ?",
        "Quelle est la probabilite d'obtenir pile avec une piece ?",
        "Quelle est la probabilite d'obtenir un nombre pair avec un de ?",
        "Quelle est la probabilite de tirer un coeur dans un jeu de 52 cartes ?"
    };

    static String[][] reponses = {
        {"1/2", "1/6", "1/3"},
        {"1/3", "1/2", "1/4"},
        {"1/6", "1/3", "1/2"},
        {"1/4", "1/2", "1/13"}
    };

    static int[] bonnesReponses = {2, 2, 3, 1};

    static String[] explications = {
        "Un de possede 6 faces. Une seule correspond au 6.",
        "Une piece possede 2 faces equiprobables.",
        "Les nombres pairs sont 2, 4 et 6.",
        "Il y a 13 coeurs parmi les 52 cartes."
    };

    public static void main(String[] args) {

        int choix;

        do {
            System.out.println("\n===== CASINO EDUCATIF =====");
            System.out.println("1. Jouer au quiz");
            System.out.println("2. Voir mon score");
            System.out.println("3. Quitter");
            System.out.print("Votre choix : ");

            choix = scanner.nextInt();

            switch (choix) {

                case 1:
                    jouer();
                    break;

                case 2:
                    System.out.println("Votre score : " + score + " points");
                    break;

                case 3:
                    System.out.println("Merci d'avoir joue !");
                    break;

                default:
                    System.out.println("Choix invalide.");
            }

        } while (choix != 3);

        scanner.close();
    }

    public static void jouer() {

        int reponse;

        for (int i = 0; i < questions.length; i++) {

            System.out.println("\nQuestion " + (i + 1));
            System.out.println(questions[i]);

            for (int j = 0; j < reponses[i].length; j++) {
                System.out.println((j + 1) + ". " + reponses[i][j]);
            }

            System.out.print("Votre reponse : ");
            reponse = scanner.nextInt();

            if (reponse == bonnesReponses[i]) {

                System.out.println("Bonne reponse !");
                score += 100;

            } else {

                System.out.println("Mauvaise reponse.");
            }

            System.out.println("Explication : " + explications[i]);
        }

        System.out.println("\n===== FIN DE LA PARTIE =====");
        System.out.println("Score obtenu : " + score + " points");
    }
}

import java.util.Scanner;

public class CasinoEducatif {

    static Scanner scanner = new Scanner(System.in);
    static int score = 0;

    static String[] questions = {
        "Quelle est la probabilite d'obtenir un 6 avec un de ?",
        "Quelle est la probabilite d'obtenir pile avec une piece ?",
        "Quelle est la probabilite d'obtenir un nombre pair avec un de ?",
        "Quelle est la probabilite de tirer un coeur dans un jeu de 52 cartes ?"
    };

    static String[][] reponses = {
        {"1/2", "1/6", "1/3"},
        {"1/3", "1/2", "1/4"},
        {"1/6", "1/3", "1/2"},
        {"1/4", "1/2", "1/13"}
    };

    static int[] bonnesReponses = {2, 2, 3, 1};

    static String[] explications = {
        "Un de possede 6 faces. Une seule correspond au 6.",
        "Une piece possede 2 faces equiprobables.",
        "Les nombres pairs sont 2, 4 et 6.",
        "Il y a 13 coeurs parmi les 52 cartes."
    };

    public static void main(String[] args) {

        int choix;

        do {
            System.out.println("\n===== CASINO EDUCATIF =====");
            System.out.println("1. Jouer au quiz");
            System.out.println("2. Voir mon score");
            System.out.println("3. Quitter");
            System.out.print("Votre choix : ");

            choix = scanner.nextInt();

            switch (choix) {

                case 1:
                    jouer();
                    break;

                case 2:
                    System.out.println("Votre score : " + score + " points");
                    break;

                case 3:
                    System.out.println("Merci d'avoir joue !");
                    break;

                default:
                    System.out.println("Choix invalide.");
            }

        } while (choix != 3);

        scanner.close();
    }

    public static void jouer() {

        int reponse;

        for (int i = 0; i < questions.length; i++) {

            System.out.println("\nQuestion " + (i + 1));
            System.out.println(questions[i]);

            for (int j = 0; j < reponses[i].length; j++) {
                System.out.println((j + 1) + ". " + reponses[i][j]);
            }

            System.out.print("Votre reponse : ");
            reponse = scanner.nextInt();

            if (reponse == bonnesReponses[i]) {

                System.out.println("Bonne reponse !");
                score += 100;

            } else {

                System.out.println("Mauvaise reponse.");
            }

            System.out.println("Explication : " + explications[i]);
        }

        System.out.println("\n===== FIN DE LA PARTIE =====");
        System.out.println("Score obtenu : " + score + " points");
    }
}

