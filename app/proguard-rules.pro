# Keep WebView JS interface
-keepclassmembers class com.esim.tracker.MainActivity$WebAppInterface {
    @android.webkit.JavascriptInterface <methods>;
}
