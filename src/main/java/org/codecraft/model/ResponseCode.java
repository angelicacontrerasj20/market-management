package org.codecraft.model;

import lombok.Getter;

/**
 * Enumeración centralizada de códigos de respuesta y su mensaje asociado.
 * Cada elemento tiene un código entero y un mensaje por defecto (en español).
 */
@Getter
public enum ResponseCode {
    SUCCESS(0, "Recurso creado correctamente"),
    BAD_REQUEST(1, "Request body is required"),
    CREATE_ERROR(2, "No se pudo crear el recurso"),
    NOT_FOUND(404, "Recurso no encontrado"),
    INTERNAL_ERROR(500, "Error interno del servidor");

    private final int code;
    private final String message;

    ResponseCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
    public static ResponseCode fromCode(int code) {
        for (ResponseCode rc : values()) {
            if (rc.code == code) {
                return rc;
            }
        }
        return null;
    }
}

