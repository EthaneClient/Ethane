package dev.ethane.proto;

import com.google.protobuf.ByteString;
import com.google.protobuf.MessageOrBuilder;

public interface CommandRequestOrBuilder extends MessageOrBuilder {
   String getCommandId();

   ByteString getCommandIdBytes();

   ByteString getPayload();

   ByteString getNonce();
}
