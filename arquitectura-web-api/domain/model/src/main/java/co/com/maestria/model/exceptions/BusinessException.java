package co.com.maestria.model.exceptions;

public abstract class BusinessException extends RuntimeException {

    private final String codigo;
    private final String mensajeUsuario;
    private final int statusCode;

    protected BusinessException(String codigo, String mensajeUsuario, String mensajeTecnico, int codigoHttp) {
        super(mensajeTecnico);
        this.codigo = codigo;
        this.mensajeUsuario = mensajeUsuario;
        this.statusCode = codigoHttp;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMensajeUsuario() {
        return mensajeUsuario;
    }

    public int getCodigoHttp() {
        return statusCode;
    }
}
