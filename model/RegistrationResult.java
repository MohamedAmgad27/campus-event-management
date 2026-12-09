package model;

import java.time.*; import java.time.format.*; import java.util.*;
import model.*; import controller.*; import command.*; import service.*; import state.*; import strategy.*; import observer.*;

public class RegistrationResult {
    private final boolean success;
    private final String message;
    public RegistrationResult(boolean success, String message) { this.success = success; this.message = message; }
    public static RegistrationResult ok(String m) { return new RegistrationResult(true, m); }
    public static RegistrationResult fail(String m) { return new RegistrationResult(false, m); }
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
}
