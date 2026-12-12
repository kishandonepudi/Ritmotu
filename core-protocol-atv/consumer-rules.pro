# protobuf-javalite 4.x ships no R8 rules. The lite runtime resolves message fields by
# name (MessageSchema reads "field_" via reflection), so generated fields must keep names.
-keepclassmembers class * extends com.google.protobuf.GeneratedMessageLite {
    <fields>;
}
