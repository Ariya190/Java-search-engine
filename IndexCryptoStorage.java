import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
public class IndexCryptoStorage {
    private static final String CIPHER_ALGORITHM = "AES/GCM/NoPadding";
    private static final String KDF_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int SALT_LENGTH_BYTES = 16;
    private static final int IV_LENGTH_BYTES = 12;
    private static final int GCM_TAG_LENGTH_BITS = 128;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int ITERATIONS = 65536;
    public static void saveEncryptedIndex(InvertedIndex index, Path outputPath, String password)
            throws IOException, GeneralSecurityException {
                byte[] plainBytes;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(index);
            plainBytes = bos.toByteArray();
        }
        SecureRandom secureRandom = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH_BYTES];
        byte[] iv = new byte[IV_LENGTH_BYTES];
        secureRandom.nextBytes(salt);
        secureRandom.nextBytes(iv);
        SecretKey secretKey = deriveKeyFromPassword(password, salt);
        Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, gcmSpec);

        byte[] cipherText = cipher.doFinal(plainBytes);
        ByteBuffer byteBuffer = ByteBuffer.allocate(salt.length + iv.length + cipherText.length);
        byteBuffer.put(salt);
        byteBuffer.put(iv);
        byteBuffer.put(cipherText);

        Files.write(outputPath, byteBuffer.array());
    }
    public static InvertedIndex loadEncryptedIndex(Path inputPath, String password)
            throws IOException, GeneralSecurityException, ClassNotFoundException {
                byte[] fileBytes = Files.readAllBytes(inputPath);
        ByteBuffer byteBuffer = ByteBuffer.wrap(fileBytes);
        byte[] salt = new byte[SALT_LENGTH_BYTES];
        byteBuffer.get(salt);

        byte[] iv = new byte[IV_LENGTH_BYTES];
        byteBuffer.get(iv);
        byte[] cipherText = new byte[byteBuffer.remaining()];
        byteBuffer.get(cipherText);
        SecretKey secretKey = deriveKeyFromPassword(password, salt);
        Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmSpec);
        byte[] plainBytes = cipher.doFinal(cipherText);
        try (ByteArrayInputStream bis = new ByteArrayInputStream(plainBytes);
             ObjectInputStream ois = new ObjectInputStream(bis)) {
            return (InvertedIndex) ois.readObject();
        }
}
private static SecretKey deriveKeyFromPassword(String password, byte[] salt)
            throws GeneralSecurityException {
        SecretKeyFactory factory = SecretKeyFactory.getInstance(KDF_ALGORITHM);
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS);
        byte[] keyBytes = factory.generateSecret(spec).getEncoded();
        return new SecretKeySpec(keyBytes, "AES");
    }
}
