package com.org.FastSmart.shared.exception;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.AuthenticationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.org.FastSmart.identity.service.IdentityConflictException;
import com.org.FastSmart.identity.service.InvalidIdentityRequestException;
import com.org.FastSmart.identity.service.RefreshTokenRejectedException;
import com.org.FastSmart.shared.exception.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Um ou mais campos são inválidos.");
		problem.setTitle("Erro de validação");
		Map<String, String> errors = exception.getBindingResult().getFieldErrors().stream()
				.collect(Collectors.toMap(
						error -> error.getField(),
						error -> error.getDefaultMessage() == null ? "Valor inválido." : error.getDefaultMessage(),
						(first, ignored) -> first));
		problem.setProperty("errors", errors);
		return problem;
	}

	@ExceptionHandler({HttpMessageNotReadableException.class, HttpMediaTypeNotSupportedException.class})
	ProblemDetail handleMalformedRequest(Exception exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "O pedido não tem um formato suportado.");
		problem.setTitle("Pedido inválido");
		return problem;
	}

	@ExceptionHandler(InvalidIdentityRequestException.class)
	ProblemDetail handleIdentityRequest(InvalidIdentityRequestException exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
		problem.setTitle("Pedido inválido");
		return problem;
	}

	@ExceptionHandler({IdentityConflictException.class, DataIntegrityViolationException.class})
	ProblemDetail handleConflict(Exception exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
				exception instanceof IdentityConflictException ? exception.getMessage() : "O e-mail ou telefone já está associado a uma conta.");
		problem.setTitle("Conflito");
		return problem;
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	ProblemDetail handleNotFound(ResourceNotFoundException exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
		problem.setTitle("Não encontrado");
		return problem;
	}

	@ExceptionHandler(AccessDeniedException.class)
	ProblemDetail handleAccessDenied(AccessDeniedException exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
		problem.setTitle("Acesso negado");
		return problem;
	}

	@ExceptionHandler(IllegalArgumentException.class)
	ProblemDetail handleIllegalArgument(IllegalArgumentException exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
		problem.setTitle("Pedido inválido");
		return problem;
	}

	@ExceptionHandler({AuthenticationException.class, RefreshTokenRejectedException.class})
	ProblemDetail handleAuthentication(Exception exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED,
				exception instanceof RefreshTokenRejectedException
						? exception.getMessage()
						: "E-mail/telefone ou palavra-passe inválidos.");
		problem.setTitle("Não autenticado");
		return problem;
	}

	@ExceptionHandler(Exception.class)
	ProblemDetail handleUnexpected(Exception exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Ocorreu um erro interno.");
		problem.setTitle("Erro interno");
		return problem;
	}
}
