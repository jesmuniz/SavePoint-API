
package com.savepointbase.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.core.MethodParameter;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler =
            new GlobalExceptionHandler();

    @Test
    void shouldPreserveStatusCodeForResponseStatusException() {
        ResponseStatusException exception = new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Código inválido."
        );

        ResponseEntity<Map<String, String>> response =
                handler.handleResponseStatusException(exception);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Código inválido.", response.getBody().get("error"));
    }

    @Test
    void shouldReturnBadRequestForInvalidArguments() {

        ResponseEntity<Map<String, String>> response =
                handler.handleIllegalArgumentException(
                        new IllegalArgumentException("Detalhe interno")
                );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        assertEquals(
                "Parâmetro inválido.",
                response.getBody().get("error")
        );

        assertFalse(
                response.getBody().toString().contains("Detalhe interno")
        );
    }

    @Test
    void shouldReturnInternalServerErrorWithoutExposingDetails() {

        ResponseEntity<Map<String, String>> response =
                handler.handleGenericException(
                        new RuntimeException("Senha ou dado interno")
                );

        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                response.getStatusCode()
        );

        assertEquals(
                "Ocorreu um erro interno. Tente novamente mais tarde.",
                response.getBody().get("error")
        );

        assertFalse(
                response.getBody().toString().contains("Senha ou dado interno")
        );
    }

    @Test
    void shouldReturnBadRequestForValidationErrors() throws Exception {

        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "request");

        bindingResult.addError(
                new FieldError(
                        "request",
                        "code",
                        "O código de autenticação é obrigatório."
                )
        );

        MethodParameter parameter = new MethodParameter(
                GlobalExceptionHandlerTest.class.getDeclaredMethod(
                        "validationMethod",
                        String.class
                ),
                0
        );

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(
                        parameter,
                        bindingResult
                );

        ResponseEntity<Map<String, String>> response =
                handler.handleValidationException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        assertEquals(
                "O código de autenticação é obrigatório.",
                response.getBody().get("error")
        );
    }

    void validationMethod(String code) {
    }
}
