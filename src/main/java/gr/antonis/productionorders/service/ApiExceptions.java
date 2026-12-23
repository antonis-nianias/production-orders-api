package gr.antonis.productionorders.service;
import org.springframework.http.HttpStatus;
public final class ApiExceptions{
 private ApiExceptions(){}
 public static class ApiException extends RuntimeException{
  private final HttpStatus status; public ApiException(HttpStatus s,String m){super(m);status=s;}
  public HttpStatus status(){return status;}}
 public static ApiException notFound(String r){return new ApiException(HttpStatus.NOT_FOUND,r+" not found");}
 public static ApiException conflict(String m){return new ApiException(HttpStatus.CONFLICT,m);}
 public static ApiException unprocessable(String m){return new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,m);}
}
