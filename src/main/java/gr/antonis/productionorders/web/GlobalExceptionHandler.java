package gr.antonis.productionorders.web;
import gr.antonis.productionorders.service.ApiExceptions.ApiException;
import org.springframework.dao.OptimisticLockingFailureException;import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;import org.springframework.web.bind.annotation.*;
import java.net.URI;import java.util.stream.Collectors;
@RestControllerAdvice
public class GlobalExceptionHandler{
 @ExceptionHandler(ApiException.class) ProblemDetail api(ApiException e){return problem(e.status(),e.getMessage());}
 @ExceptionHandler(MethodArgumentNotValidException.class) ProblemDetail validation(MethodArgumentNotValidException e){
  String detail=e.getBindingResult().getFieldErrors().stream().map(f->f.getField()+": "+f.getDefaultMessage()).collect(Collectors.joining("; "));
  return problem(HttpStatus.BAD_REQUEST,detail);}
 @ExceptionHandler(BadCredentialsException.class) ProblemDetail badCredentials(){return problem(HttpStatus.UNAUTHORIZED,"Invalid username or password");}
 @ExceptionHandler(AccessDeniedException.class) ProblemDetail denied(){return problem(HttpStatus.FORBIDDEN,"You do not have permission for this operation");}
 @ExceptionHandler(OptimisticLockingFailureException.class) ProblemDetail optimistic(){
  return problem(HttpStatus.CONFLICT,"The record was changed by another user; reload and try again");}
 private ProblemDetail problem(HttpStatus status,String detail){
  ProblemDetail p=ProblemDetail.forStatusAndDetail(status,detail);p.setTitle(status.getReasonPhrase());
  p.setType(URI.create("about:blank"));return p;}
}
