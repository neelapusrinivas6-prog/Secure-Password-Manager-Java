import java.util.*;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.util.Base64;
import java.io.*;

public class PasswordManager {

    static SecretKeySpec secretKey;
    static final String FILE_NAME = "credentials.dat";

    public static void main(String[] args) {
        try {
            Scanner scanner = new Scanner(System.in);

            System.out.print("Enter Master Password: ");
            String masterPassword = scanner.nextLine();
            secretKey = generateKey(masterPassword);

            while(true){
                System.out.println("\nPASSWORD MANAGER");
                System.out.println("1 Add Credential");
                System.out.println("2 View Credential");
                System.out.println("3 Delete Credential");
                System.out.println("4 Exit");
                System.out.print("Enter choice: ");
                int choice = scanner.nextInt();
                scanner.nextLine();

                switch(choice){
                    case 1: addCredential(scanner); break;
                    case 2: viewCredential(scanner); break;
                    case 3: deleteCredential(scanner); break;
                    case 4: System.exit(0);
                    default: System.out.println("Invalid choice");
                }
            }
        } catch(Exception e){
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

    static void addCredential(Scanner scanner) throws Exception {
        System.out.print("Enter Site Name: ");
        String site = scanner.nextLine();
        System.out.print("Enter Username: ");
        String username = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        String data = site + "," + username + "," + password;
        String encrypted = encrypt(data);

        FileWriter writer = new FileWriter(FILE_NAME,true);
        writer.write(encrypted+"\n");
        writer.close();

        System.out.println("Credential added successfully!");
    }

    static void viewCredential(Scanner scanner) throws Exception {
        System.out.print("Enter Site Name to retrieve: ");
        String site = scanner.nextLine();

        File file = new File(FILE_NAME);
        if(!file.exists()){
            System.out.println("No credentials found.");
            return;
        }

        BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME));
        String line;
        boolean found = false;
        while((line = reader.readLine()) != null){
            String decrypted = decrypt(line);
            String[] parts = decrypted.split(",");
            if(parts[0].equalsIgnoreCase(site)){
                System.out.println("Username: " + parts[1]);
                System.out.println("Password: " + parts[2]);
                found = true;
                break;
            }
        }
        reader.close();

        if(!found) System.out.println("Credential not found for this site.");
    }

    static void deleteCredential(Scanner scanner) throws Exception {
        System.out.print("Enter Site Name to delete: ");
        String site = scanner.nextLine();

        File file = new File(FILE_NAME);
        if(!file.exists()){
            System.out.println("No credentials found.");
            return;
        }

        List<String> allLines = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME));
        String line;
        boolean deleted = false;
        while((line = reader.readLine()) != null){
            String decrypted = decrypt(line);
            String[] parts = decrypted.split(",");
            if(parts[0].equalsIgnoreCase(site)){
                deleted = true;
                continue; // skip writing this line
            }
            allLines.add(line);
        }
        reader.close();

        FileWriter writer = new FileWriter(FILE_NAME);
        for(String l: allLines) writer.write(l+"\n");
        writer.close();

        if(deleted) System.out.println("Credential deleted successfully!");
        else System.out.println("Site not found.");
    }

    static String encrypt(String data) throws Exception{
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        return Base64.getEncoder().encodeToString(cipher.doFinal(data.getBytes()));
    }

    static String decrypt(String encrypted) throws Exception{
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        return new String(cipher.doFinal(Base64.getDecoder().decode(encrypted)));
    }
}