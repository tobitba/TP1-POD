package ar.edu.itba.pod.server.interfaces;

@FunctionalInterface
public interface ToMessage<T> {
    T toMessage();
}
