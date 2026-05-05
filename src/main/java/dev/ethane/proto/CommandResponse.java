package dev.ethane.proto;

import com.google.protobuf.AbstractParser;
import com.google.protobuf.ByteString;
import com.google.protobuf.CodedInputStream;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.ExtensionRegistryLite;
import com.google.protobuf.GeneratedMessageV3;
import com.google.protobuf.Internal;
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

public final class CommandResponse extends GeneratedMessageV3 implements CommandResponseOrBuilder {
   private static final long serialVersionUID = 0L;
   public static final int SUCCESS_FIELD_NUMBER = 1;
   private boolean success_ = false;
   public static final int PAYLOAD_FIELD_NUMBER = 2;
   private ByteString payload_ = ByteString.EMPTY;
   public static final int NONCE_FIELD_NUMBER = 3;
   private ByteString nonce_ = ByteString.EMPTY;
   private byte memoizedIsInitialized = -1;
   private static final CommandResponse DEFAULT_INSTANCE = new CommandResponse();
   private static final Parser<CommandResponse> PARSER = new AbstractParser<CommandResponse>() {
      public CommandResponse parsePartialFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
         CommandResponse.Builder builder = CommandResponse.newBuilder();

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

   private CommandResponse(com.google.protobuf.GeneratedMessageV3.Builder<?> builder) {
      super(builder);
   }

   private CommandResponse() {
      this.payload_ = ByteString.EMPTY;
      this.nonce_ = ByteString.EMPTY;
   }

   protected Object newInstance(UnusedPrivateParameter unused) {
      return new CommandResponse();
   }

   public static final Descriptor getDescriptor() {
      return CommanderProto.internal_static_command_service_CommandResponse_descriptor;
   }

   protected FieldAccessorTable internalGetFieldAccessorTable() {
      return CommanderProto.internal_static_command_service_CommandResponse_fieldAccessorTable
         .ensureFieldAccessorsInitialized(CommandResponse.class, CommandResponse.Builder.class);
   }

   @Override
   public boolean getSuccess() {
      return this.success_;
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
      if (this.success_) {
         output.writeBool(1, this.success_);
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
         if (this.success_) {
            size += CodedOutputStream.computeBoolSize(1, this.success_);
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
      } else if (!(obj instanceof CommandResponse other)) {
         return super.equals(obj);
      } else if (this.getSuccess() != other.getSuccess()) {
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
         hash = 53 * hash + Internal.hashBoolean(this.getSuccess());
         hash = 37 * hash + 2;
         hash = 53 * hash + this.getPayload().hashCode();
         hash = 37 * hash + 3;
         hash = 53 * hash + this.getNonce().hashCode();
         hash = 29 * hash + this.getUnknownFields().hashCode();
         this.memoizedHashCode = hash;
         return hash;
      }
   }

   public static CommandResponse parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
      return (CommandResponse)PARSER.parseFrom(data);
   }

   public static CommandResponse parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
      return (CommandResponse)PARSER.parseFrom(data, extensionRegistry);
   }

   public static CommandResponse parseFrom(ByteString data) throws InvalidProtocolBufferException {
      return (CommandResponse)PARSER.parseFrom(data);
   }

   public static CommandResponse parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
      return (CommandResponse)PARSER.parseFrom(data, extensionRegistry);
   }

   public static CommandResponse parseFrom(byte[] data) throws InvalidProtocolBufferException {
      return (CommandResponse)PARSER.parseFrom(data);
   }

   public static CommandResponse parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
      return (CommandResponse)PARSER.parseFrom(data, extensionRegistry);
   }

   public static CommandResponse parseFrom(InputStream input) throws IOException {
      return (CommandResponse)GeneratedMessageV3.parseWithIOException(PARSER, input);
   }

   public static CommandResponse parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
      return (CommandResponse)GeneratedMessageV3.parseWithIOException(PARSER, input, extensionRegistry);
   }

   public static CommandResponse parseDelimitedFrom(InputStream input) throws IOException {
      return (CommandResponse)GeneratedMessageV3.parseDelimitedWithIOException(PARSER, input);
   }

   public static CommandResponse parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
      return (CommandResponse)GeneratedMessageV3.parseDelimitedWithIOException(PARSER, input, extensionRegistry);
   }

   public static CommandResponse parseFrom(CodedInputStream input) throws IOException {
      return (CommandResponse)GeneratedMessageV3.parseWithIOException(PARSER, input);
   }

   public static CommandResponse parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
      return (CommandResponse)GeneratedMessageV3.parseWithIOException(PARSER, input, extensionRegistry);
   }

   public CommandResponse.Builder newBuilderForType() {
      return newBuilder();
   }

   public static CommandResponse.Builder newBuilder() {
      return DEFAULT_INSTANCE.toBuilder();
   }

   public static CommandResponse.Builder newBuilder(CommandResponse prototype) {
      return DEFAULT_INSTANCE.toBuilder().mergeFrom(prototype);
   }

   public CommandResponse.Builder toBuilder() {
      return this == DEFAULT_INSTANCE ? new CommandResponse.Builder() : new CommandResponse.Builder().mergeFrom(this);
   }

   protected CommandResponse.Builder newBuilderForType(BuilderParent parent) {
      return new CommandResponse.Builder(parent);
   }

   public static CommandResponse getDefaultInstance() {
      return DEFAULT_INSTANCE;
   }

   public static Parser<CommandResponse> parser() {
      return PARSER;
   }

   public Parser<CommandResponse> getParserForType() {
      return PARSER;
   }

   public CommandResponse getDefaultInstanceForType() {
      return DEFAULT_INSTANCE;
   }

   public static final class Builder extends com.google.protobuf.GeneratedMessageV3.Builder<CommandResponse.Builder> implements CommandResponseOrBuilder {
      private int bitField0_;
      private boolean success_;
      private ByteString payload_ = ByteString.EMPTY;
      private ByteString nonce_ = ByteString.EMPTY;

      public static final Descriptor getDescriptor() {
         return CommanderProto.internal_static_command_service_CommandResponse_descriptor;
      }

      protected FieldAccessorTable internalGetFieldAccessorTable() {
         return CommanderProto.internal_static_command_service_CommandResponse_fieldAccessorTable
            .ensureFieldAccessorsInitialized(CommandResponse.class, CommandResponse.Builder.class);
      }

      private Builder() {
      }

      private Builder(BuilderParent parent) {
         super(parent);
      }

      public CommandResponse.Builder clear() {
         super.clear();
         this.bitField0_ = 0;
         this.success_ = false;
         this.payload_ = ByteString.EMPTY;
         this.nonce_ = ByteString.EMPTY;
         return this;
      }

      public Descriptor getDescriptorForType() {
         return CommanderProto.internal_static_command_service_CommandResponse_descriptor;
      }

      public CommandResponse getDefaultInstanceForType() {
         return CommandResponse.getDefaultInstance();
      }

      public CommandResponse build() {
         CommandResponse result = this.buildPartial();
         if (!result.isInitialized()) {
            throw newUninitializedMessageException(result);
         } else {
            return result;
         }
      }

      public CommandResponse buildPartial() {
         CommandResponse result = new CommandResponse(this);
         if (this.bitField0_ != 0) {
            this.buildPartial0(result);
         }

         this.onBuilt();
         return result;
      }

      private void buildPartial0(CommandResponse result) {
         int from_bitField0_ = this.bitField0_;
         if ((from_bitField0_ & 1) != 0) {
            result.success_ = this.success_;
         }

         if ((from_bitField0_ & 2) != 0) {
            result.payload_ = this.payload_;
         }

         if ((from_bitField0_ & 4) != 0) {
            result.nonce_ = this.nonce_;
         }
      }

      public CommandResponse.Builder clone() {
         return (CommandResponse.Builder)super.clone();
      }

      public CommandResponse.Builder setField(FieldDescriptor field, Object value) {
         return (CommandResponse.Builder)super.setField(field, value);
      }

      public CommandResponse.Builder clearField(FieldDescriptor field) {
         return (CommandResponse.Builder)super.clearField(field);
      }

      public CommandResponse.Builder clearOneof(OneofDescriptor oneof) {
         return (CommandResponse.Builder)super.clearOneof(oneof);
      }

      public CommandResponse.Builder setRepeatedField(FieldDescriptor field, int index, Object value) {
         return (CommandResponse.Builder)super.setRepeatedField(field, index, value);
      }

      public CommandResponse.Builder addRepeatedField(FieldDescriptor field, Object value) {
         return (CommandResponse.Builder)super.addRepeatedField(field, value);
      }

      public CommandResponse.Builder mergeFrom(Message other) {
         if (other instanceof CommandResponse) {
            return this.mergeFrom((CommandResponse)other);
         } else {
            super.mergeFrom(other);
            return this;
         }
      }

      public CommandResponse.Builder mergeFrom(CommandResponse other) {
         if (other == CommandResponse.getDefaultInstance()) {
            return this;
         } else {
            if (other.getSuccess()) {
               this.setSuccess(other.getSuccess());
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

      public CommandResponse.Builder mergeFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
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
                     case 8:
                        this.success_ = input.readBool();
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
      public boolean getSuccess() {
         return this.success_;
      }

      public CommandResponse.Builder setSuccess(boolean value) {
         this.success_ = value;
         this.bitField0_ |= 1;
         this.onChanged();
         return this;
      }

      public CommandResponse.Builder clearSuccess() {
         this.bitField0_ &= -2;
         this.success_ = false;
         this.onChanged();
         return this;
      }

      @Override
      public ByteString getPayload() {
         return this.payload_;
      }

      public CommandResponse.Builder setPayload(ByteString value) {
         if (value == null) {
            throw new NullPointerException();
         } else {
            this.payload_ = value;
            this.bitField0_ |= 2;
            this.onChanged();
            return this;
         }
      }

      public CommandResponse.Builder clearPayload() {
         this.bitField0_ &= -3;
         this.payload_ = CommandResponse.getDefaultInstance().getPayload();
         this.onChanged();
         return this;
      }

      @Override
      public ByteString getNonce() {
         return this.nonce_;
      }

      public CommandResponse.Builder setNonce(ByteString value) {
         if (value == null) {
            throw new NullPointerException();
         } else {
            this.nonce_ = value;
            this.bitField0_ |= 4;
            this.onChanged();
            return this;
         }
      }

      public CommandResponse.Builder clearNonce() {
         this.bitField0_ &= -5;
         this.nonce_ = CommandResponse.getDefaultInstance().getNonce();
         this.onChanged();
         return this;
      }

      public final CommandResponse.Builder setUnknownFields(UnknownFieldSet unknownFields) {
         return (CommandResponse.Builder)super.setUnknownFields(unknownFields);
      }

      public final CommandResponse.Builder mergeUnknownFields(UnknownFieldSet unknownFields) {
         return (CommandResponse.Builder)super.mergeUnknownFields(unknownFields);
      }
   }
}
