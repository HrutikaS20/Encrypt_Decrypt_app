package com.example.project;

import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;

import java.nio.charset.StandardCharsets;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class DecryptActivity extends AppCompatActivity {

    private Button decryptBtn;
    private TextInputEditText msgEdt;
    private TextView decryptTV;
    private final String key = "1234567890abcdef"; // AES key (must be 16, 24, or 32 bytes)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_decrypt);

        decryptBtn = findViewById(R.id.idBtnDecrypt);
        msgEdt = findViewById(R.id.idEdtMsg);
        decryptTV = findViewById(R.id.idTVDecryptedData);

        decryptBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String encryptedMessage = msgEdt.getText().toString();
                if (encryptedMessage.isEmpty()) {
                    Toast.makeText(DecryptActivity.this, "Please enter encrypted data...", Toast.LENGTH_SHORT).show();
                } else {
                    try {
                        SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
                        String decryptedMessage = decryptMsg(encryptedMessage, secretKeySpec);
                        decryptTV.setText(decryptedMessage);
                    } catch (Exception e) {
                        Toast.makeText(DecryptActivity.this, "Failed to decrypt data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        e.printStackTrace();
                    }
                }
            }
        });
    }

    private String decryptMsg(String cipherText, SecretKeySpec secretKey) throws Exception {
        // Decode Base64
        byte[] combined = Base64.decode(cipherText, Base64.NO_WRAP);

        byte[] iv = new byte[16]; // AES block size is 16 bytes
        System.arraycopy(combined, 0, iv, 0, iv.length);

        byte[] encryptedBytes = new byte[combined.length - iv.length];
        System.arraycopy(combined, iv.length, encryptedBytes, 0, encryptedBytes.length);

        // Initialize cipher for AES in CBC mode
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        IvParameterSpec ivParams = new IvParameterSpec(iv);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivParams);

        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
        return new String(decryptedBytes, StandardCharsets.UTF_8); // Convert to String
    }
}