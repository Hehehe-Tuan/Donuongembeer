package com.hoangnhat.donuong;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.DownloadListener;
import android.content.Intent;
import android.net.Uri;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import java.util.concurrent.TimeUnit;

public class MainActivity extends Activity {
    private WebView webView;
    private FirebaseAuth auth;
    private String verificationId;
    private PhoneAuthProvider.ForceResendingToken resendToken;
    private EditText phoneInput, codeInput;
    private TextView statusText;
    private Button sendButton, verifyButton;
    private final int BG = Color.rgb(16,18,20), PANEL = Color.rgb(25,29,32), ORANGE = Color.rgb(255,118,38), WHITE = Color.WHITE;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
        auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) showApp(); else showLogin();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
    }
    private EditText edit(String hint, int inputType) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setTextSize(16); e.setTextColor(WHITE); e.setHintTextColor(Color.LTGRAY);
        e.setHint(hint); e.setInputType(inputType); e.setPadding(18, 12, 18, 12); e.setBackground(shape(PANEL, 24)); return e;
    }
    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setTextColor(Color.rgb(30,16,8)); b.setTextSize(14); b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setAllCaps(false); b.setBackground(shape(ORANGE, 24)); return b;
    }
    private void showLogin() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setGravity(Gravity.CENTER_VERTICAL); root.setPadding(26,30,26,30); root.setBackgroundColor(BG);
        TextView logo = text("🔥 ĐỒ NƯỚNG HOÀNG NHẬT", 23, ORANGE, true); logo.setGravity(Gravity.CENTER); root.addView(logo);
        TextView subtitle = text("Đăng nhập bằng số điện thoại", 14, Color.LTGRAY, false); subtitle.setGravity(Gravity.CENTER); subtitle.setPadding(0,10,0,28); root.addView(subtitle);
        phoneInput = edit("Số điện thoại, ví dụ 0912345678", 3); root.addView(phoneInput, new LinearLayout.LayoutParams(-1,58));
        sendButton = button("GỬI MÃ XÁC MINH"); LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1,54); bp.topMargin=14; root.addView(sendButton,bp);
        codeInput = edit("Nhập mã OTP gồm 6 số", 2); codeInput.setVisibility(View.GONE); LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1,58); cp.topMargin=14; root.addView(codeInput,cp);
        verifyButton = button("XÁC NHẬN ĐĂNG NHẬP"); verifyButton.setVisibility(View.GONE); LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(-1,54); vp.topMargin=12; root.addView(verifyButton,vp);
        statusText = text("Mã xác minh sẽ được gửi qua SMS.", 12, Color.LTGRAY, false); statusText.setPadding(2,18,2,0); root.addView(statusText);
        TextView foot = text("Phiên bản Android 2.0 • Bảo mật bằng Firebase", 11, Color.GRAY, false); foot.setGravity(Gravity.CENTER); LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,-2);fp.topMargin=42;root.addView(foot,fp);
        setContentView(root);
        sendButton.setOnClickListener(v -> sendOtp()); verifyButton.setOnClickListener(v -> verifyOtp());
    }
    private String normalizePhone(String raw) {
        String p = raw.trim().replace(" ", "").replace("-", "");
        if (p.startsWith("0")) p = "+84" + p.substring(1);
        else if (p.startsWith("84")) p = "+" + p;
        return p;
    }
    private void sendOtp() {
        String phone = normalizePhone(phoneInput.getText().toString());
        if (!phone.matches("\\+?[1-9][0-9]{8,14}")) { statusText.setText("Số điện thoại chưa đúng. Hãy nhập số có mã quốc gia Việt Nam."); return; }
        sendButton.setEnabled(false); statusText.setText("Đang gửi mã xác minh…");
        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(auth).setPhoneNumber(phone).setTimeout(60L, TimeUnit.SECONDS).setActivity(this).setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            @Override public void onVerificationCompleted(PhoneAuthCredential credential) { signIn(credential); }
            @Override public void onVerificationFailed(FirebaseException e) { sendButton.setEnabled(true); statusText.setText("Không gửi được mã: " + e.getLocalizedMessage()); }
            @Override public void onCodeSent(String id, PhoneAuthProvider.ForceResendingToken token) {
                verificationId=id; resendToken=token; sendButton.setEnabled(true); codeInput.setVisibility(View.VISIBLE); verifyButton.setVisibility(View.VISIBLE);
                statusText.setText("Đã gửi mã SMS. Vui lòng kiểm tra tin nhắn điện thoại.");
            }
        }).build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }
    private void verifyOtp() {
        String code=codeInput.getText().toString().trim();
        if (verificationId==null || code.length()!=6) { statusText.setText("Hãy nhập đủ 6 số OTP."); return; }
        verifyButton.setEnabled(false); statusText.setText("Đang xác minh…");
        signIn(PhoneAuthProvider.getCredential(verificationId, code));
    }
    private void signIn(PhoneAuthCredential credential) {
        auth.signInWithCredential(credential).addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) showApp();
            else { if(verifyButton!=null) verifyButton.setEnabled(true); if(statusText!=null) statusText.setText("Đăng nhập thất bại: "+(task.getException()==null?"Vui lòng thử lại":task.getException().getLocalizedMessage())); }
        });
    }
    private void showApp() {
        webView = new WebView(this); webView.setBackgroundColor(BG);
        WebSettings settings=webView.getSettings(); settings.setJavaScriptEnabled(true); settings.setDomStorageEnabled(true); settings.setAllowFileAccess(true); settings.setDatabaseEnabled(true); settings.setDefaultTextEncodingName("UTF-8");
        webView.setWebViewClient(new WebViewClient()); webView.setWebChromeClient(new WebChromeClient());
        webView.setDownloadListener((url, userAgent, contentDisposition, mimeType, contentLength) -> { try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch(Exception ignored){} });
        setContentView(webView); webView.loadUrl("file:///android_asset/index.html");
    }
    @Override public void onBackPressed() { if(webView!=null && webView.canGoBack()) webView.goBack(); else super.onBackPressed(); }
}
