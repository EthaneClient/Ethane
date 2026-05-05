package dev.ethane.proto;

import com.google.protobuf.AbstractParser;
import com.google.protobuf.ByteString;
import com.google.protobuf.CodedInputStream;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.ExtensionRegistryLite;
import com.google.protobuf.GeneratedMessageV3;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.Message;
import com.google.protobuf.Parser;
import com.google.protobuf.UninitializedMessageException;
import com.google.protobuf.UnknownFieldSet;
import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.FieldDescriptor;
import com.google.protobuf.Descriptors.OneofDescriptor;
import com.google.protobuf.GeneratedMessageV3.BuilderParent;
import com.google.protobuf.GeneratedMessageV3.FieldAccessorTable;
import com.google.protobuf.GeneratedMessageV3.UnusedPrivateParameter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;

public final class CommandRequest extends GeneratedMessageV3 implements CommandRequestOrBuilder {
   private static final long serialVersionUID = 0L;
   public static final int COMMAND_ID_FIELD_NUMBER = 1;
   private volatile Object commandId_ = "";
   public static final int PAYLOAD_FIELD_NUMBER = 2;
   private ByteString payload_ = ByteString.EMPTY;
   public static final int NONCE_FIELD_NUMBER = 3;
   private ByteString nonce_ = ByteString.EMPTY;
   private byte memoizedIsInitialized = -1;
   private static final CommandRequest DEFAULT_INSTANCE = new CommandRequest();
   private static final Parser<CommandRequest> PARSER = new AbstractParser<CommandRequest>() {
      public CommandRequest parsePartialFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
         CommandRequest.Builder builder = CommandRequest.newBuilder();

         try {
            builder.mergeFrom(input, extensionRegistry);
         } catch (InvalidProtocolBufferException var5) {
            throw var5.setUnfinishedMessage(builder.buildPartial());
         } catch (UninitializedMessageException var6) {
            throw var6.asInvalidProtocolBufferException().setUnfinishedMessage(builder.buildPartial());
         } catch (IOException var7) {
            throw new InvalidProtocolBufferException(var7).setUnfinishedMessage(builder.buildPartial());
         }

         return builder.buildPartial();
      }
   };

   private CommandRequest(com.google.protobuf.GeneratedMessageV3.Builder<?> builder) {
      super(builder);
   }

   private CommandRequest() {
      this.commandId_ = "";
      this.payload_ = ByteString.EMPTY;
      this.nonce_ = ByteString.EMPTY;
   }

   protected Object newInstance(UnusedPrivateParameter unused) {
      return new CommandRequest();
   }

   public static final Descriptor getDescriptor() {
      return CommanderProto.internal_static_command_service_CommandRequest_descriptor;
   }

   protected FieldAccessorTable internalGetFieldAccessorTable() {
      return CommanderProto.internal_static_command_service_CommandRequest_fieldAccessorTable
         .ensureFieldAccessorsInitialized(CommandRequest.class, CommandRequest.Builder.class);
   }

   @Override
   public String getCommandId() {
      Object ref = this.commandId_;
      if (ref instanceof String) {
         return (String)ref;
      } else {
         ByteString bs = (ByteString)ref;
         String s = bs.toStringUtf8();
         this.commandId_ = s;
         return s;
      }
   }

   @Override
   public ByteString getCommandIdBytes() {
      Object ref = this.commandId_;
      if (ref instanceof String) {
         ByteString b = ByteString.copyFromUtf8((String)ref);
         this.commandId_ = b;
         return b;
      } else {
         return (ByteString)ref;
      }
   }

   @Override
   public ByteString getPayload() {
      return this.payload_;
   }

   @Override
   public ByteString getNonce() {
      return this.nonce_;
   }

   public final boolean isInitialized() {
      byte isInitialized = this.memoizedIsInitialized;
      if (isInitialized == 1) {
         return true;
      } else if (isInitialized == 0) {
         return false;
      } else {
         this.memoizedIsInitialized = 1;
         return true;
      }
   }

   public void writeTo(CodedOutputStream output) throws IOException {
      if (!GeneratedMessageV3.isStringEmpty(this.commandId_)) {
         GeneratedMessageV3.writeString(output, 1, this.commandId_);
      }

      if (!this.payload_.isEmpty()) {
         output.writeBytes(2, this.payload_);
      }

      if (!this.nonce_.isEmpty()) {
         output.writeBytes(3, this.nonce_);
      }

      this.getUnknownFields().writeTo(output);
   }

   public int getSerializedSize() {
      int size = this.memoizedSize;
      if (size != -1) {
         return size;
      } else {
         size = 0;
         if (!GeneratedMessageV3.isStringEmpty(this.commandId_)) {
            size += GeneratedMessageV3.computeStringSize(1, this.commandId_);
         }

         if (!this.payload_.isEmpty()) {
            size += CodedOutputStream.computeBytesSize(2, this.payload_);
         }

         if (!this.nonce_.isEmpty()) {
            size += CodedOutputStream.computeBytesSize(3, this.nonce_);
         }

         size += this.getUnknownFields().getSerializedSize();
         this.memoizedSize = size;
         return size;
      }
   }

   @Override
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      } else if (!(obj instanceof CommandRequest other)) {
         return super.equals(obj);
      } else if (!this.getCommandId().equals(other.getCommandId())) {
         return false;
      } else if (!this.getPayload().equals(other.getPayload())) {
         return false;
      } else {
         return !this.getNonce().equals(other.getNonce()) ? false : this.getUnknownFields().equals(other.getUnknownFields());
      }
   }

   @Override
   public int hashCode() {
      if (this.memoizedHashCode != 0) {
         return this.memoizedHashCode;
      } else {
         int hash = 41;
         hash = 19 * hash + getDescriptor().hashCode();
         hash = 37 * hash + 1;
         hash = 53 * hash + this.getCommandId().hashCode();
         hash = 37 * hash + 2;
         hash = 53 * hash + this.getPayload().hashCode();
         hash = 37 * hash + 3;
         hash = 53 * hash + this.getNonce().hashCode();
         hash = 29 * hash + this.getUnknownFields().hashCode();
         this.memoizedHashCode = hash;
         return hash;
      }
   }

   public static CommandRequest parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
      return (CommandRequest)PARSER.parseFrom(data);
   }

   public static CommandRequest parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
      return (CommandRequest)PARSER.parseFrom(data, extensionRegistry);
   }

   public static CommandRequest parseFrom(ByteString data) throws InvalidProtocolBufferException {
      return (CommandRequest)PARSER.parseFrom(data);
   }

   public static CommandRequest parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
      return (CommandRequest)PARSER.parseFrom(data, extensionRegistry);
   }

   public static CommandRequest parseFrom(byte[] data) throws InvalidProtocolBufferException {
      return (CommandRequest)PARSER.parseFrom(data);
   }

   public static CommandRequest parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
      return (CommandRequest)PARSER.parseFrom(data, extensionRegistry);
   }

   public static CommandRequest parseFrom(InputStream input) throws IOException {
      return (CommandRequest)GeneratedMessageV3.parseWithIOException(PARSER, input);
   }

   public static CommandRequest parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
      return (CommandRequest)GeneratedMessageV3.parseWithIOException(PARSER, input, extensionRegistry);
   }

   public static CommandRequest parseDelimitedFrom(InputStream input) throws IOException {
      return (CommandRequest)GeneratedMessageV3.parseDelimitedWithIOException(PARSER, input);
   }

   public static CommandRequest parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
      return (CommandRequest)GeneratedMessageV3.parseDelimitedWithIOException(PARSER, input, extensionRegistry);
   }

   public static CommandRequest parseFrom(CodedInputStream input) throws IOException {
      return (CommandRequest)GeneratedMessageV3.parseWithIOException(PARSER, input);
   }

   public static CommandRequest parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
      return (CommandRequest)GeneratedMessageV3.parseWithIOException(PARSER, input, extensionRegistry);
   }

   public CommandRequest.Builder newBuilderForType() {
      return newBuilder();
   }

   public static CommandRequest.Builder newBuilder() {
      return DEFAULT_INSTANCE.toBuilder();
   }

   public static CommandRequest.Builder newBuilder(CommandRequest prototype) {
      return DEFAULT_INSTANCE.toBuilder().mergeFrom(prototype);
   }

   public CommandRequest.Builder toBuilder() {
      return this == DEFAULT_INSTANCE ? new CommandRequest.Builder() : new CommandRequest.Builder().mergeFrom(this);
   }

   protected CommandRequest.Builder newBuilderForType(BuilderParent parent) {
      return new CommandRequest.Builder(parent);
   }

   public static CommandRequest getDefaultInstance() {
      return DEFAULT_INSTANCE;
   }

   public static Parser<CommandRequest> parser() {
      return PARSER;
   }

   public Parser<CommandRequest> getParserForType() {
      return PARSER;
   }

   public CommandRequest getDefaultInstanceForType() {
      return DEFAULT_INSTANCE;
   }

   public static final class Builder extends com.google.protobuf.GeneratedMessageV3.Builder<CommandRequest.Builder> implements CommandRequestOrBuilder {
      private int bitField0_;
      private Object commandId_ = "";
      private ByteString payload_ = ByteString.EMPTY;
      private ByteString nonce_ = ByteString.EMPTY;

      public static final Descriptor getDescriptor() {
         return CommanderProto.internal_static_command_service_CommandRequest_descriptor;
      }

      protected FieldAccessorTable internalGetFieldAccessorTable() {
         return CommanderProto.internal_static_command_service_CommandRequest_fieldAccessorTable
            .ensureFieldAccessorsInitialized(CommandRequest.class, CommandRequest.Builder.class);
      }

      private Builder() {
      }

      private Builder(BuilderParent parent) {
         super(parent);
      }

      public CommandRequest.Builder clear() {
         super.clear();
         this.bitField0_ = 0;
         this.commandId_ = "";
         this.payload_ = ByteString.EMPTY;
         this.nonce_ = ByteString.EMPTY;
         return this;
      }

      public Descriptor getDescriptorForType() {
         return CommanderProto.internal_static_command_service_CommandRequest_descriptor;
      }

      public CommandRequest getDefaultInstanceForType() {
         return CommandRequest.getDefaultInstance();
      }

      public CommandRequest build() {
         CommandRequest result = this.buildPartial();
         if (!result.isInitialized()) {
            throw newUninitializedMessageException(result);
         } else {
            return result;
         }
      }

      public CommandRequest buildPartial() {
         CommandRequest result = new CommandRequest(this);
         if (this.bitField0_ != 0) {
            this.buildPartial0(result);
         }

         this.onBuilt();
         return result;
      }

      private void buildPartial0(CommandRequest result) {
         int from_bitField0_ = this.bitField0_;
         if ((from_bitField0_ & 1) != 0) {
            result.commandId_ = this.commandId_;
         }

         if ((from_bitField0_ & 2) != 0) {
            result.payload_ = this.payload_;
         }

         if ((from_bitField0_ & 4) != 0) {
            result.nonce_ = this.nonce_;
         }
      }

      public CommandRequest.Builder clone() {
         return (CommandRequest.Builder)super.clone();
      }

      public CommandRequest.Builder setField(FieldDescriptor field, Object value) {
         return (CommandRequest.Builder)super.setField(field, value);
      }

      public CommandRequest.Builder clearField(FieldDescriptor field) {
         return (CommandRequest.Builder)super.clearField(field);
      }

      public CommandRequest.Builder clearOneof(OneofDescriptor oneof) {
         return (CommandRequest.Builder)super.clearOneof(oneof);
      }

      public CommandRequest.Builder setRepeatedField(FieldDescriptor field, int index, Object value) {
         return (CommandRequest.Builder)super.setRepeatedField(field, index, value);
      }

      public CommandRequest.Builder addRepeatedField(FieldDescriptor field, Object value) {
         return (CommandRequest.Builder)super.addRepeatedField(field, value);
      }

      public CommandRequest.Builder mergeFrom(Message other) {
         if (other instanceof CommandRequest) {
            return this.mergeFrom((CommandRequest)other);
         } else {
            super.mergeFrom(other);
            return this;
         }
      }

      public CommandRequest.Builder mergeFrom(CommandRequest other) {
         if (other == CommandRequest.getDefaultInstance()) {
            return this;
         } else {
            if (!other.getCommandId().isEmpty()) {
               this.commandId_ = other.commandId_;
               this.bitField0_ |= 1;
               this.onChanged();
            }

            if (other.getPayload() != ByteString.EMPTY) {
               this.setPayload(other.getPayload());
            }

            if (other.getNonce() != ByteString.EMPTY) {
               this.setNonce(other.getNonce());
            }

            this.mergeUnknownFields(other.getUnknownFields());
            this.onChanged();
            return this;
         }
      }

      public final boolean isInitialized() {
         return true;
      }

      public CommandRequest.Builder mergeFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
         if (extensionRegistry == null) {
            throw new NullPointerException();
         } else {
            try {
               boolean done = false;

               while (!done) {
                  int tag = input.readTag();
                  switch (tag) {
                     case 0:
                        done = true;
                        break;
                     case 10:
                        this.commandId_ = input.readStringRequireUtf8();
                        this.bitField0_ |= 1;
                        break;
                     case 18:
                        this.payload_ = input.readBytes();
                        this.bitField0_ |= 2;
                        break;
                     case 26:
                        this.nonce_ = input.readBytes();
                        this.bitField0_ |= 4;
                        break;
                     default:
                        if (!super.parseUnknownField(input, extensionRegistry, tag)) {
                           done = true;
                        }
                  }
               }
            } catch (InvalidProtocolBufferException var8) {
               throw var8.unwrapIOException();
            } finally {
               this.onChanged();
            }

            return this;
         }
      }

      @Override
      public String getCommandId() {
         Object ref = this.commandId_;
         if (!(ref instanceof String)) {
            ByteString bs = (ByteString)ref;
            String s = bs.toStringUtf8();
            this.commandId_ = s;
            return s;
         } else {
            return (String)ref;
         }
      }

      @Override
      public ByteString getCommandIdBytes() {
         Object ref = this.commandId_;
         if (ref instanceof String) {
            ByteString b = ByteString.copyFromUtf8((String)ref);
            this.commandId_ = b;
            return b;
         } else {
            return (ByteString)ref;
         }
      }

      public CommandRequest.Builder setCommandId(String value) {
         if (value == null) {
            throw new NullPointerException();
         } else {
            this.commandId_ = value;
            this.bitField0_ |= 1;
            this.onChanged();
            return this;
         }
      }

      public CommandRequest.Builder clearCommandId() {
         this.commandId_ = CommandRequest.getDefaultInstance().getCommandId();
         this.bitField0_ &= -2;
         this.onChanged();
         return this;
      }

      public CommandRequest.Builder setCommandIdBytes(ByteString value) {
         if (value == null) {
            throw new NullPointerException();
         } else {
            CommandRequest.checkByteStringIsUtf8(value);
            this.commandId_ = value;
            this.bitField0_ |= 1;
            this.onChanged();
            return this;
         }
      }

      @Override
      public ByteString getPayload() {
         return this.payload_;
      }

      public CommandRequest.Builder setPayload(ByteString value) {
         if (value == null) {
            throw new NullPointerException();
         } else {
            this.payload_ = value;
            this.bitField0_ |= 2;
            this.onChanged();
            return this;
         }
      }

      public CommandRequest.Builder clearPayload() {
         this.bitField0_ &= -3;
         this.payload_ = CommandRequest.getDefaultInstance().getPayload();
         this.onChanged();
         return this;
      }

      @Override
      public ByteString getNonce() {
         return this.nonce_;
      }

      public CommandRequest.Builder setNonce(ByteString value) {
         if (value == null) {
            throw new NullPointerException();
         } else {
            this.nonce_ = value;
            this.bitField0_ |= 4;
            this.onChanged();
            return this;
         }
      }

      public CommandRequest.Builder clearNonce() {
         this.bitField0_ &= -5;
         this.nonce_ = CommandRequest.getDefaultInstance().getNonce();
         this.onChanged();
         return this;
      }

      public final CommandRequest.Builder setUnknownFields(UnknownFieldSet unknownFields) {
         return (CommandRequest.Builder)super.setUnknownFields(unknownFields);
      }

      public final CommandRequest.Builder mergeUnknownFields(UnknownFieldSet unknownFields) {
         return (CommandRequest.Builder)super.mergeUnknownFields(unknownFields);
      }
   }
}
