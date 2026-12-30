package airlinemanagementsystem;

import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.*;

/** One local profile per role. Only the application data file lives on disk. */
final class LocalProfile {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int VERSION = 1;
    private final Path file;
    private final byte[] salt;
    private final SecretKey key;
    private final byte[] context;
    private boolean created;

    private LocalProfile(Path file, String role, String name, String id, char[] password,
                         byte[] salt, boolean existing) throws GeneralSecurityException {
        this.file = file;
        this.salt = salt;
        this.created = existing;
        context = (role + "\n" + name.toLowerCase(Locale.ROOT) + "\n" +
                   id.toLowerCase(Locale.ROOT)).getBytes(StandardCharsets.UTF_8);
        PBEKeySpec spec = new PBEKeySpec(password, salt, 600_000, 256);
        try {
            byte[] raw = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                                         .generateSecret(spec).getEncoded();
            try { key = new SecretKeySpec(raw, "AES"); }
            finally { Arrays.fill(raw, (byte) 0); }
        } finally { spec.clearPassword(); }
    }

    static Path file(Path folder, String role) {
        return folder.resolve(switch(role){
            case "Admin" -> "admin.dat";
            case "Customer" -> "customer.dat";
            case "Pilot" -> "pilot.dat";
            case "Crew manager" -> "crew.dat";
            default -> throw new IllegalArgumentException("Select a role.");
        });
    }

    static Records open(Path folder, String role, String name, String id, char[] password, boolean setup) {
        Path file = file(folder, role);
        try {
            byte[] salt = new byte[16];
            byte[] payload = null;
            if (setup) {
                if (Files.exists(file)) throw new IllegalStateException("Profile already exists. Go back and sign in.");
                RANDOM.nextBytes(salt);
            } else {
                try (DataInputStream in = new DataInputStream(Files.newInputStream(file))) {
                    if (in.readInt() != VERSION) throw new IOException();
                    in.readFully(salt);
                    payload = in.readAllBytes();
                }
            }
            LocalProfile profile = new LocalProfile(file, role, name, id, password, salt, !setup);
            Records records = new Records(profile, setup ? null : profile.decrypt(payload));
            if (setup) records.save();
            return records;
        } catch (AEADBadTagException e) {
            throw new IllegalArgumentException("Check your sign-in details and try again.");
        } catch (GeneralSecurityException | IOException e) {
            throw new IllegalStateException("Could not open this profile on this device.");
        } finally { Arrays.fill(password, '\0'); }
    }

    private Cipher cipher(int mode, byte[] iv) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(mode, key, new GCMParameterSpec(128, iv));
        cipher.updateAAD(context);
        return cipher;
    }
    private byte[] decrypt(byte[] payload) throws GeneralSecurityException, IOException {
        if (payload.length < 28) throw new IOException();
        return cipher(Cipher.DECRYPT_MODE, Arrays.copyOf(payload,12))
                .doFinal(payload,12,payload.length-12);
    }
    void write(byte[] data) {
        try {
            byte[] iv = new byte[12];
            RANDOM.nextBytes(iv);
            byte[] bytes = cipher(Cipher.ENCRYPT_MODE,iv).doFinal(data);
            Files.createDirectories(file.getParent());
            Path temp = Files.createTempFile(file.getParent(),"profile-",".tmp");
            try {
                try(DataOutputStream out = new DataOutputStream(Files.newOutputStream(temp))) {
                    out.writeInt(VERSION);
                    out.write(salt);
                    out.write(iv);
                    out.write(bytes);
                }
                if (created) Files.move(temp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
                else Files.move(temp,file);
                created = true;
            } finally { Files.deleteIfExists(temp); }
        } catch (GeneralSecurityException | IOException e) {
            throw new IllegalStateException("Could not save this profile. Check folder access.");
        } finally { Arrays.fill(data,(byte) 0); }
    }
}
