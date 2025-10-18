package com.example.project;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class EncryptActivity extends AppCompatActivity {

    private TextInputEditText msgEdt;
    private TextView encryptDataTV;
    private Button encryptBtn, copyBtn;
    private final String key = "1234567890abcdef"; // AES key (must be 16, 24, or 32 bytes)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_encrypt);

        msgEdt = findViewById(R.id.idEdtMsg);
        encryptBtn = findViewById(R.id.idBtnEncrypt);
        copyBtn = findViewById(R.id.idBtnCopy);
        encryptDataTV = findViewById(R.id.idTVEncryptedData);

        copyBtn.setEnabled(false);

        encryptBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String message = msgEdt.getText().toString();
                if (message.isEmpty()) {
                    Toast.makeText(EncryptActivity.this, "Please enter a message to encrypt...", Toast.LENGTH_SHORT).show();
                } else {
                    try {
                        SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
                        String encryptedMessage = encryptMsg(message, secretKeySpec);
                        encryptDataTV.setText(encryptedMessage);
                        copyBtn.setEnabled(true);
                    } catch (Exception e) {
                        Toast.makeText(EncryptActivity.this, "Failed to encrypt data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        e.printStackTrace();
                    }
                }
            }
        });

        copyBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ClipboardManager clipboardManager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("Encrypted Data", encryptDataTV.getText());
                clipboardManager.setPrimaryClip(clip);
                Toast.makeText(EncryptActivity.this, "Copied to Clipboard!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String encryptMsg(String message, SecretKeySpec secretKey) throws Exception {
        // Generate a random IV
        byte[] iv = new byte[16]; // AES block size is 16 bytes
        SecureRandom random = new SecureRandom();
        random.nextBytes(iv);
        IvParameterSpec ivParams = new IvParameterSpec(iv);

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivParams);

        byte[] encryptedBytes = cipher.doFinal(message.getBytes(StandardCharsets.UTF_8));

        byte[] combined = new byte[iv.length + encryptedBytes.length];
        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(encryptedBytes, 0, combined, iv.length, encryptedBytes.length);

        return Base64.encodeToString(combined, Base64.NO_WRAP);
    }
}