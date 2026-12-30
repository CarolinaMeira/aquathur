package br.aquathur.app;
import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.*;
/** Entrega o cartao, e so ele, ao aplicativo que a pessoa escolher para compartilhar. */
public class Cartao extends ContentProvider {
  static File arq(Context c) { return new File(c.getCacheDir(), "cartao.jpg"); }
  static void gravar(Context c, byte[] b) throws IOException { Atualizador.gravar(arq(c), b); }
  static Intent convite(Context c, String texto) {
    Uri u = Uri.parse("content://" + c.getPackageName() + ".cartao/meu-aquario-" + System.currentTimeMillis() + ".jpg");
    Intent i = new Intent(Intent.ACTION_SEND).setType("image/jpeg").putExtra(Intent.EXTRA_STREAM, u).putExtra(Intent.EXTRA_TEXT, texto).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
    i.setClipData(ClipData.newRawUri("", u)); return i;
  }
  @Override public boolean onCreate() { return true; }
  @Override public String getType(Uri u) { return "image/jpeg"; }
  @Override public ParcelFileDescriptor openFile(Uri u, String m) throws FileNotFoundException {
    if (!"r".equals(m)) throw new FileNotFoundException("somente leitura");
    return ParcelFileDescriptor.open(arq(getContext()), ParcelFileDescriptor.MODE_READ_ONLY);
  }
  @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) {
    String[] q = p == null ? new String[]{"_display_name", "_size"} : p; Object[] v = new Object[q.length];
    for (int i = 0; i < q.length; i++) v[i] = "_display_name".equals(q[i]) ? "meu-aquario.jpg" : "_size".equals(q[i]) ? (Object) arq(getContext()).length() : null;
    MatrixCursor c = new MatrixCursor(q, 1); c.addRow(v); return c;
  }
  @Override public Uri insert(Uri u, ContentValues v) { return null; }
  @Override public int delete(Uri u, String s, String[] a) { return 0; }
  @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
