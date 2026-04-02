import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.security.MessageDigest;
import java.util.*;

public class PasswordManager {

    static SecretKeySpec secretKey;
    static final String FILE_NAME = "passwords.dat";

    public static void main(String[] args) {

        try {

            Scanner scanner = new Scanner(System.in);

            System.out.print("Enter Master Password: ");
            String masterPassword = scanner.nextLine();

            secretKey = generateKey(masterPassword);

            while (true) {

                System.out.println("\nPASSWORD MANAGER");
                System.out.println("1 Add Password");
                System.out.println("2 View Passwords");
                System.out.println("3 Delete Password");
                System.out.println("4 Exit");

                System.out.print("Enter choice: ");

                int choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {

                    case 1:
                        addPassword(scanner);
                        break;

                    case 2:
                        viewPasswords();
                        break;

                    case 3:
                        deletePassword(scanner);
                        break;

                    case 4:
                        System.out.println("Exiting...");
                        System.exit(0);

                    default:
                        System.out.println("Invalid choice");
                }
            }

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());
        }
    }

    static SecretKeySpec generateKey(String password) throws Exception {

        byte[] key = password.getBytes("UTF-8");

        MessageDigest sha = MessageDigest.getInstance("SHA-1");

        key = sha.digest(key);

        key = Arrays.copyOf(key, 16);

        return new SecretKeySpec(key, "AES");
    }

    static void addPassword(Scanner scanner) throws Exception {

        System.out.print("Enter Website: ");
        String site = scanner.nextLine();

        System.out.print("Enter Username: ");
        String username = scanner.nextLine();

        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        String data = site + "," + username + "," + password;

        String encryptedData = encrypt(data);

        FileWriter writer = new FileWriter(FILE_NAME, true);

        writer.write(encryptedData + "\n");

        writer.close();

        System.out.println("Saved Successfully!");
    }

    static void viewPasswords() throws Exception {

        File file = new File(FILE_NAME);

        if (!file.exists()) {

            System.out.println("No passwords stored.");

            return;
        }

        BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME));

        String line;

        int index = 1;

        while ((line = reader.readLine()) != null) {

            String decrypted = decrypt(line);

            System.out.println(index + ". " + decrypted);

            index++;
        }

        reader.close();
    }

    static void deletePassword(Scanner scanner) throws Exception {

        File file = new File(FILE_NAME);

        if (!file.exists()) {

            System.out.println("No passwords stored.");

            return;
        }

        List<String> lines = new ArrayList<>();

        BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME));

        String line;

        while ((line = reader.readLine()) != null) {

            lines.add(line);
        }

        reader.close();

        viewPasswords();

        System.out.print("Enter entry number to delete: ");

        int deleteIndex = scanner.nextInt();

        if (deleteIndex <= 0 || deleteIndex > lines.size()) {

            System.out.println("Invalid choice");

            return;
        }

        lines.remove(deleteIndex - 1);

        BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME));

        for (String l : lines) {

            writer.write(l);

            writer.newLine();
        }

        writer.close();

        System.out.println("Deleted Successfully!");
    }

    static String encrypt(String data) throws Exception {

        Cipher cipher = Cipher.getInstance("AES");

        cipher.init(Cipher.ENCRYPT_MODE, secretKey);

        return Base64.getEncoder().encodeToString(cipher.doFinal(data.getBytes()));
    }

    static String decrypt(String encryptedData) throws Exception {

        Cipher cipher = Cipher.getInstance("AES");

        cipher.init(Cipher.DECRYPT_MODE, secretKey);

        return new String(cipher.doFinal(Base64.getDecoder().decode(encryptedData)));
    }
}