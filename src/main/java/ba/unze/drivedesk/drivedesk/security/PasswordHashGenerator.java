
package ba.unze.drivedesk.drivedesk.security;

import java.io.Console;
import java.util.Arrays;
import java.util.Scanner;

public class PasswordHashGenerator {

    private static final String[] USERNAMES = {
            "admin",
            "amila.cehajic",
            "demo.instruktor"
    };

    private PasswordHashGenerator() {
    }

    public static void main(String[] args) {

        Console console = System.console();
        Scanner scanner = new Scanner(System.in);

        if (console == null) {
            System.out.println(
                    "UPOZORENJE: Lozinke unesene u ovom terminalu mogu biti vidljive."
            );
            System.out.println(
                    "Ako zelis skriven unos, pokreni alat iz pravog sistemskog terminala."
            );
        }

        System.out.println("DRIVEDESK - INICIJALIZACIJA LOZINKI");
        System.out.println("-----------------------------------");
        System.out.println("Za svaki racun postavi novu lozinku.");
        System.out.println("Minimalna duzina lozinke je 12 znakova.");

        for (String username : USERNAMES) {

            System.out.println("\nKorisnicki racun: " + username);

            char[] password = readPassword(
                    "Unesi novu lozinku: ",
                    console,
                    scanner
            );

            char[] confirmation = readPassword(
                    "Ponovi lozinku: ",
                    console,
                    scanner
            );

            if (!Arrays.equals(password, confirmation)) {
                System.out.println("Greska: Lozinke se ne podudaraju.");
                System.out.println("Pokreni alat ponovo.");
                Arrays.fill(password, '\0');
                Arrays.fill(confirmation, '\0');
                return;
            }

            if (password.length < 12) {
                System.out.println(
                        "Greska: Lozinka mora imati najmanje 12 znakova."
                );
                System.out.println("Pokreni alat ponovo.");
                Arrays.fill(password, '\0');
                Arrays.fill(confirmation, '\0');
                return;
            }

            String plainPassword = new String(password);
            String hash = PasswordHasher.hashPassword(plainPassword);

            System.out.println("\nSQL naredba za " + username + ":");
            System.out.println(
                    "UPDATE users SET password_hash = '" + hash +
                            "' WHERE username = '" + username +
                            "' AND password_hash = 'TEMPORARY_HASH_NOT_FOR_LOGIN';"
            );

            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
            plainPassword = null;
        }

        System.out.println("\nGenerisanje zavrseno.");
        System.out.println(
                "Kopiraj SQL naredbe u svoj MySQL Workbench i izvrsi ih."
        );
    }

    private static char[] readPassword(
            String prompt,
            Console console,
            Scanner scanner
    ) {

        if (console != null) {
            char[] password = console.readPassword("%s", prompt);
            return password != null ? password : new char[0];
        }

        System.out.print(prompt);
        return scanner.nextLine().toCharArray();
    }
}
