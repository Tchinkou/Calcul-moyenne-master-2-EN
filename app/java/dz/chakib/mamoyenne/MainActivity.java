package dz.chakib.mamoyenne;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebView;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import org.json.JSONObject;

/** Affiche assets/index.html et lui donne accès au stockage interne du téléphone. */
public class MainActivity extends Activity {
  private static final int EXPORT = 1, IMPORT = 2;
  private WebView web;
  private String aExporter;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    if (b != null) aExporter = b.getString("export");
    web = new WebView(this);
    web.setBackgroundColor(0xFFF3F5F9);
    web.getSettings().setJavaScriptEnabled(true);
    web.addJavascriptInterface(new Pont(), "Android");
    setContentView(web);
    web.loadUrl("file:///android_asset/index.html");
  }

  @Override protected void onSaveInstanceState(Bundle b) {
    super.onSaveInstanceState(b);
    b.putString("export", aExporter);
  }

  @Override public void onBackPressed() {
    web.evaluateJavascript("retour()", new ValueCallback<String>() {
      @Override public void onReceiveValue(String v) { if (!"true".equals(v)) finish(); }
    });
  }

  @Override protected void onActivityResult(int code, int res, Intent d) {
    if (res != RESULT_OK || d == null || d.getData() == null) return;
    try {
      if (code == EXPORT && aExporter != null) {
        OutputStream o = getContentResolver().openOutputStream(d.getData());
        try { o.write(aExporter.getBytes("UTF-8")); } finally { o.close(); }
        message("Sauvegarde enregistrée");
      } else if (code == IMPORT) {
        InputStream in = getContentResolver().openInputStream(d.getData());
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        try {
          byte[] t = new byte[8192];
          int n;
          while ((n = in.read(t)) > 0) o.write(t, 0, n);
        } finally { in.close(); }
        web.evaluateJavascript("restaurer(" + JSONObject.quote(o.toString("UTF-8")) + ")", null);
      }
    } catch (Exception e) {
      message("Impossible de lire ou d'écrire ce fichier");
    }
  }

  private void message(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

  private void ouvrir(final Intent i, final int code) {
    runOnUiThread(new Runnable() {
      @Override public void run() {
        try { startActivityForResult(i, code); }
        catch (Exception e) { message("Aucun gestionnaire de fichiers disponible"); }
      }
    });
  }

  private class Pont {
    @JavascriptInterface public String lire() {
      return getSharedPreferences("notes", Context.MODE_PRIVATE).getString("donnees", "");
    }
    @JavascriptInterface public boolean ecrire(String s) {
      return getSharedPreferences("notes", Context.MODE_PRIVATE).edit().putString("donnees", s).commit();
    }
    @JavascriptInterface public void exporter(String s, String nom) {
      aExporter = s;
      ouvrir(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
          .setType("application/json").putExtra(Intent.EXTRA_TITLE, nom), EXPORT);
    }
    @JavascriptInterface public void importer() {
      ouvrir(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), IMPORT);
    }
  }
}
