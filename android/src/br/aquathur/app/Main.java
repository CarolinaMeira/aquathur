package br.aquathur.app;
import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;
import java.io.*;
import java.util.*;
public class Main extends Activity {
  static final String BASE = "https://appassets.androidplatform.net/";
  static final String NOVIDADES = "https://raw.githubusercontent.com/CarolinaMeira/aquathur/main/";
  WebView w; Atualizador at; volatile byte[] pagina; long ultima; volatile boolean buscando;
  ValueCallback<Uri[]> escolha;
  WebResourceResponse vazio() { return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", new HashMap<String,String>(), new ByteArrayInputStream(new byte[0])); }
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    int v = 0; try { v = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode; } catch (Exception e) { }
    at = new Atualizador(new java.io.File(getFilesDir(), "site"), NOVIDADES + (getPackageName().endsWith(".amigos") ? "amigos/" : "app/"), v);
    w = new WebView(this);
    w.setBackgroundColor(0xff07100f);
    WebSettings s = w.getSettings();
    s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setDatabaseEnabled(true);
    s.setAllowFileAccess(false); s.setAllowContentAccess(true);
    w.addJavascriptInterface(new Ponte(), "Celular");
    w.setWebViewClient(new WebViewClient() {
      @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
        String u = r.getUrl().toString();
        if (u.startsWith("blob:") || u.startsWith("data:")) return null;
        // servicos de IA que a pagina pode chamar; o resto da internet fica bloqueado
        if (u.startsWith("https://api.anthropic.com/") || u.startsWith("https://generativelanguage.googleapis.com/")) return null;
        if (!u.startsWith(BASE)) return vazio();
        String p = r.getUrl().getPath().substring(1);
        String m = p.endsWith(".html") ? "text/html" : p.endsWith(".css") ? "text/css" : p.endsWith(".jpg") ? "image/jpeg" : p.endsWith(".woff2") ? "font/woff2" : "application/octet-stream";
        byte[] n = pagina; if (p.equals("index.html") && n != null) return new WebResourceResponse(m, "utf-8", new ByteArrayInputStream(n));
        try { return new WebResourceResponse(m, m.startsWith("text") ? "utf-8" : null, getAssets().open(p)); }
        catch (IOException e) { return vazio(); }
      }
      @Override public boolean shouldOverrideUrlLoading(WebView v, String u) {
        if (u.startsWith(BASE)) return false;
        if (u.startsWith("https://")) try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u))); } catch (ActivityNotFoundException e) { }
        return true;
      }
    });
    w.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> c, FileChooserParams p) {
        if (escolha != null) escolha.onReceiveValue(null);
        escolha = c;
        Intent i = new Intent(Intent.ACTION_GET_CONTENT); i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("image/*");
        try { startActivityForResult(i, 1); } catch (ActivityNotFoundException e) { escolha = null; return false; }
        return true;
      }
    });
    setContentView(w);
    abrir();
  }
  void abrir() {
    pagina = null;
    try { java.io.File f = at.escolher(); if (f != null) pagina = Atualizador.ler(new FileInputStream(f)); } catch (IOException e) { }
    w.loadUrl(BASE + "index.html");
  }
  void procurar() {
    if (buscando || System.currentTimeMillis() - ultima < 600000) return;
    buscando = true;
    new Thread() { public void run() {
      try {
        final boolean nova = at.buscar(); ultima = System.currentTimeMillis();
        if (nova) runOnUiThread(new Runnable() { public void run() { w.evaluateJavascript("window.novaVersao&&window.novaVersao()", null); } });
      } catch (Exception e) { /* sem internet: tenta na proxima vez que abrir */ }
      buscando = false;
    } }.start();
  }
  @Override protected void onActivityResult(int q, int r, Intent d) {
    super.onActivityResult(q, r, d);
    if (q == 1 && escolha != null) { escolha.onReceiveValue(r == RESULT_OK && d != null && d.getData() != null ? new Uri[]{d.getData()} : null); escolha = null; }
  }
  @Override public void onBackPressed() { if (w.canGoBack()) w.goBack(); else super.onBackPressed(); }
  @Override protected void onPause() { super.onPause(); w.onPause(); }
  @Override protected void onResume() { super.onResume(); w.onResume(); permissao(); procurar(); }
  @Override public void onRequestPermissionsResult(int q, String[] p, int[] r) { super.onRequestPermissionsResult(q, p, r); permissao(); }
  void permissao() { w.evaluateJavascript("window.permissaoAvisos&&window.permissaoAvisos()", null); }
  class Ponte {
    @JavascriptInterface public void avisos(String j) { Avisos.guardar(Main.this, j); }
    @JavascriptInterface public boolean compartilhar(String b64, String texto) {
      try { Cartao.gravar(Main.this, android.util.Base64.decode(b64, android.util.Base64.DEFAULT)); } catch (Exception e) { return false; }
      final Intent i = Cartao.convite(Main.this, texto);
      runOnUiThread(new Runnable() { public void run() { try { startActivity(Intent.createChooser(i, "Compartilhar meu aquário")); } catch (ActivityNotFoundException e) { } } });
      return true;
    }
    @JavascriptInterface public boolean podeAvisar() { return Avisos.pode(Main.this); }
    @JavascriptInterface public void testarAviso() { Avisos.mostrar(Main.this, 3, "O Aquathur está pronto para avisar", "É assim que os avisos vão aparecer."); }
    @JavascriptInterface public void pedirAvisos() { runOnUiThread(new Runnable() { public void run() {
      if (android.os.Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 2); else permissao(); } }); }
    @JavascriptInterface public void abrirAjustes() { runOnUiThread(new Runnable() { public void run() {
      Intent i = android.os.Build.VERSION.SDK_INT >= 26 ? new Intent("android.settings.APP_NOTIFICATION_SETTINGS").putExtra("android.provider.extra.APP_PACKAGE", getPackageName())
        : new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + getPackageName()));
      try { startActivity(i); } catch (ActivityNotFoundException e) { } } }); }
    @JavascriptInterface public void pronto() { at.pronto(); }
    @JavascriptInterface public void recarregar() { runOnUiThread(new Runnable() { public void run() { abrir(); w.clearHistory(); } }); }
    @JavascriptInterface public void copiar(final String t) { runOnUiThread(new Runnable() { public void run() {
      ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Aquathur", t)); } }); }
  }
}
