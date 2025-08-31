// Keep Firebase models (if using reflection)
-keepclassmembers class ** {
    @com.google.firebase.firestore.PropertyName <fields>;
}
