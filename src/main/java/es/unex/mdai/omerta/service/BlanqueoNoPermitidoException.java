package es.unex.mdai.omerta.service;

public class BlanqueoNoPermitidoException extends RuntimeException {
    public BlanqueoNoPermitidoException(String mensaje) {
        super(mensaje);
    }
}