package dev.ethane.proto;

import com.google.protobuf.ByteString;
import com.google.protobuf.MessageOrBuilder;

public interface CommandResponseOrBuilder extends MessageOrBuilder {
   boolean getSuccess();

   ByteString getPayload();

   ByteString getNonce();
}
