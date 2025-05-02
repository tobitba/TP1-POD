package ar.edu.itba.pod.server.interceptors;

import ar.edu.itba.pod.server.Server;
import ar.edu.itba.pod.server.exceptions.*;
import com.google.rpc.Code;
import io.grpc.*;
import io.grpc.protobuf.StatusProto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.NoSuchElementException;

public class GlobalExceptionHandlerInterceptor implements ServerInterceptor {
    private static Logger logger = LoggerFactory.getLogger(GlobalExceptionHandlerInterceptor.class);

    @Override
    public <T, R> ServerCall.Listener<T> interceptCall(
            ServerCall<T, R> serverCall,
            Metadata headers,
            ServerCallHandler<T, R> serverCallHandler
    ) {
        ServerCall.Listener<T> delegate = serverCallHandler.startCall(serverCall, headers);
        return new ExceptionHandler<>(delegate, serverCall, headers);
    }

    private static class ExceptionHandler<T, R> extends ForwardingServerCallListener.SimpleForwardingServerCallListener<T> {
        private final ServerCall<T, R> delegate;
        private final Metadata headers;

        ExceptionHandler(ServerCall.Listener<T> listener, ServerCall<T, R> serverCall, Metadata headers) {
            super(listener);
            this.delegate = serverCall;
            this.headers = headers;
        }


        @Override
        public void onMessage(T message) {
            try {
                super.onMessage(message);
            } catch (RuntimeException ex) {
                handleException(ex, delegate, headers);
            }
        }

        @Override
        public void onHalfClose() {
            try {
                super.onHalfClose();
            } catch (RuntimeException ex) {
                handleException(ex, delegate, headers);
            }
        }
        private final Map<Class<? extends Throwable>, Code> errorCodesByException = Map.of(
                NoSuchElementException.class, Code.NOT_FOUND,
                PlatformNotIdle.class, Code.FAILED_PRECONDITION,
                IllegalArgumentException.class, Code.INVALID_ARGUMENT,
                IllegalStateException.class, Code.FAILED_PRECONDITION,
                PlatformAlreadyRegistered.class, Code.FAILED_PRECONDITION,
                PlatformNotRegistered.class, Code.FAILED_PRECONDITION,
                TrainAlreadyInPlatform.class, Code.FAILED_PRECONDITION,
                IncorrectPlatform.class, Code.FAILED_PRECONDITION,
                PlatformClosed.class, Code.FAILED_PRECONDITION,
                PlatformDoesNotExist.class, Code.INVALID_ARGUMENT
        );

        private void handleException(RuntimeException exception, ServerCall<T, R> serverCall, Metadata headers) {
            Throwable error = exception;
            if (!errorCodesByException.containsKey(error.getClass())) {
                // Si la excepción vino "wrappeada" entonces necesitamos preguntar por la causa.
                Throwable wrappedError = error.getCause();
                if (wrappedError == null || !errorCodesByException.containsKey(wrappedError.getClass())) {
                    // Una excepción NO esperada.
                    logger.error("UNEXPECTED EXCEPTION: ", error);
                    serverCall.close(Status.UNKNOWN, headers);
                    return;
                }
            }

            // Una excepción esperada.
            com.google.rpc.Status rpcStatus = com.google.rpc.Status.newBuilder()
                    .setCode(errorCodesByException.get(error.getClass()).getNumber())
                    .setMessage(error.getMessage())
                    .build();
            StatusRuntimeException statusRuntimeException = StatusProto.toStatusRuntimeException(rpcStatus);
            Status newStatus = Status.fromThrowable(statusRuntimeException);
            serverCall.close(newStatus, headers);
        }
    }
}