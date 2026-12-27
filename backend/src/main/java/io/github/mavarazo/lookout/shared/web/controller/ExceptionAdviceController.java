package io.github.mavarazo.lookout.shared.web.controller;

import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ExceptionAdviceController extends ResponseEntityExceptionHandler {}
