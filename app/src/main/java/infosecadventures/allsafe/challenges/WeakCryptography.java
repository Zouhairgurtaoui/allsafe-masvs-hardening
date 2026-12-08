
package infosecadventures.allsafe.challenges;

import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;

import androidx.fragment.app.Fragment;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import infosecadventures.allsafe.R;
import infosecadventures.allsafe.utils.SnackUtil;

public class WeakCryptography extends Fragment {

    private static final String TAG = "ALLSAFE";
    private static final String KEY_ALIAS = "AllsafeAESKey";

    private static final int IV_SIZE = 12;
    private static final int GCM_TAG_SIZE = 128;

    // ==========================================
    // 1. SECURE KEY MANAGEMENT - ANDROID KEYSTORE
    // ==========================================

    private static SecretKey getSecretKey() throws Exception {

        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);

        if (keyStore.containsAlias(KEY_ALIAS)) {
            KeyStore.SecretKeyEntry entry =
                    (KeyStore.SecretKeyEntry)
                            keyStore.getEntry(KEY_ALIAS, null);

            return entry.getSecretKey();
        }

        KeyGenerator keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                "AndroidKeyStore"
        );

        KeyGenParameterSpec keySpec =
                new KeyGenParameterSpec.Builder(
                        KEY_ALIAS,
                        KeyProperties.PURPOSE_ENCRYPT |
                                KeyProperties.PURPOSE_DECRYPT
                )
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(
                                KeyProperties.ENCRYPTION_PADDING_NONE
                        )
                        .setKeySize(256)
                        .build();

        keyGenerator.init(keySpec);

        return keyGenerator.generateKey();
    }

    // ==========================================
    // 2. AES-GCM ENCRYPTION
    // ==========================================

    public static String encrypt(String value) {

        try {
            SecretKey secretKey = getSecretKey();

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

            cipher.init(Cipher.ENCRYPT_MODE, secretKey);

            byte[] iv = cipher.getIV();

            byte[] encryptedData = cipher.doFinal(
                    value.getBytes(StandardCharsets.UTF_8)
            );

            // Store IV followed by encrypted data
            ByteBuffer buffer = ByteBuffer.allocate(
                    iv.length + encryptedData.length
            );

            buffer.put(iv);
            buffer.put(encryptedData);

            // Encode the result using Base64
            return Base64.encodeToString(
                    buffer.array(),
                    Base64.NO_WRAP
            );

        } catch (Exception e) {
            Log.e(TAG, "Encryption error", e);
            return null;
        }
    }

    // ==========================================
    // 3. AES-GCM DECRYPTION
    // ==========================================

    public static String decrypt(String encryptedValue) {

        try {
            byte[] decodedData = Base64.decode(
                    encryptedValue,
                    Base64.NO_WRAP
            );

            ByteBuffer buffer = ByteBuffer.wrap(decodedData);

            byte[] iv = new byte[IV_SIZE];
            buffer.get(iv);

            byte[] encryptedData = new byte[buffer.remaining()];
            buffer.get(encryptedData);

            SecretKey secretKey = getSecretKey();

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

            GCMParameterSpec spec = new GCMParameterSpec(
                    GCM_TAG_SIZE,
                    iv
            );

            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec);

            byte[] decryptedData = cipher.doFinal(encryptedData);

            return new String(
                    decryptedData,
                    StandardCharsets.UTF_8
            );

        } catch (Exception e) {
            Log.e(TAG, "Decryption error", e);
            return null;
        }
    }

    // ==========================================
    // 4. SHA-256 HASHING
    // ==========================================

    public static String sha256Hash(String text) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    text.getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder result = new StringBuilder();

            for (byte b : hash) {
                result.append(
                        String.format("%02X", b & 0xFF)
                );
            }

            return result.toString();

        } catch (Exception e) {
            Log.e(TAG, "SHA-256 hashing error", e);
            return "";
        }
    }

    // ==========================================
    // 5. SECURE RANDOM NUMBER GENERATION
    // ==========================================

    public static String randomNumber() {

        SecureRandom secureRandom = new SecureRandom();

        int number = secureRandom.nextInt(100000) + 1;

        return Integer.toString(number);
    }

    // ==========================================
    // 6. USER INTERFACE
    // ==========================================

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {

        View view = inflater.inflate(
                R.layout.fragment_weak_cryptography,
                container,
                false
        );

        final EditText secret = view.findViewById(R.id.secret);
        

        // Encryption
        view.findViewById(R.id.encrypt).setOnClickListener(v -> {

            String plainText = secret.getText().toString();

            if (!plainText.isEmpty()) {

                String result = encrypt(plainText);

                if (result != null) {
                    SnackUtil.INSTANCE.simpleMessage(
                            requireActivity(),
                            "Encrypted: " + result
                    );
                } else {
                    SnackUtil.INSTANCE.simpleMessage(
                            requireActivity(),
                            "Encryption failed!"
                    );
                }

            } else {
                SnackUtil.INSTANCE.simpleMessage(
                        requireActivity(),
                        "First, you have to enter your secrets!"
                );
            }
        });

        // SHA-256 Hashing
        view.findViewById(R.id.hash).setOnClickListener(v -> {

            String plainText = secret.getText().toString();

            if (!plainText.isEmpty()) {

                String result = sha256Hash(plainText);

                SnackUtil.INSTANCE.simpleMessage(
                        requireActivity(),
                        "SHA-256 Hash: " + result
                );

            } else {
                SnackUtil.INSTANCE.simpleMessage(
                        requireActivity(),
                        "First, you have to enter your secrets!"
                );
            }
        });

        // Secure Random
        view.findViewById(R.id.random).setOnClickListener(v ->

                SnackUtil.INSTANCE.simpleMessage(
                        requireActivity(),
                        "Random: " + randomNumber()
                )
        );

        return view;
    }
}
