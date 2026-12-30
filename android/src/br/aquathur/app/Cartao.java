package br.aquathur.app;
import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.*;
/** Entrega o cartao ou a copia ao aplicativo que a pessoa escolher, e recebe a foto tirada pela camera. */
public class Cartao extends ContentProvider {
  static File arq(Context c) { return new File(c.getCacheDir(), "cartao.jpg"); }
  static File copia(Context c) { return new File(c.getCacheDir(), "copia.json"); }
  static File camera(Context c) { return new File(c.getCacheDir(), "camera.jpg"); }
  static void gravar(Context c, byte[] b) throws IOException { Atualizador.gravar(arq(c), b); }
  static Uri uri(Context c, String n) { return Uri.parse("content://" + c.getPackageName() + ".cartao/" + n); }
  static Intent enviar(Uri u, String tipo, String texto) {
    Intent i = new Intent(Intent.ACTION_SEND).setType(tipo).putExtra(Intent.EXTRA_STREAM, u).putExtra(Intent.EXTRA_TEXT, texto).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
    i.setClipData(ClipData.newRawUri("", u)); return i;
  }
  static Intent convite(Context c, String texto) { return enviar(uri(c, "meu-aquario-" + System.currentTimeMillis() + ".jpg"), "image/jpeg", texto); }
  static Intent conviteCopia(Context c, String dia) { return enviar(uri(c, "aquathur-" + dia.replaceAll("[^0-9-]", "") + ".json"), "application/json", "Cópia de segurança do Aquathur"); }
  static Intent foto(Context c) {
    camera(c).delete(); Uri u = uri(c, "camera.jpg");
    Intent i = new Intent("android.media.action.IMAGE_CAPTURE").putExtra("output", u).addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
    i.setClipData(ClipData.newRawUri("", u)); return i;
  }
  File qual(Uri u) { String n = String.valueOf(u.getLastPathSegment()); return n.equals("camera.jpg") ? camera(getContext()) : n.endsWith(".json") ? copia(getContext()) : arq(getContext()); }
  @Override public boolean onCreate() { return true; }
  @Override public String getType(Uri u) { return String.valueOf(u.getLastPathSegment()).endsWith(".json") ? "application/json" : "image/jpeg"; }
  @Override public ParcelFileDescriptor openFile(Uri u, String m) throws FileNotFoundException {
    File f = qual(u);
    if ("r".equals(m)) return ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY);
    if (!f.equals(camera(getContext()))) throw new FileNotFoundException("somente leitura");
    return ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_WRITE | ParcelFileDescriptor.MODE_CREATE | ParcelFileDescriptor.MODE_TRUNCATE);
  }
  @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) {
    String[] q = p == null ? new String[]{"_display_name", "_size"} : p; Object[] v = new Object[q.length];
    String nome = u.getLastPathSegment(); if (nome != null && nome.startsWith("meu-aquario")) nome = "meu-aquario.jpg";
    for (int i = 0; i < q.length; i++) v[i] = "_display_name".equals(q[i]) ? nome : "_size".equals(q[i]) ? (Object) qual(u).length() : null;
    MatrixCursor c = new MatrixCursor(q, 1); c.addRow(v); return c;
  }
  @Override public Uri insert(Uri u, ContentValues v) { return null; }
  @Override public int delete(Uri u, String s, String[] a) { return 0; }
  @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
