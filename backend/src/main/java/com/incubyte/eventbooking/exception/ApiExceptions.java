package com.incubyte.eventbooking.exception;
public final class ApiExceptions {
 private ApiExceptions(){}
 public static class BadRequest extends RuntimeException { public BadRequest(String m){super(m);} }
 public static class Missing extends RuntimeException { public Missing(String m){super(m);} }
}
