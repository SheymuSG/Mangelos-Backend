package com.mangelos.mangelos_api.model;

/**
 * Un Data Transfer Object (DTO) para enviar la respuesta de autenticación.
 * Usamos un 'record' de Java para una definición concisa e inmutable.
 * @param token El JSON Web Token (JWT) generado.
 */
public record AuthResponse(String token) {
}