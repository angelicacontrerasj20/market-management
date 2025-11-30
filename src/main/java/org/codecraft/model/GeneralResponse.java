package org.codecraft.model;

import lombok.Data;

@Data
public class GeneralResponse {
    public int code;
    public String status;
    public String message;
    // data puede ser cualquier JSON (objeto, lista, primitivo). Usamos Object para permitir flexibilidad.
    public Object data;

    /**
     * Setea el código y mensaje desde el enum {@link ResponseCode} y asigna el data.
     * Devuelve this para encadenamiento.
     */
    public GeneralResponse set(ResponseCode rc, Object data) {
        if (rc != null) {
            this.code = rc.getCode();
            this.message = rc.getMessage();
            this.status = rc.name();
        }
        this.data = data;
        return this;
    }

    // Métodos de fábrica/atajo
    public static GeneralResponse of(ResponseCode rc, Object data) {
        return new GeneralResponse().set(rc, data);
    }

    public static GeneralResponse success(Object data) {
        return of(ResponseCode.SUCCESS, data);
    }

    public static GeneralResponse error(Object data) {
        return of(ResponseCode.INTERNAL_ERROR, data);
    }

    public static GeneralResponse validation(Object data) {
        return of(ResponseCode.BAD_REQUEST, data);
    }
}
