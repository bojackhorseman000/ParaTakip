package com.personal.paratakip;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.webkit.*;
import android.widget.Toast;
import android.view.View;
import org.json.JSONObject;
import java.io.*;
import java.nio.charset.StandardCharsets;
public class MainActivity extends Activity {
 private WebView web; private String pending; private static final int EXPORT=100,IMPORT=101;
 @Override public void onCreate(Bundle state){super.onCreate(state);web=new WebView(this);setContentView(web);theme(getPreferences(MODE_PRIVATE).getBoolean("light",false));WebSettings settings=web.getSettings();settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);settings.setAllowFileAccess(true);settings.setAllowFileAccessFromFileURLs(false);settings.setAllowUniversalAccessFromFileURLs(false);settings.setAllowContentAccess(false);web.setWebChromeClient(new WebChromeClient());web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !r.getUrl().toString().equals("file:///android_asset/index.html");}});web.addJavascriptInterface(new Bridge(),"AndroidBridge");web.loadUrl("file:///android_asset/index.html");}
 private void theme(boolean light){int bg=light?android.graphics.Color.WHITE:android.graphics.Color.BLACK;web.setBackgroundColor(bg);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);int flags=getWindow().getDecorView().getSystemUiVisibility(),mask=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;getWindow().getDecorView().setSystemUiVisibility(light?flags|mask:flags&~mask);getPreferences(MODE_PRIVATE).edit().putBoolean("light",light).apply();}
 final class Bridge {
 @JavascriptInterface public void setTheme(boolean light){runOnUiThread(()->theme(light));}
 @JavascriptInterface public void exportFile(String name,String mime,String text){runOnUiThread(()->{pending=text;try{startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(mime).putExtra(Intent.EXTRA_TITLE,name),EXPORT);}catch(Exception e){pending=null;message("Dosya seçici açılamadı.");}});}
 @JavascriptInterface public void importFile(){runOnUiThread(()->{try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),IMPORT);}catch(Exception e){message("Dosya seçici açılamadı.");}});}
 }
 @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(res!=RESULT_OK||data==null||data.getData()==null){if(req==EXPORT)pending=null;return;}try{if(req==EXPORT){if(pending==null){message("Yedek oluşturmayı tekrar dene.");return;}try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){if(out==null)throw new IOException();out.write(pending.getBytes(StandardCharsets.UTF_8));}pending=null;message("Dosya kaydedildi.");}else if(req==IMPORT){ByteArrayOutputStream buf=new ByteArrayOutputStream();try(InputStream in=getContentResolver().openInputStream(data.getData())){if(in==null)throw new IOException();byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){buf.write(b,0,n);if(buf.size()>20000000)throw new IOException();}}web.evaluateJavascript("window.loadBackup("+JSONObject.quote(new String(buf.toByteArray(),StandardCharsets.UTF_8))+")",null);}}catch(Exception e){pending=null;message("Dosya işlemi başarısız.");}}
 private void message(String text){Toast.makeText(this,text,Toast.LENGTH_SHORT).show();}
 @Override public void onBackPressed(){web.evaluateJavascript("document.querySelector('dialog[open]')?(document.querySelector('dialog[open]').close(),true):false",v->{if(!"true".equals(v))super.onBackPressed();});}
}
