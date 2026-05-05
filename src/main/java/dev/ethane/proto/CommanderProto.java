package dev.ethane.proto;

import com.google.protobuf.ExtensionRegistry;
import com.google.protobuf.ExtensionRegistryLite;
import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.FileDescriptor;
import com.google.protobuf.GeneratedMessageV3.FieldAccessorTable;

public final class CommanderProto {
   static final Descriptor internal_static_command_service_CommandRequest_descriptor = (Descriptor)getDescriptor().getMessageTypes().get(0);
   static final FieldAccessorTable internal_static_command_service_CommandRequest_fieldAccessorTable = new FieldAccessorTable(
      internal_static_command_service_CommandRequest_descriptor, new String[]{"CommandId", "Payload", "Nonce"}
   );
   static final Descriptor internal_static_command_service_CommandResponse_descriptor = (Descriptor)getDescriptor().getMessageTypes().get(1);
   static final FieldAccessorTable internal_static_command_service_CommandResponse_fieldAccessorTable = new FieldAccessorTable(
      internal_static_command_service_CommandResponse_descriptor, new String[]{"Success", "Payload", "Nonce"}
   );
   private static FileDescriptor descriptor;

   private CommanderProto() {
   }

   public static void registerAllExtensions(ExtensionRegistryLite registry) {
   }

   public static void registerAllExtensions(ExtensionRegistry registry) {
      registerAllExtensions((ExtensionRegistryLite)registry);
   }

   public static FileDescriptor getDescriptor() {
      return descriptor;
   }

   static {
      String[] descriptorData = new String[]{
         "\n\rcommand.proto\u0012\u000fcommand_service\"D\n\u000eCommandRequest\u0012\u0012\n\ncommand_id\u0018\u0001 \u0001(\t\u0012\u000f\n\u0007payload\u0018\u0002 \u0001(\f\u0012\r\n\u0005nonce\u0018\u0003 \u0001(\f\"B\n\u000fCommandResponse\u0012\u000f\n\u0007success\u0018\u0001 \u0001(\b\u0012\u000f\n\u0007payload\u0018\u0002 \u0001(\f\u0012\r\n\u0005nonce\u0018\u0003 \u0001(\f2b\n\tCommander\u0012U\n\fSecureStream\u0012\u001f.command_service.CommandRequest\u001a .command_service.CommandResponse(\u00010\u0001B$\n\u0010dev.ethane.protoB\u000eCommanderProtoP\u0001b\u0006proto3"
      };
      descriptor = FileDescriptor.internalBuildGeneratedFileFrom(descriptorData, new FileDescriptor[0]);
   }
}
