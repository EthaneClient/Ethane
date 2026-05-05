package dev.ethane.proto;

import com.google.protobuf.Descriptors.FileDescriptor;
import io.grpc.BindableService;
import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.MethodDescriptor;
import io.grpc.ServerServiceDefinition;
import io.grpc.ServiceDescriptor;
import io.grpc.MethodDescriptor.MethodType;
import io.grpc.protobuf.ProtoFileDescriptorSupplier;
import io.grpc.protobuf.ProtoMethodDescriptorSupplier;
import io.grpc.protobuf.ProtoServiceDescriptorSupplier;
import io.grpc.protobuf.ProtoUtils;
import io.grpc.stub.AbstractAsyncStub;
import io.grpc.stub.AbstractBlockingStub;
import io.grpc.stub.AbstractFutureStub;
import io.grpc.stub.ClientCalls;
import io.grpc.stub.ServerCalls;
import io.grpc.stub.StreamObserver;
import io.grpc.stub.AbstractStub.StubFactory;
import io.grpc.stub.ServerCalls.BidiStreamingMethod;
import io.grpc.stub.ServerCalls.ClientStreamingMethod;
import io.grpc.stub.ServerCalls.ServerStreamingMethod;
import io.grpc.stub.ServerCalls.UnaryMethod;
import io.grpc.stub.annotations.GrpcGenerated;
import io.grpc.stub.annotations.RpcMethod;

@GrpcGenerated
public final class CommanderGrpc {
   public static final String SERVICE_NAME = "command_service.Commander";
   private static volatile MethodDescriptor<CommandRequest, CommandResponse> getSecureStreamMethod;
   private static final int METHODID_SECURE_STREAM = 0;
   private static volatile ServiceDescriptor serviceDescriptor;

   private CommanderGrpc() {
   }

   @RpcMethod(
      fullMethodName = "command_service.Commander/SecureStream",
      requestType = CommandRequest.class,
      responseType = CommandResponse.class,
      methodType = MethodType.BIDI_STREAMING
   )
   public static MethodDescriptor<CommandRequest, CommandResponse> getSecureStreamMethod() {
      MethodDescriptor<CommandRequest, CommandResponse> getSecureStreamMethod = CommanderGrpc.getSecureStreamMethod;
      if (CommanderGrpc.getSecureStreamMethod == null) {
         synchronized (CommanderGrpc.class) {
            getSecureStreamMethod = CommanderGrpc.getSecureStreamMethod;
            if (CommanderGrpc.getSecureStreamMethod == null) {
               CommanderGrpc.getSecureStreamMethod = getSecureStreamMethod = MethodDescriptor.newBuilder()
                  .setType(MethodType.BIDI_STREAMING)
                  .setFullMethodName(MethodDescriptor.generateFullMethodName("command_service.Commander", "SecureStream"))
                  .setSampledToLocalTracing(true)
                  .setRequestMarshaller(ProtoUtils.marshaller(CommandRequest.getDefaultInstance()))
                  .setResponseMarshaller(ProtoUtils.marshaller(CommandResponse.getDefaultInstance()))
                  .setSchemaDescriptor(new CommanderGrpc.CommanderMethodDescriptorSupplier("SecureStream"))
                  .build();
            }
         }
      }

      return getSecureStreamMethod;
   }

   public static CommanderGrpc.CommanderStub newStub(Channel channel) {
      StubFactory<CommanderGrpc.CommanderStub> factory = new StubFactory<CommanderGrpc.CommanderStub>() {
         public CommanderGrpc.CommanderStub newStub(Channel channel, CallOptions callOptions) {
            return new CommanderGrpc.CommanderStub(channel, callOptions);
         }
      };
      return (CommanderGrpc.CommanderStub)CommanderGrpc.CommanderStub.newStub(factory, channel);
   }

   public static CommanderGrpc.CommanderBlockingStub newBlockingStub(Channel channel) {
      StubFactory<CommanderGrpc.CommanderBlockingStub> factory = new StubFactory<CommanderGrpc.CommanderBlockingStub>() {
         public CommanderGrpc.CommanderBlockingStub newStub(Channel channel, CallOptions callOptions) {
            return new CommanderGrpc.CommanderBlockingStub(channel, callOptions);
         }
      };
      return (CommanderGrpc.CommanderBlockingStub)CommanderGrpc.CommanderBlockingStub.newStub(factory, channel);
   }

   public static CommanderGrpc.CommanderFutureStub newFutureStub(Channel channel) {
      StubFactory<CommanderGrpc.CommanderFutureStub> factory = new StubFactory<CommanderGrpc.CommanderFutureStub>() {
         public CommanderGrpc.CommanderFutureStub newStub(Channel channel, CallOptions callOptions) {
            return new CommanderGrpc.CommanderFutureStub(channel, callOptions);
         }
      };
      return (CommanderGrpc.CommanderFutureStub)CommanderGrpc.CommanderFutureStub.newStub(factory, channel);
   }

   public static final ServerServiceDefinition bindService(CommanderGrpc.AsyncService service) {
      return ServerServiceDefinition.builder(getServiceDescriptor())
         .addMethod(getSecureStreamMethod(), ServerCalls.asyncBidiStreamingCall(new CommanderGrpc.MethodHandlers(service, 0)))
         .build();
   }

   public static ServiceDescriptor getServiceDescriptor() {
      ServiceDescriptor result = serviceDescriptor;
      if (result == null) {
         synchronized (CommanderGrpc.class) {
            result = serviceDescriptor;
            if (result == null) {
               serviceDescriptor = result = ServiceDescriptor.newBuilder("command_service.Commander")
                  .setSchemaDescriptor(new CommanderGrpc.CommanderFileDescriptorSupplier())
                  .addMethod(getSecureStreamMethod())
                  .build();
            }
         }
      }

      return result;
   }

   public interface AsyncService {
      default StreamObserver<CommandRequest> secureStream(StreamObserver<CommandResponse> responseObserver) {
         return ServerCalls.asyncUnimplementedStreamingCall(CommanderGrpc.getSecureStreamMethod(), responseObserver);
      }
   }

   private abstract static class CommanderBaseDescriptorSupplier implements ProtoFileDescriptorSupplier, ProtoServiceDescriptorSupplier {
      CommanderBaseDescriptorSupplier() {
      }

      public FileDescriptor getFileDescriptor() {
         return CommanderProto.getDescriptor();
      }

      public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
         return this.getFileDescriptor().findServiceByName("Commander");
      }
   }

   public static final class CommanderBlockingStub extends AbstractBlockingStub<CommanderGrpc.CommanderBlockingStub> {
      private CommanderBlockingStub(Channel channel, CallOptions callOptions) {
         super(channel, callOptions);
      }

      protected CommanderGrpc.CommanderBlockingStub build(Channel channel, CallOptions callOptions) {
         return new CommanderGrpc.CommanderBlockingStub(channel, callOptions);
      }
   }

   private static final class CommanderFileDescriptorSupplier extends CommanderGrpc.CommanderBaseDescriptorSupplier {
      CommanderFileDescriptorSupplier() {
      }
   }

   public static final class CommanderFutureStub extends AbstractFutureStub<CommanderGrpc.CommanderFutureStub> {
      private CommanderFutureStub(Channel channel, CallOptions callOptions) {
         super(channel, callOptions);
      }

      protected CommanderGrpc.CommanderFutureStub build(Channel channel, CallOptions callOptions) {
         return new CommanderGrpc.CommanderFutureStub(channel, callOptions);
      }
   }

   public abstract static class CommanderImplBase implements BindableService, CommanderGrpc.AsyncService {
      public final ServerServiceDefinition bindService() {
         return CommanderGrpc.bindService(this);
      }
   }

   private static final class CommanderMethodDescriptorSupplier extends CommanderGrpc.CommanderBaseDescriptorSupplier implements ProtoMethodDescriptorSupplier {
      private final String methodName;

      CommanderMethodDescriptorSupplier(String methodName) {
         this.methodName = methodName;
      }

      public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
         return this.getServiceDescriptor().findMethodByName(this.methodName);
      }
   }

   public static final class CommanderStub extends AbstractAsyncStub<CommanderGrpc.CommanderStub> {
      private CommanderStub(Channel channel, CallOptions callOptions) {
         super(channel, callOptions);
      }

      protected CommanderGrpc.CommanderStub build(Channel channel, CallOptions callOptions) {
         return new CommanderGrpc.CommanderStub(channel, callOptions);
      }

      public StreamObserver<CommandRequest> secureStream(StreamObserver<CommandResponse> responseObserver) {
         return ClientCalls.asyncBidiStreamingCall(this.getChannel().newCall(CommanderGrpc.getSecureStreamMethod(), this.getCallOptions()), responseObserver);
      }
   }

   private static final class MethodHandlers<Req, Resp>
      implements UnaryMethod<Req, Resp>,
      ServerStreamingMethod<Req, Resp>,
      ClientStreamingMethod<Req, Resp>,
      BidiStreamingMethod<Req, Resp> {
      private final CommanderGrpc.AsyncService serviceImpl;
      private final int methodId;

      MethodHandlers(CommanderGrpc.AsyncService serviceImpl, int methodId) {
         this.serviceImpl = serviceImpl;
         this.methodId = methodId;
      }

      public void invoke(Req request, StreamObserver<Resp> responseObserver) {
         switch (this.methodId) {
            default:
               throw new AssertionError();
         }
      }

      public StreamObserver<Req> invoke(StreamObserver<Resp> responseObserver) {
         switch (this.methodId) {
            case 0:
               return (StreamObserver<Req>)this.serviceImpl.secureStream(responseObserver);
            default:
               throw new AssertionError();
         }
      }
   }
}
